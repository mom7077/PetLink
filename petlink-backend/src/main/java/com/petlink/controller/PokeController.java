package com.petlink.controller;

import com.petlink.websocket.PetLinkWebSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/poke")
@RequiredArgsConstructor
public class PokeController {

    private final PetLinkWebSocketHandler wsHandler;

    @PostMapping
    public Map<String, Object> poke(@RequestBody Map<String, String> body) {
        String userId = body.get("userId");
        String pairId = body.get("pairId");

        String partnerUserId = wsHandler.resolvePartner(pairId, userId);
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        if (partnerUserId == null) {
            result.put("success", false);
            result.put("error", "PAIR_NOT_FOUND");
            return result;
        }

        wsHandler.push(partnerUserId, wsHandler.buildJson("POKE", null, null));
        result.put("success", true);
        return result;
    }
}
