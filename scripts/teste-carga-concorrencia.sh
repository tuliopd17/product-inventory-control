#!/usr/bin/env bash
# Teste de carga: 5 chamadas simultâneas para POST /api/comprar/{id}
# Prova que o sistema enfileira e não vende estoque negativo.
#
# Uso: ./scripts/teste-carga-concorrencia.sh [base_url] [produto_id]
# Exemplo: ./scripts/teste-carga-concorrencia.sh http://localhost:8080 1

BASE_URL="${1:-http://localhost:8080}"
PRODUTO_ID="${2:-1}"

echo "Teste de concorrência: 5 requisições simultâneas para POST $BASE_URL/api/comprar/$PRODUTO_ID"
echo ""

# Dispara 5 curls em background
for i in 1 2 3 4 5; do
  curl -s -w "\nReq $i: HTTP %{http_code}\n" -X POST "$BASE_URL/api/comprar/$PRODUTO_ID" &
done
wait

echo ""
echo "Conclusão: Verifique acima. Esperado: 2x 200 e 3x 409 (se produto tinha quantidade 2)."
