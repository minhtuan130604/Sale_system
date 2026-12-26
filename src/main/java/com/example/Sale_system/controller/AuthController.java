package com.example.Sale_system.controller;

import com.example.Sale_system.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class AuthController {
    private final UserService users;
    private final Environment environment;

    @GetMapping({"/auth/login", "/auth/login-page"})
    String login(Model model, @RequestParam(defaultValue = "") String next) {
        model.addAttribute("next", next);
        model.addAttribute("demo", environment.matchesProfiles("demo"));
        return "login";
    }

    @GetMapping("/auth/register")
    String registration() {
        return "register";
    }

    @PostMapping("/auth/register")
    String register(@RequestParam String username, @RequestParam String password, @RequestParam String name,
                    @RequestParam String email, @RequestParam String phone, Model model) {
        try {
            users.register(username.strip(), password, name.strip(), email.strip(), phone.strip());
            return "redirect:/auth/login?registered";
        } catch (IllegalArgumentException | DataIntegrityViolationException ex) {
            model.addAttribute("errorMessage", "Проверьте поля. Возможно, логин или почта уже заняты.");
            return "register";
        }
    }
}
