package com.example.Sale_system.controller;


import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/dashboard")
public class AboutController {

    @GetMapping("/about")
    public String aboutPage() {
        return "dashboard/about";  // Trỏ tới /templates/dashboard/about.html
    }
}

