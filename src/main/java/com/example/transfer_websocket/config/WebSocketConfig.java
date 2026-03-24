package com.example.transfer_websocket.config;

import com.example.transfer_websocket.handler.WebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final WebSocketHandler handler;
//    private final AuthHandshakeInterceptor interceptor;

//    public WebSocketConfig(ChatWebSocketHandler handler,
//                           AuthHandshakeInterceptor interceptor) {
//        this.handler = handler;
//        this.interceptor = interceptor;
//    }

    public WebSocketConfig(WebSocketHandler handler) {
        this.handler = handler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(handler, "/api/ws")
                .setAllowedOrigins("*");
    }
}
