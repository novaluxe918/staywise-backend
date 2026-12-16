package com.hoainhi.staywise.controllers;
import com.hoainhi.staywise.services.AIService;
import com.hoainhi.staywise.services.AITimKiemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AIController {
    private final AIService aiService;
    private final AITimKiemService aiTimKiemService;

    @PostMapping("/tu-van")
    public ResponseEntity chatAi(@RequestBody Map<String, String> request) {
        String message = request.get("message");

        if (message == null || message.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("reply", "Vui lòng nhập nội dung tin nhắn."));
        }

        String reply = aiTimKiemService.chatWithCustomer(message);
        return ResponseEntity.ok(Map.of("reply", reply));
    }


}
