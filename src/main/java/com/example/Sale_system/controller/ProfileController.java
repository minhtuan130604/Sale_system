package com.example.Sale_system.controller;

import com.example.Sale_system.model.User;
import com.example.Sale_system.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/dashboard/profile")
public class ProfileController {
    private final UserService users;

    @GetMapping
    String show(Model model) {
        model.addAttribute("user", users.getCurrentUser());
        return "dashboard/profile";
    }

    @PostMapping("/update")
    String save(@ModelAttribute User user) {
        try {
            users.updateUserProfile(user);
            return "redirect:/dashboard/profile?saved";
        } catch (IllegalArgumentException | DataIntegrityViolationException e) {
            return "redirect:/dashboard/profile?error";
        }
    }
}
