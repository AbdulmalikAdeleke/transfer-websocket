package com.example.transfer_websocket.config;

import com.example.transfer_websocket.handler.WebSocketHandler;
import jakarta.annotation.PreDestroy;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class InstanceCleanup {

    private final WebSocketHandler webSocketHandler;
    private final StringRedisTemplate redisTemplate;

    public InstanceCleanup(WebSocketHandler webSocketHandler, StringRedisTemplate redisTemplate) {
        this.webSocketHandler = webSocketHandler;
        this.redisTemplate = redisTemplate;
    }

    @PreDestroy
    public void cleanup() {
        // Remove all device → instance mappings from Redis
        webSocketHandler.getDeviceSessions().keySet().forEach(redisTemplate::delete);

        // Close all local WebSocket sessions
        webSocketHandler.getDeviceSessions().values().forEach(session -> {
            try {
                if (session.isOpen()) session.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        System.out.println("Instance cleanup complete. All device sessions closed and Redis keys removed.");
    }
}