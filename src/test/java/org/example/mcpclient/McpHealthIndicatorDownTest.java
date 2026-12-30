package org.example.mcpclient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.boot.actuate.health.Status;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Records the degraded-state surface (Milestone 6 / ops) — ACTUAL behavior.
 *
 * Companion to {@link McpServerDownTest}: that test proved the context starts
 * with the MCP server unreachable (lazy connection); this test proves the
 * health indicator makes the same degraded state visible, so operators no
 * longer see a healthy-looking client that cannot use its tools.
 *
 * Offline: no real MCP server, no model call (a dummy API key satisfies
 * property binding), connection refused on localhost is instant.
 */
class McpHealthIndicatorDownTest {

    private static final int DEAD_PORT = 59999; // nothing listens here

    @Test
    void healthReportsDownWhenMcpServerIsUnreachable() {
        Map<String, Object> props = new HashMap<>();
        props.put("server.port", "0");
        props.put("spring.ai.google.genai.api-key", "dummy-key-offline-test");
        props.put("spring.ai.mcp.client.request-timeout", "2s");
        props.put("spring.ai.mcp.client.streamable-http.connections.leave-server.url",
                "http://localhost:" + DEAD_PORT);

        ConfigurableApplicationContext ctx = new SpringApplicationBuilder(
                McpClientApplication.class)
                .properties(props)
                .run();
        try {
            HealthIndicator indicator = ctx.getBean("mcp", HealthIndicator.class);
            assertNotNull(indicator, "health indicator bean must exist");
            Health health = indicator.health();
            assertEquals(Status.DOWN, health.getStatus(),
                    "health must be DOWN when the MCP server is unreachable");
        } finally {
            ctx.close();
        }
    }
}
