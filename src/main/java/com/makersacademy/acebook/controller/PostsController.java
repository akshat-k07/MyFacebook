package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Comment;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.CommentRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.ReactionRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.service.AuthService;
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
import java.util.List;
import java.util.Map;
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
    CommentRepository commentRepository;
    @Autowired
    AuthService authService;

    private User getCurrentUser() {
        return authService.getCurrentUser()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "User not authenticated or found in the system."
                ));
    }

    @GetMapping("/posts/new")
    public String showNewPostForm() {
        return "content";
    }

    @PostMapping("/posts/new")
    public RedirectView handleNewPost(@RequestParam("content") String content,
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

        postRepository.save(post);
        return new RedirectView("/posts", true);
    }

    @GetMapping("/posts")
    public String index(Model model) {
//        Iterable<Post> posts = postRepository.findAll();
        List<Post> posts = postRepository.findAllByOrderByIdDesc(); // order by id DESC
        model.addAttribute("posts", posts);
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
}