# AI Warehouse — Jmix + Spring AI demo

Companion project for the two-part article series **"AI agent for a warehouse in Jmix"**.

The application demonstrates how to build an LLM-driven agent that operates on warehouse
data (products, warehouses, stock levels, replenishment requests) as a part of a Jmix
application — using `@Tool`-annotated methods, `DataManager`, Jmix security policies,
and a metadata-aware system prompt.

## Stack

- [Jmix](https://www.jmix.io) 2.8.1 (FlowUI, Eclipselink, security)
- [Spring AI](https://docs.spring.io/spring-ai/reference/) 1.0.0
- [Ollama](https://ollama.com/) running locally, `qwen2.5:7b` chat model
- HSQLDB embedded database

## What's inside

- **Entities:** `Product`, `Warehouse`, `StockItem` (composition under `Warehouse`),
  `ReplenishmentRequest`.
- **Read tools:** `findProducts`, `listWarehouses`, `getStock`, `findOutOfStockByCategory`
  (in `com.company.aiwarehouse.agent.tool.WarehouseAgentTools`).
- **Write tools:** `reserveStock`, `createReplenishmentRequest`
  (in `com.company.aiwarehouse.agent.tool.WarehouseWriteTools`).
- **Agent configuration:** `AgentConfig` builds a `ChatClient` with a system prompt that
  includes an auto-generated domain description via `DomainPromptBuilder` (Jmix `Metadata`).
- **UI:** a single `WarehouseAgentView` for free-form questions, plus standard CRUD views
  for products / warehouses / replenishment requests.
- **Seed data:** an `ApplicationRunner` (`WarehouseSeedData`) populates a small coffee
  catalogue across three European warehouses (Hamburg, Rotterdam, Antwerp).

## Prerequisites

- Java 17 or 21
- [Ollama](https://ollama.com/download) installed and running on `http://localhost:11434`
- The `qwen2.5:7b` model pulled:
  ```bash
  ollama pull qwen2.5:7b
  ```

## Running

```bash
./gradlew bootRun
```

The application starts at <http://localhost:8088>.

Default credentials:
- Login: `admin`
- Password: `admin`

Open **Warehouse Agent** in the side menu, type a question, e.g.

> What dark roast coffee do we have in Hamburg?

On CPU-only hardware expect ~30–90 seconds per full conversation (4–6 round-trips to
the local model). On GPU or via a hosted API this drops to a few seconds.

## Where to go from here

- Article part 1 (foundations and read tools) — see the blog post.
- Article part 2 (write tools, security, metadata-aware prompt, validation) — see the blog post.
- [Jmix Documentation](https://docs.jmix.io)
- [Spring AI Reference](https://docs.spring.io/spring-ai/reference/)
- Original Spring-only tutorial this demo is built on:
  https://www.infoworld.com/article/4150199/spring-ai-tutorial-building-ai-agents-with-spring-ai.html
