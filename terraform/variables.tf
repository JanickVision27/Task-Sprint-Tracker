variable "aws_region" {
  description = "AWS Region to deploy infrastructure"
  type        = string
  default     = "ap-southeast-2"
}

variable "project_name" {
  description = "Name of the project"
  type        = string
  default     = "task-spring-tracker"
}

variable "environment" {
  description = "Deployment environment"
  type        = string
  default     = "dev"
}

variable "instance_type" {
  description = "EC2 instance size for the backend"
  type        = string
  default     = "t3.micro"
}