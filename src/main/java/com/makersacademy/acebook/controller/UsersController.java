package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

@RestController
public class UsersController {
    @Autowired
    UserRepository userRepository;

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
    @GetMapping("/users/{id}")
    public ModelAndView profile(@PathVariable Long id) {
        User profileUser = userRepository.findById(id).orElse(null);
        System.out.println(profileUser);
        ModelAndView modelAndView = new ModelAndView("users/ProfilePage");
        if (profileUser != null) {
            modelAndView.addObject("profileUser", profileUser);
        }
        else {
            modelAndView.setViewName("users/error/404");
            modelAndView.addObject("errorMessage", "User profile not found.");
        }
        return modelAndView;
    }
}
