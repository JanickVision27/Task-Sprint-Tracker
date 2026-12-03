# 1. Random ID for globally unique S3 bucket naming
resource "random_id" "bucket_suffix" {
    byte_length = 4
}

# 2 S3 Bucket for Frontend Hosting
resource "aws_s3_bucket" "frontend" {
    bucket = "${var.project_name}-frontend-${random_id.bucket_suffix.hex}"
    force_destroy = true

    tags = {
        Name = "${var.project_name}-frontend"
        Environment = var.environment
    }
}

#3. Configure Bucekt for Static Website Hosting (SPA Routing)
resource "aws_s3_bucket_website_configuration" "frontend" {
    bucket = aws_s3_bucket.frontend.id

    index_document {
        suffix = "index.html"
    }

    error_document {
        key = "index.html"
    }
}

# 4. Disable Public Access Block for Website Hosting
resource "aws_s3_bucket_public_access_block" "frontend" {
    bucket = aws_s3_bucket.frontend.id

    block_public_acls = false
    block_public_policy = false
    ignore_public_acls = false
    restrict_public_buckets = false

}

#5. Public Read Bucket Policy
resource "aws_s3_bucket_policy" "frontend_public_read" {
    bucket = aws_s3_bucket.frontend.id
    depends_on = [aws_s3_bucket_public_access_block.frontend]

    policy = jsonencode({
        Version = "2012-10-17"
        Statement = [
            {
                Sid       = "PublicReadGetObject"
                Effect    = "Allow"
                Principal = "*"
                Action    = "s3:GetObject"
                Resource  = "${aws_s3_bucket.frontend.arn}/*" 
            }
        ]
    })
}