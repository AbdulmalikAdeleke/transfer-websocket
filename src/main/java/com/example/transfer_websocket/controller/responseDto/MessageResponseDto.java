package com.example.transfer_websocket.controller.responseDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageResponseDto {
    private String status;       // e.g., "success" or "error"
    private String deviceId;
    private String message;      // either sent message or error message
}