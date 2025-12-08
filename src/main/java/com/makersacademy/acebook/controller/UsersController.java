package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.PostRepository;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.view.RedirectView;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

@Controller
public class UsersController {
    @Autowired
    UserRepository userRepository;
    @Autowired
    AuthService authService;    // Contains getCurrentUser method

    @Autowired
    RelationshipService relationshipService;    // Contains getFriendsData and acceptRelationship methods
    @Autowired
    private PostRepository postRepository;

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
    public String profile(@PathVariable("id") Long profileUserId, Model model) {
        try{
            User profileUser = userRepository.findById(profileUserId).orElseThrow(
                    () -> new RuntimeException("User profile not found")
            );
            User currentUser = authService.getCurrentUser().orElseThrow(
                    () -> new RuntimeException("Current user not found")
            );
            String relationshipStatus = relationshipService.getRelationshipToCurrentUser(currentUser.getId(), profileUserId);
            model.addAttribute("relationshipStatus", relationshipStatus);
            List<Post> userPosts = postRepository.findByUserIdOrderByTimestampDesc(profileUserId);
            model.addAttribute("posts", userPosts);
            model.addAttribute( "profileUser", profileUser);
            return "users/UserPage";
        }
        catch (Exception error) {
            model.addAttribute("errorMessage", error.getMessage());
            return "/error/404";
        }
    }
    @Autowired
    private FileUploadService fileUploadService; // Inject your service

    @PostMapping("/users/new")
    public RedirectView updateUser(@ModelAttribute User updatedUser,
                                   @RequestParam("image") MultipartFile imageFile) {

        User user = userRepository.findById(updatedUser.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setFull_name(updatedUser.getFull_name());
        user.setEmail(updatedUser.getEmail());
        user.setBio(updatedUser.getBio());

        if (!imageFile.isEmpty()) {
            if (imageFile.getSize() > (8 * 1024 * 1024)) {
                throw new RuntimeException("File too large — maximum allowed size is 8MB.");
            }

            try {
                String imageUrl = fileUploadService.uploadFile(imageFile);
                user.setAvatar(imageUrl);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }


        userRepository.save(user);
        return new RedirectView("/users/" + user.getId());
    }
}