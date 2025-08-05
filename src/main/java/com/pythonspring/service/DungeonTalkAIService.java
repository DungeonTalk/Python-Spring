package com.pythonspring.service;

import com.pythonspring.dto.ChatRequest;
import com.pythonspring.dto.ChatResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;

@Service
public class DungeonTalkAIService {
    
    private final WebClient webClient;
    
    @Value("${dungeontalk.ai.base-url}")
    private String aiBaseUrl;
    
    public DungeonTalkAIService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(1024 * 1024))
                .build();
    }
    
    public Mono<ChatResponse> chat(String sessionId, String userName, String message) {
        ChatRequest request = new ChatRequest(sessionId, userName, message);
        
        return webClient.post()
                .uri(aiBaseUrl + "/chat")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(ChatResponse.class)
                .timeout(Duration.ofSeconds(30))
                .onErrorReturn(new ChatResponse("죄송합니다. AI 서비스에 일시적인 문제가 발생했습니다.", null, sessionId));
    }
    
    public Mono<Boolean> checkHealth() {
        return webClient.get()
                .uri(aiBaseUrl + "/health")
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> "healthy".equals(response.get("status")))
                .timeout(Duration.ofSeconds(5))
                .onErrorReturn(false);
    }
    
    @SuppressWarnings("unchecked")
    public Mono<Map<String, Object>> getSessionHistory(String sessionId) {
        return webClient.get()
                .uri(aiBaseUrl + "/sessions/" + sessionId + "/history")
                .retrieve()
                .bodyToMono(Map.class)
                .timeout(Duration.ofSeconds(10))
                .map(map -> (Map<String, Object>) map);
    }
}