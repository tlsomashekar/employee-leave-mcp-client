package org.example.mcpclient;

import java.util.List;

import io.modelcontextprotocol.client.McpSyncClient;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

/**
 * Startup health reporting for the lazy MCP connection (Milestone 6 / ops).
 *
 * The Spring AI 2.1.1 synchronous MCP client connects lazily: with the server
 * unreachable the context still starts and Tomcat still binds, so the client
 * looks healthy while its tools are unusable (see {@link McpServerDownTest}).
 * This indicator makes that degraded state visible on the actuator health
 * surface by actively pinging each configured MCP connection.
 *
 * Offline behavior: the ping is a real network round trip, so this indicator
 * reports DOWN when the server is unreachable. It does not require a model
 * call or a Gemini API key.
 */
@Component("mcp")
public class McpHealthIndicator implements HealthIndicator {

    private final List<McpSyncClient> mcpClients;

    public McpHealthIndicator(List<McpSyncClient> mcpClients) {
        this.mcpClients = mcpClients;
    }

    @Override
    public Health health() {
        if (mcpClients.isEmpty()) {
            return Health.unknown().withDetail("connections", 0).build();
        }
        int reachable = 0;
        for (McpSyncClient client : mcpClients) {
            try {
                client.ping();
                reachable++;
            } catch (Exception ex) {
                return Health.down()
                        .withDetail("unreachableConnection", client.getClientInfo().name())
                        .withException(ex)
                        .build();
            }
        }
        return Health.up()
                .withDetail("connections", mcpClients.size())
                .withDetail("reachable", reachable)
                .build();
    }
}
