package com.makersacademy.acebook.service;

import com.makersacademy.acebook.model.Message;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.MessageRepository;
import com.makersacademy.acebook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MessageService {

    public record InboxItem(User counterpart, Message lastMessage) {}
    public record ConversationData(User otherUser, List<Message> messages) {}

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserRepository userRepository;

    public List<InboxItem> getInboxConversations(Long currentUserId) {
        List<Message> all = messageRepository.findAllInvolving(currentUserId);

        // don't even ask me how this works tbh
        Map<Long, InboxItem> latestPerCounterpart = new LinkedHashMap<>();
        for (Message m : all) {
            User counterpart = m.getSender().getId().equals(currentUserId)
                    ? m.getRecipient()
                    : m.getSender();
            latestPerCounterpart.putIfAbsent(counterpart.getId(), new InboxItem(counterpart, m));
        }

        return new ArrayList<>(latestPerCounterpart.values());
    }

    public ConversationData getConversation(Long currentUserId, Long otherUserId) {
        User other = userRepository.findById(otherUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        List<Message> conversation = messageRepository.findConversation(currentUserId, otherUserId);

        return new ConversationData(other, conversation);
    }

    public void sendMessage(Long senderId, Long recipientId, String message) {
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sender not found"));
        User recipient = userRepository.findById(recipientId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipient not found"));

        Message msg = new Message(sender, recipient, message);
        messageRepository.save(msg);
    }
}
