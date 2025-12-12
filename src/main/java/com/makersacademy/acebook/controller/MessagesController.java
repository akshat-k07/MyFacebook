package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.service.AuthService;
import com.makersacademy.acebook.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Controller
public class MessagesController {

    @Autowired
    private AuthService authService;
    @Autowired
    private MessageService messageService;

    private User getCurrentUser() {
        return authService.getCurrentUser()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "User not authenticated or found in the system."
                ));
    }

    @GetMapping("/messages")
    public String inbox(Model model) {
        User current = getCurrentUser();
        model.addAttribute("currentUserId", current.getId());
        model.addAttribute("currentUser", current);
        model.addAttribute("activePage", "messages");
        model.addAttribute("conversations",
                messageService.getInboxConversations(current.getId()));

        return "messages/index";
    }

    @GetMapping("/messages/{userId}")
    public String conversation(@PathVariable Long userId, Model model) {
        User current = getCurrentUser();
        var convo = messageService.getConversation(current.getId(), userId);
        model.addAttribute("otherUser", convo.otherUser());
        model.addAttribute("messages", convo.messages());
        model.addAttribute("currentUserId", current.getId());
        model.addAttribute("currentUser", current);
        model.addAttribute("activePage", "messages");
        return "messages/conversation";
    }

    @PostMapping("/messages/send")
    public String send(@RequestParam("recipientId") Long recipientId,
                       @RequestParam("message") String message) {
        User sender = getCurrentUser();
        messageService.sendMessage(sender.getId(), recipientId, message);
        return "redirect:/messages/" + recipientId;
    }
}
