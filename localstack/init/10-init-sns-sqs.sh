#!/usr/bin/env bash
set -euo pipefail

awslocal sns create-topic --name toy-domain-events >/dev/null

QUEUE_URL=$(awslocal sqs create-queue --queue-name toy-domain-events-staleness-queue --query 'QueueUrl' --output text)
QUEUE_ARN=$(awslocal sqs get-queue-attributes --queue-url "$QUEUE_URL" --attribute-names QueueArn --query 'Attributes.QueueArn' --output text)
TOPIC_ARN=$(awslocal sns list-topics --query 'Topics[?ends_with(TopicArn, `:toy-domain-events`)].TopicArn' --output text)

# Allow SNS to publish to SQS
POLICY=$(cat <<JSON
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Sid": "allow-sns",
      "Effect": "Allow",
      "Principal": {"Service": "sns.amazonaws.com"},
      "Action": "sqs:SendMessage",
      "Resource": "$QUEUE_ARN",
      "Condition": {"ArnEquals": {"aws:SourceArn": "$TOPIC_ARN"}}
    }
  ]
}
JSON
)
POLICY_COMPACT=$(echo "$POLICY" | tr -d '\n ')
POLICY_ESCAPED=$(printf '%s' "$POLICY_COMPACT" | sed 's/\\/\\\\/g; s/"/\\"/g')
ATTR_FILE=$(mktemp)
printf '{"Policy":"%s"}' "$POLICY_ESCAPED" > "$ATTR_FILE"
awslocal sqs set-queue-attributes --queue-url "$QUEUE_URL" --attributes file://"$ATTR_FILE"
rm -f "$ATTR_FILE"

SUB_ARN=$(awslocal sns subscribe --topic-arn "$TOPIC_ARN" --protocol sqs --notification-endpoint "$QUEUE_ARN" --query 'SubscriptionArn' --output text)
awslocal sns set-subscription-attributes --subscription-arn "$SUB_ARN" --attribute-name RawMessageDelivery --attribute-value true

echo "Localstack ready: topic=$TOPIC_ARN queue=$QUEUE_URL"
