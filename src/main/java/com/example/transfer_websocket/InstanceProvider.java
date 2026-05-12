package com.example.transfer_websocket;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class InstanceProvider {
    private final String instanceId;

    public InstanceProvider() {
        // Unique instance ID per WebSocket server
        this.instanceId = UUID.randomUUID().toString();
        System.out.println("Starting WebSocket instance: " + instanceId);
    }

    public String getInstanceId() {
        return instanceId;
    }

    public String getChannelName() {
        return "ws-instance-" + instanceId;
    }
}