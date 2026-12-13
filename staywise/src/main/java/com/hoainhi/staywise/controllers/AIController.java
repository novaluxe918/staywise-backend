package com.hoainhi.staywise.controllers;

import com.hoainhi.staywise.dtos.HomeStayDeXuatAI;
import com.hoainhi.staywise.dtos.YeuCauTimKiemAI;
import com.hoainhi.staywise.services.AIService;
import com.hoainhi.staywise.services.AITimKiemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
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

    @PostMapping("/chat")
    public ResponseEntity<Map<String, String>> chat(@RequestBody Map<String, String> request) {
        String prompt = request.get("prompt");
        String reply = aiService.askAi(prompt);
        return ResponseEntity.ok(Map.of("response", reply));
    }

    @PostMapping("/phan-tich")
    public YeuCauTimKiemAI phanTich(@RequestBody String prompt){
        return aiService.phanTichYeuCauTimKiem(prompt);
    }

    @PostMapping("/tim-kiem")
    public ResponseEntity<List<HomeStayDeXuatAI>> timKiemHomeStay(
            @RequestBody Map<String, String> request
    ) {
        String prompt = request.get("prompt");

        List<HomeStayDeXuatAI> ketQua =
                aiTimKiemService.timKiemHomeStay(prompt);

        return ResponseEntity.ok(ketQua);
    }

}
