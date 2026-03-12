package com.backus.registro.infrastructure.adapters.websocket;

import com.backus.registro.application.service.ReportConfirmedEvent;
import com.backus.registro.application.service.ReportNotificationPort;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WebSocketReportNotifier implements ReportNotificationPort {

    private final NativeWebSocketHandler webSocketHandler;
    private final ObjectMapper objectMapper;

    @Override
    public void notifyReport(ReportConfirmedEvent event) {
        try {
            String json = objectMapper.writeValueAsString(event);
            webSocketHandler.broadcast(json);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
