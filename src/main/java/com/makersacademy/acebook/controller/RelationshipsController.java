package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.Relationship;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.RelationshipRepository;
import com.makersacademy.acebook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
public class RelationshipsController {
    @Autowired
    RelationshipRepository relationshipRepository;
    @Autowired
    UserRepository userRepository;

    @GetMapping("/friends")
    public ModelAndView getFriendsPage() {
        ModelAndView modelAndView = new ModelAndView("relationships/friends");
        List<User> friends = new ArrayList<>();
        List<User> pendingFriends = new ArrayList<>();
        List<User> incomingFriendRequests = new ArrayList<>();

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof DefaultOidcUser) {

            DefaultOidcUser principal = (DefaultOidcUser) authentication.getPrincipal();
            String currentUserEmail = (String) principal.getAttributes().get("email");

            Optional<User> currentUser = userRepository.findUserByEmail(currentUserEmail);
            Long currentUserId = currentUser.get().getId();

            // Grab all relationship records for current user
            List<Relationship> currentUserRelationships = relationshipRepository.findBySenderIdOrReceiverId(currentUserId, currentUserId);

            // Loop through currentUserRelationships and add friends and pending friends to their respective lists
            for (Relationship relationship: currentUserRelationships) {
                if (relationship.getStatus() == Relationship.Status.ACCEPTED) {
                    if (relationship.getSender().getId().equals(currentUserId)) {
                        friends.add(relationship.getReceiver()); // current user is sender → take receiver
                    } else {
                        friends.add(relationship.getSender());  // current user is receiver → take sender
                    }
                } else if (relationship.getStatus() == Relationship.Status.PENDING) {
                    if (relationship.getSender().getId().equals(currentUserId)) {
                        pendingFriends.add(relationship.getReceiver()); // current user is sender → take receiver
                    } else {
                        incomingFriendRequests.add(relationship.getSender());  // current user is receiver → take sender
                    }
                }
            }
        }
        modelAndView.addObject("friends", friends);
        modelAndView.addObject("pendingFriends", pendingFriends);
        modelAndView.addObject("incomingFriendRequests", incomingFriendRequests);
        return modelAndView;
    }
}