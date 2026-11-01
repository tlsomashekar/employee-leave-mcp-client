package org.example.mcpclient;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class McpChatController {

    private final ChatClient chatClient;
    private final ToolCallbackProvider mcpTools;

    public McpChatController(
            ChatClient.Builder builder,
            ToolCallbackProvider mcpTools) {
        this.chatClient = builder.build();
        this.mcpTools = mcpTools;
    }

    @GetMapping("/mcp-chat")
    public String chat(@RequestParam String question) {
        return chatClient.prompt()
                .system("""
                        Answer the user's question accurately.
                        Use the available MCP tools when needed.
                        Do not invent employee leave balances.
                        """)
                .user(question)
                .tools(mcpTools)
                .call()
                .content();
    }
}
