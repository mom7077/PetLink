package com.petlink.controller;

import com.petlink.service.EmotionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/emotion")
@RequiredArgsConstructor
public class EmotionController {

    private final EmotionService emotionService;

    @PostMapping
    public Map<String, Object> post(@RequestBody Map<String, String> body) {
        return emotionService.post(
                body.get("userId"),
                body.get("pairId"),
                body.get("emotion"),
                body.get("note")
        );
    }

    @GetMapping("/latest/{pairId}")
    public Map<String, Object> getLatest(
            @PathVariable String pairId,
            @RequestParam String userId) {
        return emotionService.getLatest(pairId, userId);
    }
}
