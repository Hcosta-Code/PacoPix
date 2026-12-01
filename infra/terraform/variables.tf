variable "aws_region" {
  description = "AWS region where Lightsail and ECR will be created."
  type        = string
  default     = "us-east-1"
}

variable "availability_zone" {
  description = "Lightsail availability zone in aws_region."
  type        = string
  default     = "us-east-1a"
}

variable "instance_name" {
  description = "Name assigned to the PacoPix Lightsail instance."
  type        = string
  default     = "pacopix-demo"
}

variable "admin_cidr" {
  description = "Your public IPv4 address with /32, allowed to connect over SSH."
  type        = string
}

variable "ssh_public_key_path" {
  description = "Path to the SSH public key to register with Lightsail."
  type        = string
  default     = "~/.ssh/pacopix_lightsail.pub"
}

variable "github_repository" {
  description = "GitHub repository allowed to publish the image, in owner/name format."
  type        = string
  default     = "Hcosta-Code/PacoPix"
}

variable "github_branch" {
  description = "Branch whose successful CI run is allowed to publish and deploy."
  type        = string
  default     = "main"
}
