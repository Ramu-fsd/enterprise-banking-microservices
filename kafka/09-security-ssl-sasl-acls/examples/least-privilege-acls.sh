#!/usr/bin/env bash
# Illustrative ACL commands. Validate principal mapping, authorizer and resource patterns first.

# Payment producer: write to payment-events.
kafka-acls.sh --bootstrap-server broker1:9093 \
  --command-config admin-client.properties \
  --add --allow-principal User:payment-service \
  --operation Write --operation Describe \
  --topic payment-events

# Fraud consumer: read payment-events.
kafka-acls.sh --bootstrap-server broker1:9093 \
  --command-config admin-client.properties \
  --add --allow-principal User:fraud-service \
  --operation Read --operation Describe \
  --topic payment-events

# Fraud consumer: read its own consumer group.
kafka-acls.sh --bootstrap-server broker1:9093 \
  --command-config admin-client.properties \
  --add --allow-principal User:fraud-service \
  --operation Read \
  --group fraud-service
