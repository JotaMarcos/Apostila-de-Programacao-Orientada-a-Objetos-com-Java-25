#!/usr/bin/env bash
# Reenvia as mensagens de uma DLQ para a exchange de origem (após corrigir o consumidor).
# Uso: ./reprocessar-dlq.sh <fila-dlq> <exchange-destino>
set -euo pipefail
MGMT=${MGMT:-http://localhost:15672}; CRED=${CRED:-guest:guest}
FILA=$1; EXCHANGE=$2
curl -sf -u "$CRED" -H "content-type: application/json" -X POST \
  "$MGMT/api/queues/%2F/$FILA/get" -d '{"count":1000,"ackmode":"ack_requeue_false","encoding":"auto"}' \
| jq -c '.[]' | while read -r msg; do
  corpo=$(jq -c '{properties: {content_type: .properties.content_type, delivery_mode: 2},
                  routing_key: "", payload: .payload, payload_encoding: "string"}' <<<"$msg")
  curl -sf -u "$CRED" -H "content-type: application/json" -X POST \
    "$MGMT/api/exchanges/%2F/$EXCHANGE/publish" -d "$corpo" | jq -r '"reenviada: \(.routed)"'
done
