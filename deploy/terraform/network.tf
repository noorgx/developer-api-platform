module "vpc" {
  source  = "terraform-aws-modules/vpc/aws"
  version = "~> 6.0"

  name               = "lf-${var.env}"
  cidr               = "10.90.0.0/16"
  azs                = ["${var.region}a", "${var.region}b", "${var.region}c"]
  public_subnets     = ["10.90.0.0/24", "10.90.1.0/24", "10.90.2.0/24"]
  private_subnets    = ["10.90.10.0/24", "10.90.11.0/24", "10.90.12.0/24"]
  database_subnets   = ["10.90.20.0/24", "10.90.21.0/24", "10.90.22.0/24"]
  enable_nat_gateway = true
  # Webhooks leave through the NAT: customers can allow-list its fixed IPs.
  one_nat_gateway_per_az = var.env == "prod"
  single_nat_gateway     = var.env != "prod"
}

resource "aws_security_group" "alb" {
  name        = "lf-alb-${var.env}"
  description = "Public HTTPS"
  vpc_id      = module.vpc.vpc_id
  ingress {
    from_port   = 443
    to_port     = 443
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }
  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = [module.vpc.vpc_cidr_block]
  }
}

resource "aws_security_group" "kong" {
  name        = "lf-kong-${var.env}"
  description = "Kong proxy, reachable only from the load balancer"
  vpc_id      = module.vpc.vpc_id
  ingress {
    from_port       = 8000
    to_port         = 8000
    protocol        = "tcp"
    security_groups = [aws_security_group.alb.id]
  }
  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = [module.vpc.vpc_cidr_block]
  }
}

resource "aws_security_group" "api" {
  name        = "lf-api-${var.env}"
  description = "API, reachable only from Kong; sends webhooks to the internet"
  vpc_id      = module.vpc.vpc_id
  ingress {
    from_port       = 8080
    to_port         = 8080
    protocol        = "tcp"
    security_groups = [aws_security_group.kong.id]
  }
  egress {
    description = "webhooks over HTTPS, database, Redis"
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }
}

resource "aws_security_group" "data" {
  name        = "lf-data-${var.env}"
  description = "Postgres and Redis, API only"
  vpc_id      = module.vpc.vpc_id
  ingress {
    from_port       = 5432
    to_port         = 5432
    protocol        = "tcp"
    security_groups = [aws_security_group.api.id]
  }
  ingress {
    from_port       = 6379
    to_port         = 6379
    protocol        = "tcp"
    security_groups = [aws_security_group.api.id]
  }
}
