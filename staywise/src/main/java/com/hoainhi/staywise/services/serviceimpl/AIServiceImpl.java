package com.hoainhi.staywise.services.serviceimpl;

import com.hoainhi.staywise.dtos.YeuCauTimKiemAI;
import com.hoainhi.staywise.services.AIService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class AIServiceImpl implements AIService {
    private final ChatClient chatClient;

    public AIServiceImpl(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @Override
    public String askAi(String prompt) {
        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }



}
