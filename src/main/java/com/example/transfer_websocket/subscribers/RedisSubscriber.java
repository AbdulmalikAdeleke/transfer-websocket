package com.example.transfer_websocket.subscribers;

import com.example.transfer_websocket.handler.WebSocketHandler;
import org.jspecify.annotations.Nullable;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;

@Component
public class RedisSubscriber implements MessageListener {

    private final WebSocketHandler webSocketHandler;

    public RedisSubscriber(WebSocketHandler webSocketHandler) {
        this.webSocketHandler = webSocketHandler;
    }
    
    @Override
    public void onMessage(Message message, byte @Nullable [] pattern) {
        try {
            String payload = new String(message.getBody(), StandardCharsets.UTF_8);
            System.out.println("Redis message received: " + payload);

            JsonNode json = new ObjectMapper().readTree(payload);
            String deviceId = json.get("deviceId").asText();
            String msg = json.get("message").asText();

            webSocketHandler.sendToDevice(deviceId, msg);
        } catch (Exception e) {
            e.printStackTrace();
        }   
    }
}