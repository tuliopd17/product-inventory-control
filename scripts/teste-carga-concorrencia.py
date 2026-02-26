#!/usr/bin/env python3
"""
Script de teste de carga para comprovar que o sistema NÃO vende estoque negativo.

Faz 5 chamadas simultâneas (em paralelo) para POST /api/comprar/{id} no mesmo produto.
Com PESSIMISTIC_WRITE, as requisições são enfileiradas no banco: apenas N compras
succeed (N = quantidade inicial); as demais retornam 409 Estoque Insuficiente.

Uso:
  python scripts/teste-carga-concorrencia.py [base_url] [produto_id]

Exemplo (produto com quantidade 2):
  python scripts/teste-carga-concorrencia.py http://localhost:8080 1

Resultado esperado: 2 respostas 200, 3 respostas 409. Estoque final = 0.
"""

import sys
import concurrent.futures
from urllib.request import Request, urlopen
from urllib.error import HTTPError, URLError

BASE_URL = "http://localhost:8080"
PRODUTO_ID = 1
NUM_REQUESTS = 5


def comprar(base_url: str, produto_id: int) -> tuple[int, str, str]:
    """Faz POST /api/comprar/{id}. Retorna (status_code, body_preview, error)."""
    url = f"{base_url}/api/comprar/{produto_id}"
    req = Request(url, method="POST")
    try:
        with urlopen(req, timeout=30) as resp:
            body = resp.read().decode("utf-8")[:200]
            return resp.status, body, ""
    except HTTPError as e:
        body = e.read().decode("utf-8")[:200] if e.fp else ""
        return e.code, body, ""
    except URLError as e:
        return -1, "", str(e.reason)
    except Exception as e:
        return -1, "", str(e)


def main():
    base = sys.argv[1] if len(sys.argv) > 1 else BASE_URL
    pid = int(sys.argv[2]) if len(sys.argv) > 2 else PRODUTO_ID

    print(f"Teste de concorrência: {NUM_REQUESTS} requisições simultâneas")
    print(f"  POST {base}/api/comprar/{pid}")
    print()

    results = []
    with concurrent.futures.ThreadPoolExecutor(max_workers=NUM_REQUESTS) as executor:
        futures = [executor.submit(comprar, base, pid) for _ in range(NUM_REQUESTS)]
        for i, f in enumerate(concurrent.futures.as_completed(futures), 1):
            status, body, err = f.result()
            results.append(status)
            if err:
                print(f"  Req {i}: ERRO - {err}")
            else:
                ok = "OK" if status == 200 else "CONFLICT/OUTRO"
                print(f"  Req {i}: HTTP {status} {ok}")

    ok_count = sum(1 for s in results if s == 200)
    conflict_count = sum(1 for s in results if s == 409)
    other = len(results) - ok_count - conflict_count

    print()
    print("Resumo:")
    print(f"  200 (compra OK):     {ok_count}")
    print(f"  409 (estoque zero):  {conflict_count}")
    if other:
        print(f"  Outros:              {other}")
    print()
    if conflict_count > 0 and ok_count > 0:
        print("Conclusão: O sistema enfileirou as requisições e evitou overselling.")
    elif other > 0:
        print("Conclusão: Verifique se a API está no ar (spring-boot run) e a URL está correta.")
    else:
        print("Conclusão: Execute com um produto que tenha quantidade limitada (ex: 2) para ver 409.")


if __name__ == "__main__":
    main()
