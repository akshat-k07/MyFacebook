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

import java.util.Optional;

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

    @Data
    public class ReactionResponseData {
        private Long postId;
        private Long likeCount;
        private boolean userHasReacted;
        private String userReactionName;
        private Long currentUserId;
    }

    @PostMapping("/reactions")
    public ResponseEntity<ReactionResponseData> postReaction(@RequestBody ReactionRequest request) {
        Post post = postRepository.findById(request.getPostId())
                .orElseThrow(() -> new RuntimeException("Post not found"));
        Long likeCount;
        boolean userHasReacted;
        User currentUser = getCurrentUser();

        Optional<Reaction> currentUserReaction = reactionRepository.findByPostAndUser(post, getCurrentUser());

        if (currentUserReaction.isPresent()) {
            // DELETE (UNLIKE)
            reactionRepository.delete(currentUserReaction.get());
            userHasReacted = false;
            likeCount = reactionRepository.countByPostAndReactionType(post, Reaction.ReactionType.LIKE); // Counts only likes
        } else {
            // CREATE (LIKE)
            Reaction reaction = new Reaction(post, getCurrentUser(), request.getReactionType());
            reactionRepository.save(reaction);
            userHasReacted = true;
            likeCount = reactionRepository.countByPostAndReactionType(post, Reaction.ReactionType.LIKE); // Counts only likes
        }

        ReactionResponseData responseData = new ReactionResponseData();
        responseData.setPostId(post.getId());
        responseData.setLikeCount(likeCount);
        responseData.setUserHasReacted(userHasReacted);
        responseData.setUserReactionName(currentUser.getFull_name());
        responseData.setCurrentUserId(currentUser.getId());
        return ResponseEntity.ok(responseData);
    }
}