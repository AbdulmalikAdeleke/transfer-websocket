package com.example.transfer_websocket.controller;

import com.example.transfer_websocket.InstanceProvider;
import com.example.transfer_websocket.controller.requestDto.Dto;
import com.example.transfer_websocket.controller.responseDto.MessageResponseDto;
import com.example.transfer_websocket.handler.WebSocketHandler;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;

@RestController
@RequestMapping("/api/device")
public class MessageController {
    private final WebSocketHandler webSocketHandler;
    private final StringRedisTemplate redisTemplate;

    private final InstanceProvider instanceProvider;


    public MessageController(WebSocketHandler webSocketHandler, StringRedisTemplate redisTemplate, InstanceProvider instanceProvider) {
        this.webSocketHandler = webSocketHandler;
        this.redisTemplate = redisTemplate;
        this.instanceProvider = instanceProvider;
    }

    @GetMapping("/health")
    public MessageResponseDto healthCheck() {
        boolean isWebSocketAlive = !webSocketHandler.getDeviceSessions().isEmpty(); // simple check
        String status = isWebSocketAlive ? "UP" : "NO_CONNECTED_DEVICES";
        return new MessageResponseDto(status, null, "WebSocket sessions: " + webSocketHandler.getDeviceSessions().size());
    }

    @PostMapping("/send")
    public MessageResponseDto sendMessage(@RequestBody Dto deviceMessage) {

        String deviceId = deviceMessage.getDeviceId();
        String amount = deviceMessage.getAmount();

        // Format amount
        long amt = Long.parseLong(amount);
        String formattedAmount = NumberFormat.getNumberInstance(Locale.US).format(amt);

        String message = String.format(
                "\u20A6%s received from %s via %s.",
                formattedAmount,
                deviceMessage.getSender(),
                deviceMessage.getBank().replace("_", "")
        );

        try {
            //  Lookup instanceId from Redis
            String instanceId = redisTemplate.opsForValue().get(deviceId);

            if (instanceId == null) {
                return new MessageResponseDto("error", deviceId, "Device not connected");
            }

            //  Build payload for Redis
            ObjectNode payload = new ObjectMapper().createObjectNode();
            payload.put("deviceId", deviceId);
            payload.put("message", message);

            //  Publish to correct instance channel

            redisTemplate.convertAndSend(resolveChannel(instanceId), payload.toString());

            return new MessageResponseDto("success", deviceId, "");

        } catch (Exception e) {
            e.printStackTrace();
            return new MessageResponseDto("error", deviceId, "Failed to send message: " + e.getMessage());
        }
    }

    @GetMapping("/test-pub")
    public String testPublish() {
        String channelName = instanceProvider.getChannelName();
        String message = "Hello from Spring Boot at " + System.currentTimeMillis();

        ObjectNode payload = new ObjectMapper().createObjectNode();
        //payload.put("deviceId", deviceId);
        payload.put("message", message);

        redisTemplate.convertAndSend(channelName, payload.toString());

        return "sent to Redis: " + channelName;
    }

    private String resolveChannel(String instanceId) {
        return "ws-instance-" + instanceId;
    }
}

