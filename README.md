# Employee Leave MCP Client

A Java / Spring AI companion application that uses Gemini to answer leave questions through a remote **Model Context Protocol (MCP)** tool. Learn tool discovery, remote invocation, and the boundary between a model and business data.

Part of the [Employee Leave AI Assistant](https://github.com/tlsomashekar/employee-leave-ai-assistant). Its `docs/` directory contains the shared learning handbook, roadmap, and experiment log.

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

- Source compiles; the 1 November 2026 Maven run executed **0 tests** because test annotations are disabled.
- End-to-end model/tool behavior has not been verified by the review.
- Only balance is currently exposed over MCP; the server’s local tools offer additional capabilities.
- Memory, employee authorization, and custom API failure handling are not implemented.
- The compiler reported release 17 despite source/target properties set to 21; aligning configuration is planned.

Next exercises: test discovery/invocation, expose policy and date tools, verify local/remote parity, and demonstrate server-down behavior.

## Interview questions

1. What does MCP add compared with calling a Java method directly?
2. Who chooses the tool, and who executes it?
3. How does the model learn the tool’s arguments?
4. What happens when the server is unavailable?
5. Where should employee authorization be enforced?

The main project’s handbook provides short answers, diagrams, and follow-up experiments.
