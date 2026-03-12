package com.backus.registro.infrastructure.adapters.websocket;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final NativeWebSocketHandler nativeWebSocketHandler;

    public WebSocketConfig(NativeWebSocketHandler nativeWebSocketHandler) {
        this.nativeWebSocketHandler = nativeWebSocketHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(nativeWebSocketHandler, "/ws-alerts")
                .setAllowedOrigins("*");
    }
}
