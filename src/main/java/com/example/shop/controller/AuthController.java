package com.example.shop.controller;

import com.example.shop.dto.RegistrationForm;
import com.example.shop.service.EmailAlreadyUsedException;
import com.example.shop.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login(Authentication auth) {
        if (isLoggedIn(auth)) return "redirect:/";
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model, Authentication auth) {
        if (isLoggedIn(auth)) return "redirect:/";
        model.addAttribute("form", new RegistrationForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegistrationForm form,
                           BindingResult result,
                           RedirectAttributes redirect) {
        if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Passwords do not match");
        }
        if (result.hasErrors()) {
            return "register";
        }
        try {
            userService.register(form);
        } catch (EmailAlreadyUsedException e) {
            result.rejectValue("email", "duplicate", "An account with this email already exists");
            return "register";
        }
        redirect.addFlashAttribute("success", "Registration successful! Please log in.");
        return "redirect:/login";
    }

    private boolean isLoggedIn(Authentication auth) {
        return auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);
    }
}
