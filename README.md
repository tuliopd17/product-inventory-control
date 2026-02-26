# Inventário Seguro com Controle de Concorrência

API em **Java 21** e **Spring Boot 3** para controle de estoque com proteção contra **race condition** e **overselling**, usando lock pessimista no banco (JPA `PESSIMISTIC_WRITE`).

## Stack

- Java 21  
- Spring Boot 3  
- Spring Web, Spring Data JPA  
- PostgreSQL  
- Lombok  
- Docker Compose (apenas PostgreSQL)  
- Swagger/OpenAPI (SpringDoc)

---

## O problema: Race Condition e Overselling

### O que é Race Condition?

**Race condition** ocorre quando dois ou mais processos/threads acessam o mesmo recurso compartilhado (no nosso caso, a quantidade em estoque) e o resultado final depende da ordem de execução. Em ambiente concorrente, essa ordem não é garantida.

### Cenário do problema

1. Produto tem **1 unidade** em estoque.  
2. **Usuário A** e **Usuário B** clicam em "Comprar" ao mesmo tempo.  
3. As duas requisições leem `quantidade = 1` quase simultaneamente.  
4. Ambas decidem que há estoque, decrementam e gravam: A grava `0`, B grava `0` (ou uma sobrescreve a outra).  
5. Resultado: **venderam 2 unidades tendo apenas 1** — isso é **overselling** (venda além do estoque).

Sem controle de concorrência, o sistema pode vender mais do que tem em estoque, gerando problemas logísticos, financeiros e de confiança.

### Como esta solução evita o Overselling

Usamos **lock pessimista** no banco de dados:

- No repositório, a busca do produto é feita com **`@Lock(LockModeType.PESSIMISTIC_WRITE)`**.
- Isso gera no PostgreSQL um **`SELECT ... FOR UPDATE`** na linha do produto.
- Enquanto a transação da **primeira** requisição não terminar (commit/rollback), **nenhuma outra transação** pode ler nem alterar essa linha.
- As demais requisições ficam **enfileiradas** no banco, esperando o lock ser liberado.
- Quando a segunda transação começa, ela já vê a quantidade **atualizada** (por exemplo, 0). Assim, não há venda além do estoque.

Ou seja: a concorrência é serializada na linha do produto, e o estoque nunca fica negativo por causa de duas compras simultâneas.

---

## Como rodar

### 1. Subir o PostgreSQL

```bash
docker compose up -d
```

### 2. Rodar a aplicação

```bash
./mvnw spring-boot:run
```

(No Windows: `mvnw.cmd spring-boot:run`.)

### 3. Documentação da API

- **Swagger UI:** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)  
- **OpenAPI JSON:** [http://localhost:8080/api-docs](http://localhost:8080/api-docs)

---

## Teste de carga (concorrência)

A API inicia com um produto de exemplo (id=1) com **quantidade 2**. O endpoint de compra aplica um **delay de 2 segundos** dentro da transação para facilitar testes.

### Script Python (recomendado)

Faz **5 requisições simultâneas** para `POST /api/comprar/1`:

```bash
python scripts/teste-carga-concorrencia.py http://localhost:8080 1
```

**Resultado esperado:** 2 respostas **200** (compra ok) e 3 respostas **409** (estoque insuficiente). Estoque final = 0, sem overselling.

Print do resultado:
![script-result](./assets/script.png)

### Script Shell (curl em paralelo)

```bash
chmod +x scripts/teste-carga-concorrencia.sh
./scripts/teste-carga-concorrencia.sh http://localhost:8080 1
```

---

## Endpoints principais

| Método | URL | Descrição |
|--------|-----|-----------|
| GET | /api/produtos | Lista produtos |
| GET | /api/produtos/{id} | Busca produto por ID |
| POST | /api/produtos | Cria produto |
| **POST** | **/api/comprar/{id}** | **Compra 1 unidade (lock pessimista + delay 2s)** |

---

## Onde está o `@Lock(LockModeType.PESSIMISTIC_WRITE)`?

No repositório **`ProdutoRepository`**:

- Método **`findByIdWithPessimisticWrite(Long id)`** anotado com **`@Lock(LockModeType.PESSIMISTIC_WRITE)`**.
- O serviço de compra usa **apenas** esse método para carregar o produto dentro da transação, garantindo que a linha fique travada até o fim da transação e que as requisições concorrentes sejam serializadas no banco, evitando overselling.

---
