package com.example.websocket_basico;


import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import com.example.websocket_basico.dto.ChatMessage;

@Controller
public class ChatController {

  @MessageMapping("/chat")
  @SendTo("/topic/public")
  public ChatMessage onMessage(ChatMessage msg) {
    return msg; // só repassa
  }
}
