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
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import java.util.Objects;
import java.util.Optional;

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
        userRepository
                .findUserByEmail(email)
                .orElseGet(() -> userRepository.save(new User(email)));

        User currentUser = getCurrentUser();
        if (currentUser.getUsername().equals("null")) {
            return new RedirectView("/details");
        }

        return new RedirectView("/posts");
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
            boolean userViewingOwnProfile = currentUser.getId().equals(profileUser.getId());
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
    public String updateUser(@ModelAttribute User updatedUser, Model model) {
        User user = getCurrentUser();
        Optional<User> existingUserWithNewUsername = userRepository.findByUsername(updatedUser.getUsername());

        if (existingUserWithNewUsername.isPresent() &&
                !existingUserWithNewUsername.get().getId().equals(user.getId())) {
            model.addAttribute("errorMessage", "Usertag '" + updatedUser.getUsername() + "' is already in use. Please go back and choose another one");
            return "error/404";
        }
        user.setFull_name(updatedUser.getFull_name());
        user.setEmail(updatedUser.getEmail());
        user.setBio(updatedUser.getBio());
        user.setAvatar(updatedUser.getAvatar());
        user.setUsername(updatedUser.getUsername());

        userRepository.save(user);
        return "redirect:/users/" + user.getId();
    }

    @GetMapping("/details")
    public String detailsPage(Model model) {
        model.addAttribute("profileUser", getCurrentUser());
        return "ProfileDetails";
    }

    @PostMapping("/details")
    public String addDetails(@ModelAttribute User newUser) {
        User user = getCurrentUser();
        Optional<User> existingUser = userRepository.findByUsername(newUser.getUsername());
        if (existingUser.isPresent() &&
                !existingUser.get().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already in use"
            );
        }
        user.setFull_name(newUser.getFull_name());
        user.setEmail(newUser.getEmail());
        user.setBio(newUser.getBio());
        user.setAvatar(newUser.getAvatar());
        user.setUsername(newUser.getUsername());

        userRepository.save(user);
        return "redirect:/users/" + user.getId();
    }
}