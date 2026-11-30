#!/usr/bin/env bash
# Creates the three Amazon ECR repositories used by the LeaveFlow images.
set -euo pipefail

REGION="${AWS_REGION:-eu-west-3}"

for repo in leave-service notification-service web; do
  if aws ecr describe-repositories --region "$REGION" --repository-names "leave-flow/$repo" >/dev/null 2>&1; then
    echo "ECR repository leave-flow/$repo already exists"
  else
    aws ecr create-repository --region "$REGION" --repository-name "leave-flow/$repo" \
      --image-scanning-configuration scanOnPush=true >/dev/null
    echo "Created ECR repository leave-flow/$repo"
  fi
done
