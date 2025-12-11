package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Comment;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.CommentRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.ReactionRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.service.MediaService;
import com.makersacademy.acebook.service.AuthService;
import com.makersacademy.acebook.service.RelationshipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.view.RedirectView;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Controller
public class PostsController {

    @Autowired
    PostRepository postRepository;
    @Autowired
    UserRepository userRepository;
    @Autowired
    ReactionRepository reactionRepository;
    @Autowired
    AuthService authService;    // Contains getCurrentUser method
    @Autowired
    CommentRepository commentRepository;

    private User getCurrentUser() {
        return authService.getCurrentUser()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "User not authenticated or found in the system."
                ));
    }
    @Autowired
    RelationshipService relationshipService;
    @Autowired
    MediaService mediaService;

    @GetMapping("/posts/new")
    public String showNewPostForm() {
        return "content";
    }

    @PostMapping("/posts")
    public RedirectView handleNewPost(@RequestParam("content") String content,
                                      @RequestParam("privacy") String privacy,
                                      @RequestParam(value = "media_file", required = false) MultipartFile mediaFile,
                                      @AuthenticationPrincipal OidcUser oidcUser) throws IOException {

        String email = oidcUser.getEmail();
        User user = userRepository.findUserByEmail(email)
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setEmail(email);
                    return userRepository.save(newUser);
                });

        Post post = new Post(content, user);

        if (mediaFile != null && !mediaFile.isEmpty()) {
            String contentType = mediaFile.getContentType();
            if (contentType != null && contentType.startsWith("audio")) {
                post.setMediaType("audio");
                if (mediaFile.getSize() > (256 * 1024 * 1024)) {
                    throw new RuntimeException("File too large — maximum allowed size is 256MB.");
                }
                String mediaUrl = mediaService.uploadVideoOrAudio(mediaFile);
                post.setMediaUrl(mediaUrl);
                post.setPrivate_post(Objects.equals(privacy, "PRIVATE"));
            } else if (contentType != null && contentType.startsWith("video")) {
                post.setMediaType("video");
                if (mediaFile.getSize() > (256 * 1024 * 1024)) {
                    throw new RuntimeException("File too large — maximum allowed size is 256MB.");
                }
                String mediaUrl = mediaService.uploadVideoOrAudio(mediaFile);
                post.setMediaUrl(mediaUrl);
                post.setPrivate_post(Objects.equals(privacy, "PRIVATE"));
            } else {
                post.setMediaType("image");
                if (mediaFile.getSize() > (10 * 1024 * 1024)) {
                    throw new RuntimeException("File too large — maximum allowed size is 10MB.");
                }
                String mediaUrl = mediaService.uploadImage(mediaFile);
                post.setMediaUrl(mediaUrl);
                post.setPrivate_post(Objects.equals(privacy, "PRIVATE"));
            }
        }
        postRepository.save(post);
        return new RedirectView("/posts", true);
    }

    private List<Post> postsPrivacyFilter(List<Post> posts) {

        List<Post> filteredPosts = new ArrayList<>();
        User user = authService.getCurrentUser().orElseThrow(() -> new RuntimeException("Unable to find user"));
        for (Post post : posts) {
            if (
                    post.getPrivate_post() == false
                        || post.getUser().equals(user)
                        || relationshipService.getRelationshipToCurrentUser(post.getUser().getId(), user.getId()).equals("ACCEPTED")
            ) {
                filteredPosts.add(post);
            }
        }
        return filteredPosts;
    }

    @GetMapping("/posts")
    public String index(Model model) {
        List<Post> posts = postRepository.findAllByOrderByIdDesc(); // order by id DESC
        List<Post> filteredPosts = postsPrivacyFilter(posts);
        model.addAttribute("posts", filteredPosts);
        model.addAttribute("post", new Post());
        model.addAttribute("comment", new Comment());
        model.addAttribute("activePage", "posts");

        // HashMap to store: Post ID and true/false (Current User has liked this post)
        Map<Long, Boolean> userReactionStatus = new HashMap<>();
        for (Post post : posts) {
            // Check if the reaction repository finds a reaction by this user on this post
            boolean userReacted = reactionRepository.existsByUserAndPost(getCurrentUser(), post);
            userReactionStatus.put(post.getId(), userReacted);
        }
        model.addAttribute("userReactionStatus", userReactionStatus);

        return "posts/index";
    }

    @GetMapping("/posts/{id}")
    public String showPost(@PathVariable Long id, Model model) {
        Post post = postRepository.findById(id).orElse(null);
        if (post == null) {
            model.addAttribute("errorMessage", "Post not found: " + id);
            return "error/404";
        }
        model.addAttribute("post", post);
        model.addAttribute("comment", new Comment());
        return "posts/PostPage";
    }

// Keeps the current user available throughout the application, allowing profile images to be clicked and open the correct user profile.
    @ModelAttribute("currentUser")
    public User populateCurrentUser() {
        return authService.getCurrentUser().orElse(null);
    }

}