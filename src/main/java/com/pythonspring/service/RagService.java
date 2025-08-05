package com.pythonspring.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.config.RequestConfig;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;

import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.TimeUnit;

@Service
public class RagService {
    
    private final RestTemplate restTemplate;
    
    @Value("${rag.service.url}")
    private String ragBaseUrl;
    
    @Value("${rag.service.timeout}")
    private int timeout;
    
    @Value("${http.client.connection.timeout}")
    private int connectionTimeout;
    
    @Value("${http.client.read.timeout}")
    private int readTimeout;
    
    public RagService() {
        this.restTemplate = createRestTemplate();
    }
    
    private RestTemplate createRestTemplate() {
        RequestConfig config = RequestConfig.custom()
            .setConnectionRequestTimeout(5000, TimeUnit.MILLISECONDS)
            .setResponseTimeout(60000, TimeUnit.MILLISECONDS)
            .build();
            
        CloseableHttpClient httpClient = HttpClients.custom()
            .setDefaultRequestConfig(config)
            .build();
            
        HttpComponentsClientHttpRequestFactory factory = 
            new HttpComponentsClientHttpRequestFactory(httpClient);
            
        return new RestTemplate(factory);
    }
    
    public String chat(String message) {
        return chat("rag_session", "사용자", message);
    }
    
    public String chat(String sessionId, String userName, String message) {
        String url = ragBaseUrl + "/chat";
        
        Map<String, String> request = new HashMap<>();
        request.put("session_id", sessionId);
        request.put("user_name", userName);
        request.put("message", message);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        HttpEntity<Map<String, String>> entity = new HttpEntity<>(request, headers);
        
        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
            
            Map<String, Object> responseBody = response.getBody();
            if (responseBody != null && responseBody.containsKey("response")) {
                return (String) responseBody.get("response");
            }
            return "응답을 받지 못했습니다.";
            
        } catch (Exception e) {
            return "AI 서비스에 연결할 수 없습니다: " + e.getMessage();
        }
    }
    
    public boolean isHealthy() {
        try {
            String url = ragBaseUrl + "/health";
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            return false;
        }
    }
    
    public String rescanDocuments() {
        try {
            String url = ragBaseUrl + "/rescan";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<String> entity = new HttpEntity<>(headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
            Map<String, Object> responseBody = response.getBody();
            
            if (responseBody != null && responseBody.containsKey("message")) {
                return (String) responseBody.get("message");
            }
            return "문서 재스캔이 완료되었습니다.";
            
        } catch (Exception e) {
            return "문서 재스캔 실패: " + e.getMessage();
        }
    }
}