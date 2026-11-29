package com.hoainhi.staywise.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AIConfig {

    @Bean
    public ChatClient chatClient(OpenAiChatModel chatModel) {
        return ChatClient.builder(chatModel)
                .defaultSystem("Bạn là trợ lý ảo của hệ thống StayeiseAI, trả lời ngắn gọn, chính xác bằng tiếng Việt.")
                .build();
    }
}
