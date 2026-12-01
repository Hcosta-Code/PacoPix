output "public_ip" {
  description = "Static public IPv4 address of the PacoPix Lightsail server."
  value       = aws_lightsail_static_ip.app.ip_address
}

output "ecr_repository_url" {
  description = "Private ECR repository used by the deployment workflow."
  value       = aws_ecr_repository.app.repository_url
}

output "github_actions_role_arn" {
  description = "IAM role ARN to configure as the AWS_ROLE_ARN GitHub repository variable."
  value       = aws_iam_role.github_actions.arn
}

output "ssh_command" {
  description = "SSH command for the instance."
  value       = "ssh -i ~/.ssh/pacopix_lightsail ubuntu@${aws_lightsail_static_ip.app.ip_address}"
}
