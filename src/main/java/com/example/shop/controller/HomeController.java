package com.example.shop.controller;

import com.example.shop.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Page shown after a successful login. */
@Controller
public class HomeController {

    private final UserRepository userRepository;

    public HomeController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/")
    public String home(Authentication auth, Model model) {
        userRepository.findByEmailIgnoreCase(auth.getName())
                .ifPresent(u -> model.addAttribute("fullName", u.getFullName()));
        return "home";
    }
}
