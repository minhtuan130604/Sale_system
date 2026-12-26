package com.example.Sale_system.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CustomerDashboardController {
    @GetMapping({"/dashboard", "/customer-dashboard"})
    String dashboard() {
        return "redirect:/dashboard/products";
    }
}
