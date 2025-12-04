package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Relationship;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.RelationshipRepository;
import com.makersacademy.acebook.service.RelationshipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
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
    RelationshipService relationshipService;    // Contains getFriendsData method

    @GetMapping("/friends")
    public String getFriendsPage(Model model) {
        User currentUser = authService.getCurrentUser()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "User not authenticated or found in the system."
                ));
        // Get FriendsData object for current user and assign to data variable
        RelationshipService.FriendsData data = relationshipService.getFriendsData(currentUser);

        model.addAttribute("friends", data.friends());
        model.addAttribute("pendingFriends", data.pending());
        model.addAttribute("incomingRequests", data.requests());

        return "relationships/friends";
    }
}