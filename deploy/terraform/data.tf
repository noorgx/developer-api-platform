resource "aws_db_instance" "main" {
  identifier                   = "lf-${var.env}"
  engine                       = "postgres"
  engine_version               = "17"
  instance_class               = "db.r7g.large"
  allocated_storage            = 50
  max_allocated_storage        = 500
  db_name                      = "lanefield"
  username                     = "lanefield"
  manage_master_user_password  = true
  db_subnet_group_name         = module.vpc.database_subnet_group_name
  vpc_security_group_ids       = [aws_security_group.data.id]
  multi_az                     = var.env == "prod"
  storage_encrypted            = true
  backup_retention_period      = 14
  deletion_protection          = var.env == "prod"
  skip_final_snapshot          = var.env != "prod"
  performance_insights_enabled = true
}

resource "aws_elasticache_subnet_group" "redis" {
  name       = "lf-${var.env}"
  subnet_ids = module.vpc.database_subnets
}

# Rate-limit buckets only: losing Redis fails open (requests pass, limits reset), never down.
resource "aws_elasticache_replication_group" "redis" {
  replication_group_id       = "lf-${var.env}"
  description                = "Per-account rate-limit token buckets"
  engine                     = "valkey"
  engine_version             = "8.1"
  node_type                  = "cache.t4g.small"
  num_cache_clusters         = 2
  automatic_failover_enabled = true
  transit_encryption_enabled = true
  at_rest_encryption_enabled = true
  subnet_group_name          = aws_elasticache_subnet_group.redis.name
  security_group_ids         = [aws_security_group.data.id]
}

# DATABASE_URL, DATABASE_USER, DATABASE_PASSWORD, ADMIN_TOKEN and the token signing key (JWK_JSON, a private RSA JWK)
# are set outside Terraform.
resource "aws_secretsmanager_secret" "app" {
  name = "lf/${var.env}/app"
}
