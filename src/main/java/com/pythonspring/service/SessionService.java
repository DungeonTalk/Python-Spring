package com.pythonspring.service;

import org.springframework.stereotype.Service;
import jakarta.servlet.http.HttpSession;

import java.util.UUID;

@Service
public class SessionService {
    
    public String getOrCreateSessionId(HttpSession httpSession) {
        String sessionId = (String) httpSession.getAttribute("game_session_id");
        if (sessionId == null) {
            sessionId = createNewGameSession();
            httpSession.setAttribute("game_session_id", sessionId);
        }
        return sessionId;
    }
    
    public String createNewGameSession() {
        return "room_" + UUID.randomUUID().toString().substring(0, 8);
    }
    
    public String getUserName(HttpSession httpSession) {
        String userName = (String) httpSession.getAttribute("user_name");
        if (userName == null) {
            userName = "플레이어" + UUID.randomUUID().toString().substring(0, 4);
            httpSession.setAttribute("user_name", userName);
        }
        return userName;
    }
    
    public void setUserName(HttpSession httpSession, String userName) {
        httpSession.setAttribute("user_name", userName);
    }
    
    public void setGameSessionId(HttpSession httpSession, String sessionId) {
        httpSession.setAttribute("game_session_id", sessionId);
    }
    
    public boolean isValidSessionId(String sessionId) {
        return sessionId != null && sessionId.startsWith("room_") && sessionId.length() == 13;
    }
}