package com.petlink.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petlink.repository.PairRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
public class PetLinkWebSocketHandler extends TextWebSocketHandler {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    private final ConcurrentHashMap<String, WebSocketSession> sessions = new ConcurrentHashMap<String, WebSocketSession>();

    private final PairRepository pairRepository;
    private final ObjectMapper objectMapper;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Map<String, String> params = parseQuery(session.getUri().getQuery());
        String userId = params.get("userId");
        String pairId = params.get("pairId");

        if (userId == null || pairId == null) {
            session.close(CloseStatus.BAD_DATA);
            return;
        }

        session.getAttributes().put("userId", userId);
        session.getAttributes().put("pairId", pairId);
        sessions.put(userId, session);

        // 通知对方：我上线了
        String partnerUserId = resolvePartner(pairId, userId);
        if (partnerUserId != null) {
            push(partnerUserId, buildJson("PAIR_CONNECTED", null, null));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String userId = (String) session.getAttributes().get("userId");
        if (userId != null) {
            sessions.remove(userId, session);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        // 暂不处理客户端上行消息
    }

    /**
     * 向指定用户推送 JSON 消息，线程安全。
     */
    public void push(String userId, String json) {
        WebSocketSession session = sessions.get(userId);
        if (session == null || !session.isOpen()) return;
        try {
            synchronized (session) {
                session.sendMessage(new TextMessage(json));
            }
        } catch (IOException ignored) {
        }
    }

    /**
     * 查出 pairId 对应的另一方 userId。
     */
    public String resolvePartner(String pairId, String userId) {
        return pairRepository.findById(pairId)
                .map(pair -> userId.equals(pair.getUserAId()) ? pair.getUserBId() : pair.getUserAId())
                .orElse(null);
    }

    /**
     * 构造推送 JSON：type / 可选 emotion / 可选 note / timestamp。
     */
    public String buildJson(String type, String emotion, String note) {
        try {
            Map<String, Object> msg = new LinkedHashMap<String, Object>();
            msg.put("type", type);
            if (emotion != null) msg.put("emotion", emotion);
            if (note != null)    msg.put("note", note);
            msg.put("timestamp", LocalDateTime.now().format(FORMATTER));
            return objectMapper.writeValueAsString(msg);
        } catch (Exception e) {
            return "{\"type\":\"" + type + "\",\"timestamp\":\"" + LocalDateTime.now().format(FORMATTER) + "\"}";
        }
    }

    private static Map<String, String> parseQuery(String query) {
        Map<String, String> params = new HashMap<String, String>();
        if (query == null || query.isEmpty()) return params;
        for (String kv : query.split("&")) {
            String[] parts = kv.split("=", 2);
            if (parts.length == 2) {
                params.put(parts[0], parts[1]);
            }
        }
        return params;
    }
}
