package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Relationship;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.RelationshipRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.service.RelationshipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;
import com.makersacademy.acebook.service.AuthService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
public class RelationshipsController {

    @Autowired
    AuthService authService;    // Contains getCurrentUser method

    @Autowired
    RelationshipService relationshipService;    // Contains getFriendsData and acceptRelationship methods

    private User getCurrentUser() {
        return authService.getCurrentUser()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "User not authenticated or found in the system."
                ));
    }

    @GetMapping("/friends")
    public String getFriendsPage(Model model) {
        User currentUser = getCurrentUser();
        // Get FriendsData object for current user and assign to data variable
        RelationshipService.FriendsData data = relationshipService.getFriendsData(currentUser);

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("friends", data.friends());
        model.addAttribute("pendingFriends", data.pending());
        model.addAttribute("incomingRequests", data.requests());
        model.addAttribute("activePage", "friends");
        return "relationships/friends";
    }

    @PostMapping("/friends/{id}/accept")
    public String acceptFriendRequest(@PathVariable("id") Long friendUserId) {
        User currentUser = getCurrentUser();
        relationshipService.acceptRelationship(currentUser.getId(), friendUserId); // update status to 'ACCEPTED'
        return "redirect:/friends";
    }

    @PostMapping("/friends/{id}/deny")
    public String declineFriendRequest(@PathVariable("id") Long friendUserId) {
        User currentUser = getCurrentUser();
        relationshipService.cancelFriendRequest(friendUserId, currentUser.getId());
        return "redirect:/friends";
    }

    @PostMapping("/friends/{id}/request")
    public String addFriend(@PathVariable("id") Long friendUserId) {
        User currentUser = getCurrentUser();
        relationshipService.requestRelationship(currentUser, friendUserId);
        return "redirect:/users/" + friendUserId;
    }

    // Keeps the current user available throughout the application, allowing profile images to be clicked and open the correct user profile.
    @ModelAttribute("currentUser")
    public User populateCurrentUser() {
        return authService.getCurrentUser().orElse(null);
    }
    @PostMapping("/users/{id}/block")
    public String blockFriend(@PathVariable("id") Long friendUserId) {
        User currentUser = getCurrentUser();
        relationshipService.blockRelationship(currentUser, friendUserId);
        return "redirect:/users/blocked";
    }

    @PostMapping("/users/{id}/unblock")
    public String unblockRelationship(@PathVariable("id") Long friendUserId) {
        User currentUser = getCurrentUser();
        relationshipService.unblockRelationship(currentUser, friendUserId);
        return "redirect:/users";
    }

    @GetMapping("/users/blocked")
    public String blocked_users(Model model){
        User currentUser = getCurrentUser();
        RelationshipService.FriendsData data = relationshipService.getFriendsData(currentUser);
        model.addAttribute("blockedUsers", data.blocked());
        return "users/blocked";
    }

    @PostMapping("/friends/remove")
    public String removeCurrentFriend(@RequestParam("userId") Long friendId) {
        User currentUser = getCurrentUser();
        relationshipService.removeFriend(currentUser.getId(), friendId);
        return "redirect:/users/" + friendId;
    }
    @PostMapping("/friends/cancel")
    public String cancelFriendRequest(@RequestParam("userId") Long receiverId) {
        User currentUser = getCurrentUser();
        relationshipService.cancelFriendRequest(currentUser.getId(), receiverId);
        return "redirect:/users/" + receiverId;
    }

}