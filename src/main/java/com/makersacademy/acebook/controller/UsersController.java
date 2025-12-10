package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.service.AuthService;
import com.makersacademy.acebook.service.FileUploadService;
import com.makersacademy.acebook.service.RelationshipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.view.RedirectView;

import java.util.List;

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

    private User getCurrentUser() {
        return authService.getCurrentUser()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "User not authenticated or found in the system."
                ));
    }

    @GetMapping("/users/after-login")
    public String afterLogin(@AuthenticationPrincipal OAuth2User oauth2User) {
        if (oauth2User == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No authenticated user");
        }
        String email = (String) oauth2User.getAttributes().get("email");
        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No email on authenticated user");
        }
        Optional<User> optionalUser = userRepository.findUserByEmail(email);
        User user;
        if (optionalUser.isPresent()) {
            user = optionalUser.get();
        } else {
            user = new User(email);
        }
        if (user.getStatus() != User.Status.BANNED) {
            user.setStatus(User.Status.ONLINE);
            userRepository.save(user);
        }
        if (user.getUsername() == null || user.getUsername().equals("null")) {
            return "redirect:/details";
        }
        return "redirect:/posts";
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
        model.addAttribute("activePage", "users");
        return "users/index";
    }

    @GetMapping("/users/{id}")
    public String profile(@PathVariable("id") Long profileUserId, Model model) {
        try {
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
            model.addAttribute("profileUser", profileUser);
            model.addAttribute("currentUser", getCurrentUser());

            RelationshipService.FriendsData data =
                    relationshipService.getFriendsData(profileUser);

            model.addAttribute("friends", data.friends());
            model.addAttribute("pendingFriends", data.pending());
            model.addAttribute("incomingRequests", data.requests());
            return "users/UserPage";
        } catch (Exception error) {
            model.addAttribute("errorMessage", error.getMessage());
            return "/error/404";
        }
    }

    @Autowired
    private FileUploadService fileUploadService; // Inject your service

    @PostMapping("/users/new")
    public String updateUser(@ModelAttribute User updatedUser, Model model,
                             @RequestParam("image") MultipartFile imageFile) {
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
        user.setUsername(updatedUser.getUsername());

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
        return "redirect:/users/" + user.getId();
    }

    @GetMapping("/details")
    public String detailsPage(Model model) {
        model.addAttribute("profileUser", getCurrentUser());
        return "fragments/profile-details";
    }

    @PostMapping("/details")
    public String addDetails(@ModelAttribute User newUser, @RequestParam("image") MultipartFile imageFile) {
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
        user.setUsername(newUser.getUsername());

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

        if (user.getStatus() != User.Status.BANNED) {
            user.setStatus(User.Status.ONLINE);
        }
        userRepository.save(user);
        return "redirect:/users/" + user.getId();
    }

    // Keeps the current user available throughout the application, allowing profile images to be clicked and open the correct user profile.
    @ModelAttribute("currentUser")
    public User populateCurrentUser() {
        return authService.getCurrentUser().orElse(null);
    }

}