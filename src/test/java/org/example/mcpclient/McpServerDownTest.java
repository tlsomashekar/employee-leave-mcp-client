package org.example.mcpclient;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Records the server-down failure mode (Milestone 5) — ACTUAL behavior,
 * verified by the first version of this test failing on its fail-fast
 * assumption.
 *
 * With the MCP server unreachable (nothing listens on the dead port), the
 * Spring AI 2.1.1 synchronous MCP client does NOT fail at startup: the
 * application context starts and Tomcat binds. The MCP connection is lazy —
 * the failure surfaces on the first tool invocation, not during boot.
 *
 * Recorded consequence: a dead MCP server produces a client that looks
 * healthy but cannot use its tools. The planned improvement is explicit
 * startup health reporting (or a health-check surface) so operators can see
 * the degraded state — tracked in the roadmap's observability/ops items.
 *
 * Offline: no real MCP server, no model call (a dummy API key satisfies
 * property binding), connection refused on localhost is instant.
 */
class McpServerDownTest {

    private static final int DEAD_PORT = 59999; // nothing listens here

    @Test
    void clientStartsLazilyWhenMcpServerIsUnreachable() {
        Map<String, Object> props = new HashMap<>();
        props.put("server.port", "0"); // let the OS pick a free port
        props.put("spring.ai.google.genai.api-key", "dummy-key-offline-test");
        props.put("spring.ai.mcp.client.request-timeout", "2s");
        props.put("spring.ai.mcp.client.streamable-http.connections.leave-server.url",
                "http://localhost:" + DEAD_PORT);

        ConfigurableApplicationContext ctx = new SpringApplicationBuilder(
                McpClientApplication.class)
                .properties(props)
                .run();
        try {
            assertNotNull(ctx, "context must start even when the MCP server is down (lazy connection)");
            assertTrue(ctx.isActive());
        } finally {
            ctx.close();
        }
    }
}
