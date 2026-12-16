resource "aws_sns_topic" "alarms" {
  name = "lf-alarms-${var.env}"
}

resource "aws_sns_topic_subscription" "email" {
  topic_arn = aws_sns_topic.alarms.arn
  protocol  = "email"
  endpoint  = var.alarm_email
}

resource "aws_cloudwatch_metric_alarm" "api_5xx" {
  alarm_name          = "lf-5xx-${var.env}"
  namespace           = "AWS/ApplicationELB"
  metric_name         = "HTTPCode_Target_5XX_Count"
  dimensions          = { LoadBalancer = aws_lb.main.arn_suffix }
  statistic           = "Sum"
  period              = 300
  evaluation_periods  = 1
  threshold           = 25
  comparison_operator = "GreaterThanThreshold"
  treat_missing_data  = "notBreaching"
  alarm_actions       = [aws_sns_topic.alarms.arn]
}

resource "aws_cloudwatch_metric_alarm" "latency_p99" {
  alarm_name          = "lf-p99-${var.env}"
  namespace           = "AWS/ApplicationELB"
  metric_name         = "TargetResponseTime"
  dimensions          = { LoadBalancer = aws_lb.main.arn_suffix }
  extended_statistic  = "p99"
  period              = 300
  evaluation_periods  = 2
  threshold           = 0.5
  comparison_operator = "GreaterThanThreshold"
  treat_missing_data  = "notBreaching"
  alarm_actions       = [aws_sns_topic.alarms.arn]
}

# The dispatcher logs "webhook delivery ... failed after 8 attempts" when it gives up on one.
resource "aws_cloudwatch_log_metric_filter" "webhook_failed" {
  name           = "lf-webhook-failed"
  log_group_name = aws_cloudwatch_log_group.app.name
  pattern        = "\"webhook delivery\" \"failed after\""
  metric_transformation {
    name      = "WebhookDeliveriesFailed"
    namespace = "Lanefield"
    value     = "1"
  }
}

resource "aws_cloudwatch_metric_alarm" "webhook_failed" {
  alarm_name          = "lf-webhook-failed-${var.env}"
  namespace           = "Lanefield"
  metric_name         = "WebhookDeliveriesFailed"
  statistic           = "Sum"
  period              = 900
  evaluation_periods  = 1
  threshold           = 20
  comparison_operator = "GreaterThanThreshold"
  treat_missing_data  = "notBreaching"
  alarm_actions       = [aws_sns_topic.alarms.arn]
}
