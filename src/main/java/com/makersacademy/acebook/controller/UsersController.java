package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.service.AuthService;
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
        User profileUser = userRepository.findById(id).orElse(null);
        User currentUser = authService.getCurrentUser()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "User not authenticated or found in the system."
                ));
        if (profileUser != null) {

            boolean userViewingOwnProfile = Objects.equals(currentUser.getId(), profileUser.getId());

            model.addAttribute( "profileUser", profileUser);
            model.addAttribute( "userViewingOwnProfile", userViewingOwnProfile);
            return "users/UserPage";
        } else {
            model.addAttribute("errorMessage", "User profile not found.");
            return "/error/404";
        }
    }
}