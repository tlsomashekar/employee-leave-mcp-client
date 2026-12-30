# Employee Leave MCP Client

[![CI](https://github.com/tlsomashekar/employee-leave-mcp-client/actions/workflows/ci.yml/badge.svg)](https://github.com/tlsomashekar/employee-leave-mcp-client/actions/workflows/ci.yml)

A Java / Spring AI companion application that uses Gemini to answer leave questions through a remote **Model Context Protocol (MCP)** tool. It consumes the leave server’s balance capability over Streamable HTTP.

Part of the [Employee Leave AI Assistant](https://github.com/tlsomashekar/employee-leave-ai-assistant). Shared concepts, diagrams for revision, interview questions, roadmap, experiment log, and the [session log](https://github.com/tlsomashekar/Handbook-ai/blob/main/docs/SESSION-LOG.md) live in the separate [Handbook-ai repository](https://github.com/tlsomashekar/Handbook-ai).

## How it works

```mermaid
sequenceDiagram
    actor User
    participant App as Client application :8081
    participant LLM as Gemini
    participant Server as Leave MCP server :8080
    App->>Server: Initialize and discover tools
    Server-->>App: Balance tool description and input schema
    User->>App: What is John's leave balance?
    App->>LLM: Question and tool definitions
    LLM-->>App: Request tool with employeeName John
    App->>Server: Invoke balance tool
    Server-->>App: John has 12 leave days remaining
    App->>LLM: Tool result
    LLM-->>App: Natural-language answer
    App-->>User: Answer
```

This shows the intended successful path. The model chooses whether to request a tool; the application and MCP infrastructure execute it. The model does not connect to the server itself.

## Run

Requirements: Java 21, a Gemini API key, and the companion server running on port 8080. This client listens on port 8081.

```powershell
$env:GEMINI_API_KEY = "your-api-key"
.\mvnw.cmd spring-boot:run
```

```bash
export GEMINI_API_KEY="your-api-key"
./mvnw spring-boot:run
```

Then, in PowerShell:

```powershell
Invoke-RestMethod 'http://localhost:8081/mcp-chat?question=What%20is%20John%27s%20leave%20balance%3F'
```

`application.yml` configures a synchronous MCP client, Streamable HTTP, server URL `http://localhost:8080`, and a 30-second MCP request timeout. That does not establish an end-to-end budget for every model and tool operation.

## Code navigation

| File | Responsibility |
| --- | --- |
| `McpClientApplication.java` | Spring Boot entry point |
| `McpChatController.java` | Pass question and discovered tool callbacks to `ChatClient` |
| `application.yml` | Model and MCP transport configuration |

## Current status

Updated 29 December 2026 — see the [session log](https://github.com/tlsomashekar/Handbook-ai/blob/main/docs/SESSION-LOG.md) for evidence.

- Builds at **Java 21**: the release-17 mismatch is fixed — `java.version=21` now drives the compiler release (commit `f09d5a3`).
- Spring AI BOM is **2.1.1** (upgraded from 2.0.1 in the same commit). Startup and end-to-end MCP behavior after the bump are **not yet re-verified** — recorded as an open item.
- A CI workflow now runs the same offline build as the server repo; the badge reflects it once the first push completes.
- Both apps were run successfully by the owner and produced outputs; the reviewed end-to-end model/tool trace is still to be captured as a recorded experiment.
- Only balance is currently exposed over MCP; the server’s local tools offer additional capabilities.
- Memory, employee authorization, and custom API failure handling are not implemented.

Next exercises: capture the live discovery/invocation trace, run server-up session for M5 evidence, Gemini comparison after quota reset, and update SESSION-LOG.md with recorded experiments.

## Knowledge bank

See [Handbook-ai](https://github.com/tlsomashekar/Handbook-ai) for the learning handbook, [session log](https://github.com/tlsomashekar/Handbook-ai/blob/main/docs/SESSION-LOG.md), and [interview question bank](https://github.com/tlsomashekar/Handbook-ai/blob/main/interviews/QUESTIONS.md).
