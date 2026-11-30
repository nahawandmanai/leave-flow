# Deploying LeaveFlow on AWS (Amazon EKS)

This deploys the same Kubernetes manifests as the local setup (`k8s/base`), through the
`k8s/overlays/aws` overlay, which pulls the images from **Amazon ECR** and exposes the web app
with an AWS **Network Load Balancer**.

```
GitHub Actions ──OIDC──▶ IAM role ──▶ Amazon ECR (images)
                                   └─▶ Amazon EKS (kubectl apply -k k8s/overlays/aws)
```

> ⚠️ **Cost:** the EKS control plane, the EC2 worker nodes and the load balancer are billed by the hour
> and are not covered by the AWS free tier. Delete everything when you are done (see the last step).

## Prerequisites

- An AWS account and the [AWS CLI](https://docs.aws.amazon.com/cli/) configured (`aws configure`)
- [`eksctl`](https://eksctl.io/) and `kubectl`

## 1. Create the container registries

```bash
./infra/aws/setup-ecr.sh
```

## 2. Create the cluster (about 15–20 minutes)

```bash
eksctl create cluster -f infra/aws/eksctl-cluster.yaml
```

## 3a. Deploy manually

```bash
ACCOUNT_ID=$(aws sts get-caller-identity --query Account --output text)
REGISTRY=$ACCOUNT_ID.dkr.ecr.eu-west-3.amazonaws.com
aws ecr get-login-password --region eu-west-3 | docker login --username AWS --password-stdin $REGISTRY

docker build -t $REGISTRY/leave-flow/leave-service:latest backend/leave-service
docker build -t $REGISTRY/leave-flow/notification-service:latest backend/notification-service
docker build -t $REGISTRY/leave-flow/web:latest -f web/Dockerfile .
for image in leave-service notification-service web; do docker push $REGISTRY/leave-flow/$image:latest; done

sed -i "s#ACCOUNT_ID#$ACCOUNT_ID#" k8s/overlays/aws/kustomization.yaml   # don't commit this change
kubectl apply -k k8s/overlays/aws
kubectl -n leave-flow get service web   # EXTERNAL-IP / hostname = URL of the app
```

## 3b. Or deploy with GitHub Actions

The `Deploy to AWS (EKS)` workflow builds the images, pushes them to ECR with the commit SHA as tag,
and applies the AWS overlay. It authenticates with **GitHub OIDC**, so no AWS access keys are stored in GitHub.

1. In IAM, add `token.actions.githubusercontent.com` as an OpenID Connect identity provider.
2. Create a role that this repository can assume (trust policy condition on
   `repo:<your-user>/leave-flow:ref:refs/heads/main`) with permissions to push to the three ECR
   repositories and `eks:DescribeCluster`.
3. Give that role access to the cluster:
   ```bash
   aws eks create-access-entry --cluster-name leave-flow --principal-arn <ROLE_ARN>
   aws eks associate-access-policy --cluster-name leave-flow --principal-arn <ROLE_ARN> \
     --policy-arn arn:aws:eks::aws:cluster-access-policy/AmazonEKSClusterAdminPolicy \
     --access-scope type=cluster
   ```
4. Save the role ARN as the repository secret `AWS_DEPLOY_ROLE_ARN`.
5. Run the workflow from the **Actions** tab.

## 4. Clean up

```bash
kubectl delete -k k8s/overlays/aws        # removes the load balancer first
eksctl delete cluster -f infra/aws/eksctl-cluster.yaml
for repo in leave-service notification-service web; do
  aws ecr delete-repository --region eu-west-3 --repository-name leave-flow/$repo --force
done
```

## Going further

- Replace the in-cluster RabbitMQ with **Amazon MQ for RabbitMQ** (managed broker) by pointing
  `SPRING_RABBITMQ_HOST` at its endpoint.
- Replace the in-memory H2 database with **Amazon RDS for PostgreSQL**.
- Store the RabbitMQ credentials in **AWS Secrets Manager** instead of a Kubernetes Secret.
