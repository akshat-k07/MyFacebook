package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.service.AuthService;
import com.makersacademy.acebook.service.RelationshipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.view.RedirectView;

import java.util.Objects;

@Controller
public class UsersController {
    @Autowired
    UserRepository userRepository;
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

    @GetMapping("/users/after-login")
    public RedirectView afterLogin() {
        DefaultOidcUser principal = (DefaultOidcUser) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        String email = (String) principal.getAttributes().get("email");
        User user =  userRepository
                .findUserByEmail(email)
                .orElseGet(() -> userRepository.save(new User(email)));

        if (user.getStatus() != User.Status.BANNED) {
            user.setStatus(User.Status.ONLINE);
            userRepository.save(user);
        }
        return new RedirectView("/posts");
    }

    @GetMapping("/users/banned")
    public String bannedPage() {
        return "users/banned";
    }

    @GetMapping("/users")
    public String index(Model model) {
        Iterable<User> users = userRepository.findAll();
        model.addAttribute("users", users);
        model.addAttribute("user", new User());
        return "users/index";
    }

    @GetMapping("/users/{id}")
    public String profile(@PathVariable Long id, Model model) {
        try{
            User profileUser = userRepository.findById(id).orElseThrow(
                    () -> new RuntimeException("User profile not found")
            );
            User currentUser = authService.getCurrentUser().orElseThrow(
                    () -> new RuntimeException("Current user not found")
            );
            boolean userViewingOwnProfile = Objects.equals(currentUser, profileUser);
            model.addAttribute( "profileUser", profileUser);
            model.addAttribute( "userViewingOwnProfile", userViewingOwnProfile);
            return "users/UserPage";
        }
        catch (Exception error) {
            model.addAttribute("errorMessage", error.getMessage());
            return "/error/404";
        }
    }

    @PostMapping("/users/new")
    public RedirectView updateUser(@ModelAttribute User updatedUser) {
        User user = userRepository.findById(updatedUser.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setFull_name(updatedUser.getFull_name());
        user.setEmail(updatedUser.getEmail());
        user.setBio(updatedUser.getBio());
        user.setAvatar(updatedUser.getAvatar());
        userRepository.save(user);
        return new RedirectView("/users/"+user.getId());
    }
}