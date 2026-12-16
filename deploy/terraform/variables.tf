variable "region" {
  type    = string
  default = "eu-west-1"
}
variable "env" {
  type    = string
  default = "prod"
}
variable "api_image" {
  description = "ECR image of the Spring Boot API (api/Dockerfile)"
  type        = string
}
variable "kong_image" {
  description = "ECR image of Kong with the declarative config baked in (ops/kong.Dockerfile)"
  type        = string
}
variable "certificate_arn" {
  description = "ACM certificate for api.<domain> on the load balancer"
  type        = string
}
variable "docs_certificate_arn" {
  description = "ACM certificate in us-east-1 for developers.<domain> on CloudFront"
  type        = string
}
variable "docs_domain" {
  type = string
}
variable "alarm_email" {
  type = string
}
