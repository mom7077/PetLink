package com.petlink.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.petlink.entity.EmotionRecord;
import com.petlink.entity.Pair;
import com.petlink.repository.EmotionRepository;
import com.petlink.repository.PairRepository;
import com.petlink.websocket.PetLinkWebSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class EmotionService {

    private static final Set<String> VALID_EMOTIONS = new HashSet<>(
            Arrays.asList("happy", "sleepy", "working", "missing", "sad", "eating")
    );
    private static final String REDIS_KEY_PREFIX = "emotion:";
    private static final long TTL_HOURS = 24;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private final EmotionRepository emotionRepository;
    private final PairRepository pairRepository;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final PetLinkWebSocketHandler wsHandler;

    @Transactional
    public Map<String, Object> post(String userId, String pairId, String emotion, String note) {
        if (!VALID_EMOTIONS.contains(emotion)) {
            Map<String, Object> result = new LinkedHashMap<String, Object>();
            result.put("success", false);
            result.put("error", "INVALID_EMOTION");
            return result;
        }

        EmotionRecord record = new EmotionRecord();
        record.setPairId(pairId);
        record.setUserId(userId);
        record.setEmotion(emotion);
        record.setNote(note);
        emotionRepository.save(record);

        String updatedAt = record.getCreatedAt().format(FORMATTER);

        // 写入 Redis
        try {
            Map<String, Object> redisValue = new LinkedHashMap<String, Object>();
            redisValue.put("emotion", emotion);
            redisValue.put("note", note);
            redisValue.put("updatedAt", updatedAt);
            String json = objectMapper.writeValueAsString(redisValue);
            String key = REDIS_KEY_PREFIX + pairId + ":" + userId;
            redisTemplate.opsForValue().set(key, json, TTL_HOURS, TimeUnit.HOURS);
        } catch (Exception ignored) {
        }

        // WebSocket 推送给对方
        String partnerUserId = wsHandler.resolvePartner(pairId, userId);
        if (partnerUserId != null) {
            wsHandler.push(partnerUserId, wsHandler.buildJson("EMOTION_UPDATE", emotion, note));
        }

        Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("success", true);
        return result;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getLatest(String pairId, String userId) {
        Optional<Pair> pairOpt = pairRepository.findById(pairId);
        if (!pairOpt.isPresent()) {
            return nullEmotionResponse();
        }

        Pair pair = pairOpt.get();
        String partnerUserId = userId.equals(pair.getUserAId()) ? pair.getUserBId() : pair.getUserAId();

        if (partnerUserId == null) {
            return nullEmotionResponse();
        }

        // 先查 Redis
        String key = REDIS_KEY_PREFIX + pairId + ":" + partnerUserId;
        try {
            String json = redisTemplate.opsForValue().get(key);
            if (json != null) {
                return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
            }
        } catch (Exception ignored) {
        }

        // 兜底查 MySQL
        Optional<EmotionRecord> recordOpt =
                emotionRepository.findTopByPairIdAndUserIdOrderByCreatedAtDesc(pairId, partnerUserId);
        if (!recordOpt.isPresent()) {
            return nullEmotionResponse();
        }

        EmotionRecord record = recordOpt.get();
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("emotion", record.getEmotion());
        result.put("note", record.getNote());
        result.put("updatedAt", record.getCreatedAt().format(FORMATTER));
        return result;
    }

    private Map<String, Object> nullEmotionResponse() {
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("emotion", null);
        return result;
    }
}
