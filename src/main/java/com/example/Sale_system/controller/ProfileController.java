package com.example.Sale_system.controller;

import com.example.Sale_system.model.User;
import com.example.Sale_system.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/dashboard/profile")
public class ProfileController {
    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String showProfile(Model model) {
        try {
            User user = userService.getCurrentUser();
            if (user == null) {
                model.addAttribute("errorMessage", "Không tìm thấy thông tin người dùng.");
                return "dashboard/profile";
            }
            model.addAttribute("user", user);
            return "dashboard/profile";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Lỗi khi lấy thông tin người dùng: " + e.getMessage());
            return "dashboard/profile";
        }
    }





    @PostMapping("/update")
    @ResponseBody
    public String updateProfile(@RequestBody User updatedUser) {
        if (updatedUser.getEmail() == null || updatedUser.getPhone() == null || updatedUser.getName() == null) {
            return "Thông tin cập nhật không hợp lệ!";
        }
        userService.updateUserProfile(updatedUser);
        return "Thông tin cá nhân đã được cập nhật!";
    }
}
