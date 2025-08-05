package com.pythonspring.dto;

import java.util.List;

public class ChatResponse {
    private String response;
    private List<String> sources;
    private String sessionId;
    
    public ChatResponse() {}
    
    public ChatResponse(String response, List<String> sources, String sessionId) {
        this.response = response;
        this.sources = sources;
        this.sessionId = sessionId;
    }
    
    public String getResponse() {
        return response;
    }
    
    public void setResponse(String response) {
        this.response = response;
    }
    
    public List<String> getSources() {
        return sources;
    }
    
    public void setSources(List<String> sources) {
        this.sources = sources;
    }
    
    public String getSessionId() {
        return sessionId;
    }
    
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
}