package com.makersacademy.acebook.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
public class ErrorController {

    @GetMapping("/error/404")
    public String error404(Model model) {
        model.addAttribute("errorMessage", "404 error. Unable to find resource");
        return "error/404";
    }
}