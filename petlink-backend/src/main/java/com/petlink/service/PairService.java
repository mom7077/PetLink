package com.petlink.service;

import com.petlink.entity.Pair;
import com.petlink.repository.PairRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PairService {

    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int ID_LENGTH = 8;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final PairRepository pairRepository;

    @Transactional
    public Map<String, String> create(String userId) {
        String pairId = generateUniquePairId();

        Pair pair = new Pair();
        pair.setId(pairId);
        pair.setUserAId(userId);
        pairRepository.save(pair);

        return mapOf("pairId", pairId, "status", "waiting");
    }

    @Transactional
    public Map<String, Object> join(String pairId, String userId) {
        return pairRepository.findById(pairId)
                .map(pair -> {
                    if (pair.getUserBId() != null) {
                        return mapOfObj("success", false, "error", "ALREADY_PAIRED");
                    }
                    pair.setUserBId(userId);
                    pair.setPairedAt(LocalDateTime.now());
                    pairRepository.save(pair);
                    return mapOfObj("success", true, "pairId", pairId);
                })
                .orElse(mapOfObj("success", false, "error", "PAIR_NOT_FOUND"));
    }

    @Transactional(readOnly = true)
    public Map<String, String> status(String pairId) {
        return pairRepository.findById(pairId)
                .map(pair -> mapOf("status", pair.getUserBId() != null ? "paired" : "waiting"))
                .orElse(mapOf("status", "not_found"));
    }

    private static Map<String, String> mapOf(String k1, String v1, String k2, String v2) {
        Map<String, String> result = new LinkedHashMap<String, String>();
        result.put(k1, v1);
        result.put(k2, v2);
        return result;
    }

    private static Map<String, String> mapOf(String k1, String v1) {
        Map<String, String> result = new LinkedHashMap<String, String>();
        result.put(k1, v1);
        return result;
    }

    private static Map<String, Object> mapOfObj(String k1, Object v1, String k2, Object v2) {
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put(k1, v1);
        result.put(k2, v2);
        return result;
    }

    private String generateUniquePairId() {
        String id;
        do {
            id = randomId();
        } while (pairRepository.existsById(id));
        return id;
    }

    private String randomId() {
        StringBuilder sb = new StringBuilder(ID_LENGTH);
        for (int i = 0; i < ID_LENGTH; i++) {
            sb.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
        }
        return sb.toString();
    }
}
