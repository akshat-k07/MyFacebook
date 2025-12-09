package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.Reaction;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.ReactionRepository;
import com.makersacademy.acebook.service.AuthService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ReactionsController {
    @Autowired
    AuthService authService;    // Contains getCurrentUser method

    private User getCurrentUser() {
        return authService.getCurrentUser()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "User not authenticated or found in the system."
                ));
    }

    @Autowired
    ReactionRepository reactionRepository;

    @Autowired
    PostRepository postRepository;

    @Data
    public static class ReactionRequest {
        private Long postId;
        private Reaction.ReactionType reactionType;
    }

    @PostMapping("/reactions")
    public ResponseEntity<?> postReaction(@RequestBody ReactionRequest request) {
        Post post = postRepository.findById(request.getPostId())
                .orElseThrow(() -> new RuntimeException("Post not found"));
        Reaction reaction = new Reaction(post, getCurrentUser(), request.getReactionType());
        reactionRepository.save(reaction);
        return ResponseEntity.noContent().build();
    }
}