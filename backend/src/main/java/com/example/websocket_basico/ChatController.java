package com.example.websocket_basico;

import java.security.Principal;

import com.example.websocket_basico.dto.ChatMessage;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
public class ChatController {

    @MessageMapping("/room/{roomId}/chat")
    @SendTo("/topic/room/{roomId}")
    public ChatMessage onRoomMessage(@DestinationVariable String roomId, ChatMessage msg,
            Principal principal) {
        return new ChatMessage(principal.getName(), msg.text());
  }
}
