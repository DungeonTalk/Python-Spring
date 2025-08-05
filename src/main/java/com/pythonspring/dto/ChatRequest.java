package com.pythonspring.dto;

public class ChatRequest {
    private String sessionId;
    private String userName;
    private String message;
    
    public ChatRequest() {}
    
    public ChatRequest(String sessionId, String userName, String message) {
        this.sessionId = sessionId;
        this.userName = userName;
        this.message = message;
    }
    
    public String getSessionId() {
        return sessionId;
    }
    
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
    
    public String getUserName() {
        return userName;
    }
    
    public void setUserName(String userName) {
        this.userName = userName;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
}