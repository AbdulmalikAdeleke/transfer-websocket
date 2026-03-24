package com.example.transfer_websocket.controller;

import com.example.transfer_websocket.controller.requestDto.Dto;
import com.example.transfer_websocket.controller.responseDto.MessageResponseDto;
import com.example.transfer_websocket.handler.WebSocketHandler;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;

@RestController
@RequestMapping("/api/device")
public class MessageController {
    private final WebSocketHandler webSocketHandler;

    public MessageController(WebSocketHandler webSocketHandler) {
        this.webSocketHandler = webSocketHandler;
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

        // Parse string to number
        long amt = Long.parseLong(amount);

        // Format with commas
        String formattedAmount = NumberFormat.getNumberInstance(Locale.US).format(amt);

        // Build message with Naira sign
        String message = String.format(
                "\u20A6%s received from %s via %s.",
                formattedAmount,
                deviceMessage.getSender(),
                deviceMessage.getBank().replace("_", "")
        );

        System.out.println(message);
        try {

            if (!webSocketHandler.isDeviceConnected(deviceId)) {
                return new MessageResponseDto("error", deviceId, "Device not connected");
            }
            webSocketHandler.sendToDevice(deviceId, message);

            return new MessageResponseDto("success", deviceId, "");
        } catch (IOException e) {
            e.printStackTrace();
            return new MessageResponseDto("error", deviceId, "Failed to send message: " + e.getMessage());
        }
    }
}

