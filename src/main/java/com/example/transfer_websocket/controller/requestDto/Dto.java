package com.example.transfer_websocket.controller.requestDto;

import lombok.Getter;

@Getter
public class Dto {
    private String deviceId;
    private String amount;
    private String bank;
    private String sender;
}
