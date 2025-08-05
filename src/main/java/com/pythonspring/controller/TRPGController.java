package com.pythonspring.controller;

import com.pythonspring.dto.ChatResponse;
import com.pythonspring.service.DungeonTalkAIService;
import com.pythonspring.service.SessionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import jakarta.servlet.http.HttpSession;

import java.util.Map;
import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/api/trpg")
@CrossOrigin(origins = "*")
public class TRPGController {
    
    private static final Logger log = LoggerFactory.getLogger(TRPGController.class);
    
    private final DungeonTalkAIService aiService;
    private final SessionService sessionService;
    
    public TRPGController(DungeonTalkAIService aiService, SessionService sessionService) {
        this.aiService = aiService;
        this.sessionService = sessionService;
    }
    
    @PostMapping("/chat")
    public Mono<ResponseEntity<ChatResponse>> chat(
            @RequestBody Map<String, String> request,
            HttpSession httpSession) {
        
        String sessionId = sessionService.getOrCreateSessionId(httpSession);
        String userName = sessionService.getUserName(httpSession);
        String message = request.get("message");
        
        if (message == null || message.trim().isEmpty()) {
            return Mono.just(ResponseEntity.badRequest()
                    .body(new ChatResponse("메시지가 비어있습니다.", List.of(), sessionId)));
        }
        
        log.info("TRPG 채팅 요청 - 세션: {}, 사용자: {}", sessionId, userName);
        
        return aiService.chat(sessionId, userName, message)
                .map(ResponseEntity::ok)
                .onErrorResume(error -> {
                    log.error("AI 서비스 오류", error);
                    return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(new ChatResponse("죄송합니다. 일시적인 오류가 발생했습니다.", List.of(), sessionId)));
                });
    }
    
    @PostMapping("/sessions/new")
    public ResponseEntity<Map<String, String>> createNewSession(HttpSession httpSession) {
        String sessionId = sessionService.createNewGameSession();
        String userName = sessionService.getUserName(httpSession);
        
        sessionService.setGameSessionId(httpSession, sessionId);
        
        Map<String, String> response = new HashMap<>();
        response.put("sessionId", sessionId);
        response.put("userName", userName);
        response.put("message", "새로운 게임 세션이 생성되었습니다.");
        
        log.info("새 게임 세션 생성 - 세션: {}, 사용자: {}", sessionId, userName);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/sessions/{sessionId}/join")
    public ResponseEntity<Map<String, Object>> joinSession(
            @PathVariable String sessionId,
            @RequestParam String userName,
            HttpSession httpSession) {
        
        if (!sessionService.isValidSessionId(sessionId)) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "유효하지 않은 세션 ID입니다.");
            return ResponseEntity.badRequest().body(errorResponse);
        }
        
        sessionService.setGameSessionId(httpSession, sessionId);
        sessionService.setUserName(httpSession, userName);
        
        Map<String, Object> response = new HashMap<>();
        response.put("sessionId", sessionId);
        response.put("userName", userName);
        response.put("message", userName + "님이 게임에 참가했습니다.");
        
        log.info("게임 세션 참가 - 세션: {}, 사용자: {}", sessionId, userName);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/sessions/{sessionId}/info")
    public Mono<ResponseEntity<Map<String, Object>>> getSessionInfo(@PathVariable String sessionId) {
        
        if (!sessionService.isValidSessionId(sessionId)) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "유효하지 않은 세션 ID입니다.");
            return Mono.just(ResponseEntity.badRequest().body(errorResponse));
        }
        
        return aiService.getSessionHistory(sessionId)
                .map(history -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("sessionId", sessionId);
                    response.put("history", history);
                    return ResponseEntity.ok(response);
                })
                .onErrorReturn(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/health")
    public Mono<ResponseEntity<Map<String, Object>>> health() {
        return aiService.checkHealth()
                .map(isHealthy -> {
                    Map<String, Object> status = new HashMap<>();
                    status.put("spring", "healthy");
                    status.put("dungeontalk_ai", isHealthy ? "healthy" : "unhealthy");
                    status.put("timestamp", System.currentTimeMillis());
                    
                    return ResponseEntity.ok(status);
                });
    }
}