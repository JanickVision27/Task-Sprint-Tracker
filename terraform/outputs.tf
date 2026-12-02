output "ec2_public_ip" {
  description = "The public IP address of the Spring Boot backend server"
  value       = aws_instance.backend_server.public_ip
}

output "backend_api_url" {
  description = "The direct HTTP URL to access the Spring Boot backend"
  value       = "http://${aws_instance.backend_server.public_ip}:8080"
}

output "security_group_id" {
  description = "The ID of the security group attached to the backend"
  value       = aws_security_group.backend_sg.id
}