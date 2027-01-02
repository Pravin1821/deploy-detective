# Deploy Detective

An AI agent that investigates whether a deployment caused a production error,
using logs, code changes and past incidents as evidence.

A learning project with sample data. Not production software.

## How it works

```mermaid
flowchart LR
    U[Engineer] --> A[agent-service]
    A --> V[(pgvector: past incidents)]
    A --> L[Ollama: qwen2.5:3b]
    A --> M[mcp-server]
    M --> G[Logs and Git history]
    A --> H[Human approves or rejects]
```

## Features
- Structured analysis: likely cause, severity, next checks
- RAG over past incidents with a similarity threshold
- MCP server with read-only tools: search logs, show recent changes
- Severity rule for critical services enforced in code
- Basic secret masking and prompt injection filtering
- Human approval step (approval only records the decision)

## Tech stack
Java 21, Spring Boot 4.2, Spring AI 2.1, Ollama, PostgreSQL + pgvector,
MCP, TypeScript (evals)

## Run it
Needs JDK 21+, Docker, Ollama and Node.js.

```powershell
ollama pull qwen2.5:3b
ollama pull nomic-embed-text
docker compose up -d
```

1. Run `sample-app` and POST `{ "amount": 500 }` to `localhost:8081/checkout`
   to create the error log.
2. Run `mcp-server`, then `agent-service` (`.\mvnw spring-boot:run` in each).
3. POST to `localhost:8080/api/investigations`:
   `{ "service": "payment-api", "message": "NullPointerException at checkout" }`
4. Approve with `POST /api/investigations/{id}/approve`.

## Evaluation
`npx tsx evals/run.mts`

| Run | Score |
|---|---|
| Baseline | 2/6 |
| After limiting evidence to the matching service (same cases) | 6/6 |
| With 3 new cases added | 8/9 |

The checks are simple: retrieved incident IDs and keywords in the cause.

## Known limitations
- An unrelated payment error is still blamed on the old coupon exception
- Logs and code are connected for one service only
- The prompt tells the model which tools to call
- Reviews are kept in memory and lost on restart
- Secret and injection filters are pattern based and can be bypassed

## Planned
- Hugging Face error classifier
- React dashboard