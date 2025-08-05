package com.pythonspring.controller;

import com.pythonspring.service.RagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.HashMap;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ChatController {
    
    @Autowired
    private RagService ragService;
    
    @PostMapping("/chat")
    public ResponseEntity<Map<String, Object>> chat(@RequestBody Map<String, String> request, HttpSession httpSession) {
        String userMessage = request.get("message");
        
        if (userMessage == null || userMessage.trim().isEmpty()) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "메시지가 비어있습니다.");
            errorResponse.put("timestamp", System.currentTimeMillis());
            return ResponseEntity.badRequest().body(errorResponse);
        }
        
        // RAG 전용 세션 ID 생성
        String sessionId = "rag_" + httpSession.getId();
        String userName = "사용자";
        
        String aiResponse = ragService.chat(sessionId, userName, userMessage);
        
        Map<String, Object> response = new HashMap<>();
        response.put("response", aiResponse);
        response.put("timestamp", System.currentTimeMillis());
        response.put("sessionId", sessionId);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> status = new HashMap<>();
        status.put("spring", "healthy");
        status.put("rag_service", ragService.isHealthy());
        status.put("timestamp", System.currentTimeMillis());
        
        return ResponseEntity.ok(status);
    }
    
    @PostMapping("/rescan")
    public ResponseEntity<Map<String, Object>> rescanDocuments() {
        String result = ragService.rescanDocuments();
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", result);
        response.put("timestamp", System.currentTimeMillis());
        
        return ResponseEntity.ok(response);
    }
}