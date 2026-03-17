package com.petlink.controller;

import com.petlink.service.PairService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/pair")
@RequiredArgsConstructor
public class PairController {

    private final PairService pairService;

    @PostMapping("/create")
    public Map<String, String> create(@RequestBody Map<String, String> body) {
        return pairService.create(body.get("userId"));
    }

    @PostMapping("/join")
    public Map<String, Object> join(@RequestBody Map<String, String> body) {
        return pairService.join(body.get("pairId"), body.get("userId"));
    }

    @GetMapping("/{pairId}/status")
    public Map<String, String> status(@PathVariable String pairId) {
        return pairService.status(pairId);
    }
}
