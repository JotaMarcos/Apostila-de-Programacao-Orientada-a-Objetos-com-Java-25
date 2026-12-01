#!/usr/bin/env bash
# Demonstração ponta a ponta: pedidos -> outbox -> RabbitMQ -> otimização -> rota -> expedição.
set -euo pipefail
API=${API:-http://localhost:8080}
OTM=${OTM:-http://localhost:8081}
TOKEN=$(java "$(dirname "$0")/GerarToken.java")
AUTH=(-H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json")

criar_pedido() { # bairro latitude longitude sku quantidade
  curl -sf "${AUTH[@]}" -X POST "$API/api/pedidos" -d @- <<JSON | jq -r '.id'
{"cnpjCliente":"04567890000155",
 "endereco":{"logradouro":"Entrega $1","bairro":"$1","latitude":$2,"longitude":$3},
 "itens":[{"sku":"$4","quantidade":$5}]}
JSON
}

echo "1) Registrando pedidos"
P1=$(criar_pedido "Ponta Negra" -3.0647 -60.1028 ACAI-POLPA-1KG 12)
P2=$(criar_pedido "Distrito Industrial" -3.1150 -59.9800 FARINHA-UARINI-1KG 30)
P3=$(criar_pedido "Centro" -3.1303 -60.0234 CASTANHA-500G 8)
printf '   %s\n' "$P1" "$P2" "$P3"

echo "2) Saldo de estoque após a reserva"
curl -sf "${AUTH[@]}" "$API/api/estoque/ACAI-POLPA-1KG" | jq -c .

sleep 2
DATA=$(TZ=America/Manaus date +%F)
echo "3) Planejando o roteiro de $DATA no serviço de otimização"
ROTEIRO=$(curl -sf -X POST "$OTM/api/roteiros?data=$DATA")
echo "$ROTEIRO" | jq -c '{paradas, distanciaTotalKm, sequencia: [.sequencia[].bairro]}'

sleep 2
echo "4) Situação dos pedidos após o consumo da rota pela expedição"
for P in "$P1" "$P2" "$P3"; do
  curl -sf "${AUTH[@]}" "$API/api/pedidos/$P" | jq -c '{bairro, status, ordemEntrega, valorTotal}'
done
