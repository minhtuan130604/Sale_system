package com.example.Sale_system.controller;

import com.example.Sale_system.model.SupportRequest;
import com.example.Sale_system.repository.SupportRequestRepository;
import com.example.Sale_system.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;

@Controller
@RequiredArgsConstructor
@RequestMapping("/dashboard/support")
public class SupportRequestController {
    private final SupportRequestRepository tickets;

    @GetMapping
    String show(@AuthenticationPrincipal CustomUserDetails user, Model model) {
        model.addAttribute("tickets", tickets.findByOwnerIdOrderByIdDesc(user.getId()));
        model.addAttribute("personal", true);
        return "dashboard/support";
    }

    @PostMapping
    String create(@RequestParam String message, @AuthenticationPrincipal CustomUserDetails user) {
        if (!message.isBlank() && message.length() <= 1000) {
            var ticket = new SupportRequest(user.getUsername(), message.strip(), "Открыто", LocalDateTime.now());
            ticket.setOwnerId(user.getId());
            tickets.save(ticket);
        }
        return "redirect:/dashboard/support";
    }
}
