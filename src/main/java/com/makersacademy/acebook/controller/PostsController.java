package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Comment;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.CommentRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.service.AuthService;
import com.makersacademy.acebook.service.RelationshipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.view.RedirectView;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Controller
public class PostsController {

    @Autowired
    PostRepository postRepository;
    @Autowired
    UserRepository userRepository;
     @Autowired
     AuthService authService;    // Contains getCurrentUser method
    @Autowired
    CommentRepository commentRepository;
    @Autowired
    AuthService authService;
    @Autowired
    RelationshipService relationshipService;

    @GetMapping("/posts/new")
    public String showNewPostForm() {
        return "content";
    }

    @PostMapping("/posts/new")
    public RedirectView handleNewPost(@RequestParam("content") String content,
                                      @RequestParam("privacy") String privacy,
                                      @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                                      @AuthenticationPrincipal OidcUser oidcUser) throws IOException {

        String email = oidcUser.getEmail();
        User user = userRepository.findUserByEmail(email)
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setEmail(email);
                    return userRepository.save(newUser);
                });
        String imagePath = null;

        if (imageFile != null && !imageFile.isEmpty()) {
            Path uploadDir = Paths.get("uploads")
                    .toAbsolutePath()
                    .normalize();
            Files.createDirectories(uploadDir);
            String originalFilename = imageFile.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String newFilename = UUID.randomUUID().toString() + extension;
            Path targetPath = uploadDir.resolve(newFilename);
            Files.copy(imageFile.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            imagePath = "/uploads/" + newFilename;
        }
        Post post = new Post(content, user);
        post.setImagePath(imagePath);
        // If form returns PRIVATE set database field to true, else set to false.
        post.setPrivate_post(Objects.equals(privacy, "PRIVATE"));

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
        return "posts/index";
    }

    @PostMapping("/posts")
    public RedirectView create(@ModelAttribute Post post) {
        DefaultOidcUser principal = (DefaultOidcUser) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
        String email = (String) principal.getAttributes().get("email");
        User user = userRepository
                .findUserByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        post.setUser(user);
        postRepository.save(post);
        return new RedirectView("/posts");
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