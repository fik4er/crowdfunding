package ru.pcb.notifications.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class NotificationWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(NotificationWebSocketHandler.class);

    private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws IOException {
        sessions.add(session);

        String connectedJson = """
                {
                  "type": "CONNECTED",
                  "message": "Подключено",
                  "activeConnections": %d
                }
                """.formatted(sessions.size());

        session.sendMessage(new TextMessage(connectedJson));

        log.info("WebSocket-клиент подключён: sessionId={}, activeConnections={}",
                session.getId(),
                sessions.size());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session);

        log.info("WebSocket-клиент отключён: sessionId={}, status={}, activeConnections={}",
                session.getId(),
                status,
                sessions.size());
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        sessions.remove(session);

        log.warn("WebSocket transport error: sessionId={}, activeConnections={}",
                session.getId(),
                sessions.size(),
                exception);

        closeQuietly(session);
    }

    public void broadcast(String json) {
        TextMessage message = new TextMessage(json);

        for (WebSocketSession session : sessions) {
            if (!session.isOpen()) {
                sessions.remove(session);
                continue;
            }

            try {
                session.sendMessage(message);
            } catch (Exception exception) {
                sessions.remove(session);
                closeQuietly(session);

                log.warn("Не удалось отправить WebSocket-уведомление: sessionId={}",
                        session.getId(),
                        exception);
            }
        }
    }

    public int activeConnections() {
        return sessions.size();
    }

    private void closeQuietly(WebSocketSession session) {
        try {
            if (session.isOpen()) {
                session.close();
            }
        } catch (IOException exception) {
            log.debug("Ошибка при закрытии WebSocket-сессии: sessionId={}",
                    session.getId(),
                    exception);
        }
    }
}