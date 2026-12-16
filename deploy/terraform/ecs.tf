resource "aws_ecs_cluster" "main" {
  name = "lf-${var.env}"
  setting {
    name  = "containerInsights"
    value = "enabled"
  }
}

resource "aws_cloudwatch_log_group" "app" {
  name              = "/lf/${var.env}"
  retention_in_days = 30
}

# Kong reaches the API by name through Cloud Map: api.lanefield.internal
resource "aws_service_discovery_private_dns_namespace" "internal" {
  name = "lanefield.internal"
  vpc  = module.vpc.vpc_id
}

resource "aws_service_discovery_service" "api" {
  name = "api"
  dns_config {
    namespace_id = aws_service_discovery_private_dns_namespace.internal.id
    dns_records {
      ttl  = 10
      type = "A"
    }
    routing_policy = "MULTIVALUE"
  }
}

data "aws_iam_policy_document" "assume" {
  statement {
    actions = ["sts:AssumeRole"]
    principals {
      type        = "Service"
      identifiers = ["ecs-tasks.amazonaws.com"]
    }
  }
}

resource "aws_iam_role" "execution" {
  name               = "lf-exec-${var.env}"
  assume_role_policy = data.aws_iam_policy_document.assume.json
}

resource "aws_iam_role_policy_attachment" "execution" {
  role       = aws_iam_role.execution.name
  policy_arn = "arn:aws:iam::aws:policy/service-role/AmazonECSTaskExecutionRolePolicy"
}

resource "aws_iam_role_policy" "secrets" {
  role = aws_iam_role.execution.id
  policy = jsonencode({
    Version   = "2012-10-17"
    Statement = [{ Effect = "Allow", Action = ["secretsmanager:GetSecretValue"], Resource = [aws_secretsmanager_secret.app.arn] }]
  })
}

resource "aws_iam_role" "task" {
  name               = "lf-task-${var.env}"
  assume_role_policy = data.aws_iam_policy_document.assume.json
}

locals {
  log = {
    logDriver = "awslogs"
    options   = { awslogs-group = aws_cloudwatch_log_group.app.name, awslogs-region = var.region, awslogs-stream-prefix = "lf" }
  }
  api_secrets = [for n in ["DATABASE_URL", "DATABASE_USER", "DATABASE_PASSWORD", "ADMIN_TOKEN", "JWK_JSON"] : { name = n, valueFrom = "${aws_secretsmanager_secret.app.arn}:${n}::" }]
}

resource "aws_ecs_task_definition" "api" {
  family                   = "lf-api-${var.env}"
  requires_compatibilities = ["FARGATE"]
  network_mode             = "awsvpc"
  cpu                      = 1024
  memory                   = 2048
  execution_role_arn       = aws_iam_role.execution.arn
  task_role_arn            = aws_iam_role.task.arn
  runtime_platform {
    cpu_architecture        = "ARM64"
    operating_system_family = "LINUX"
  }
  container_definitions = jsonencode([{
    name         = "api"
    image        = var.api_image
    portMappings = [{ containerPort = 8080 }]
    environment = [
      { name = "REDIS_URL", value = "rediss://${aws_elasticache_replication_group.redis.primary_endpoint_address}:6379" },
      { name = "ISSUER", value = "https://api.${var.docs_domain}" },
      { name = "SIMULATOR", value = "false" },
    ]
    secrets          = local.api_secrets
    logConfiguration = local.log
    healthCheck      = { command = ["CMD-SHELL", "wget -qO- http://localhost:8080/actuator/health || exit 1"], interval = 10, retries = 3 }
    stopTimeout      = 30
  }])
}

resource "aws_ecs_task_definition" "kong" {
  family                   = "lf-kong-${var.env}"
  requires_compatibilities = ["FARGATE"]
  network_mode             = "awsvpc"
  cpu                      = 512
  memory                   = 1024
  execution_role_arn       = aws_iam_role.execution.arn
  task_role_arn            = aws_iam_role.task.arn
  runtime_platform {
    cpu_architecture        = "ARM64"
    operating_system_family = "LINUX"
  }
  container_definitions = jsonencode([{
    name         = "kong"
    image        = var.kong_image
    portMappings = [{ containerPort = 8000 }, { containerPort = 8100 }]
    environment = [
      { name = "KONG_DATABASE", value = "off" },
      { name = "KONG_DECLARATIVE_CONFIG", value = "/kong/kong.yml" },
      { name = "KONG_PROXY_LISTEN", value = "0.0.0.0:8000" },
      { name = "KONG_STATUS_LISTEN", value = "0.0.0.0:8100" },
      { name = "KONG_ADMIN_LISTEN", value = "off" },
      { name = "KONG_TRUSTED_IPS", value = module.vpc.vpc_cidr_block },
      { name = "KONG_REAL_IP_HEADER", value = "X-Forwarded-For" },
    ]
    logConfiguration = local.log
  }])
}

locals {
  services = {
    api  = { task = aws_ecs_task_definition.api.arn, sg = aws_security_group.api.id, min = 3, max = 20 }
    kong = { task = aws_ecs_task_definition.kong.arn, sg = aws_security_group.kong.id, min = 2, max = 10 }
  }
}

resource "aws_ecs_service" "svc" {
  for_each        = local.services
  name            = each.key
  cluster         = aws_ecs_cluster.main.id
  task_definition = each.value.task
  desired_count   = each.value.min
  launch_type     = "FARGATE"
  deployment_circuit_breaker {
    enable   = true
    rollback = true
  }
  network_configuration {
    subnets         = module.vpc.private_subnets
    security_groups = [each.value.sg]
  }
  dynamic "service_registries" {
    for_each = each.key == "api" ? [1] : []
    content { registry_arn = aws_service_discovery_service.api.arn }
  }
  dynamic "load_balancer" {
    for_each = each.key == "kong" ? [1] : []
    content {
      target_group_arn = aws_lb_target_group.kong.arn
      container_name   = "kong"
      container_port   = 8000
    }
  }
  lifecycle {
    ignore_changes = [desired_count]
  }
}

resource "aws_appautoscaling_target" "svc" {
  for_each           = local.services
  service_namespace  = "ecs"
  resource_id        = "service/${aws_ecs_cluster.main.name}/${aws_ecs_service.svc[each.key].name}"
  scalable_dimension = "ecs:service:DesiredCount"
  min_capacity       = each.value.min
  max_capacity       = each.value.max
}

resource "aws_appautoscaling_policy" "cpu" {
  for_each           = local.services
  name               = "${each.key}-cpu"
  policy_type        = "TargetTrackingScaling"
  service_namespace  = aws_appautoscaling_target.svc[each.key].service_namespace
  resource_id        = aws_appautoscaling_target.svc[each.key].resource_id
  scalable_dimension = aws_appautoscaling_target.svc[each.key].scalable_dimension
  target_tracking_scaling_policy_configuration {
    target_value = 60
    predefined_metric_specification { predefined_metric_type = "ECSServiceAverageCPUUtilization" }
  }
}
