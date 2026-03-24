package com.example.transfer_websocket.handler;

import com.example.transfer_websocket.cryptoUtils.Crypto;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class WebSocketHandler extends TextWebSocketHandler {

    // deviceId -> session
    private final Map<String, WebSocketSession> deviceSessions = new ConcurrentHashMap<>();

    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * === onOpen ===
     */
    @Override
    public void afterConnectionEstablished(@NonNull WebSocketSession session) {
        System.out.println("Connected: " + session.getId());
    }

    /**
     * === onMessage ===
     */
    @Override
    protected void handleTextMessage(@NonNull WebSocketSession session, @NonNull TextMessage message) throws Exception {

        // Parse the JSON payload
        JsonNode json = mapper.readTree(message.getPayload());

         //  Decrypt the payload if using RSA/AES hybrid - Uncomment all to decrypt
//        String decryptedJsonString;
//        try {
//           // decryptedJsonString = Crypto.decryptRSA(json.get("payload").asText(), "KEY"); // or hybrid decrypt
//        } catch (Exception e) {
//            e.printStackTrace();
//            session.close(CloseStatus.BAD_DATA);
//            return;
//        }
//        JsonNode decryptedJson = mapper.readTree(decryptedJsonString);

        // change json to decryptedJson here if encryption/decryption enabled
       String intent = json.has("intent") ? json.get("intent").textValue() : "";
        // === REGISTER DEVICE ===
        if ("register".equalsIgnoreCase(intent)) {

            String deviceId = json.has("deviceId") ? json.get("deviceId").textValue() : "";
            if (deviceId == null || deviceId.isEmpty()) // OR check-if deviceId NOT in list of registered terminals FROM DB
            {
                session.close(CloseStatus.BAD_DATA);
                return;
            }

            //Save deviceId to db - Schema like (deviceId, status, createdAt?, updatedAt?)

            // Store deviceId inside session attributes - for closing connection
            session.getAttributes().put("deviceId", deviceId);

            // Replace existing connection if same device reconnects
            WebSocketSession existing = deviceSessions.put(deviceId, session);
            if (existing != null && existing.isOpen()) {
                existing.close(CloseStatus.NORMAL);
            }

            System.out.println("REGISTERED: " + deviceId + " with " + session.getId());
        }
    }

    /**
     * === onClose ===
     */
    @Override
    public void afterConnectionClosed(@NonNull WebSocketSession session, CloseStatus status) {

        String deviceId = (String) session.getAttributes().get("deviceId");
        if (deviceId != null) {
            deviceSessions.remove(deviceId);
        }
    }

    @Override
    public void handleTransportError(@NonNull WebSocketSession session, Throwable exception) throws Exception {
        // Log the error
        String deviceId = (String) session.getAttributes().get("deviceId");
        System.err.println("Transport error for device " + deviceId + " (session " + session.getId() + "): " + exception.getMessage());
        exception.printStackTrace();

        // Clean up session map if session is still open or partially connected
        if (deviceId != null) {
            deviceSessions.remove(deviceId);
        }

        // Optionally close the session if still open
        if (session.isOpen()) {
            session.close(CloseStatus.SERVER_ERROR);
        }
    }

    /**
     * === Send to specific device ===
     */
    public void sendToDevice(String deviceId, String message) throws IOException {

        WebSocketSession session = deviceSessions.get(deviceId);

        if (session != null && session.isOpen()) {
            sendRaw(session, "{\"type\":\"message\",\"content\":\"" + message + "\"}");
        } else {
            System.out.println("Device not connected: " + deviceId);
        }
    }

    private void sendRaw(WebSocketSession session, String json) throws IOException {
        try {
            // Encrypt Message
//            String encrypted = Crypto.encryptRSA(json, "KEY");
//            session.sendMessage(new TextMessage(encrypted));

            session.sendMessage(new TextMessage(json));

        } catch (Exception e) {
            e.printStackTrace();
            throw new IOException("Failed to encrypt message", e);
        }
    }

    public boolean isDeviceConnected(String deviceId) {
        return deviceSessions.containsKey(deviceId) && deviceSessions.get(deviceId).isOpen();
    }

    public Map<String, WebSocketSession> getDeviceSessions() {
        return Collections.unmodifiableMap(deviceSessions);
    }
}