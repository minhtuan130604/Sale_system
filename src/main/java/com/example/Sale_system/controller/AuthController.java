package com.example.Sale_system.controller;

import com.example.Sale_system.model.ActiveSession;
import com.example.Sale_system.model.Customer;
import com.example.Sale_system.model.User;
import com.example.Sale_system.repository.ActiveSessionRepository;
import com.example.Sale_system.repository.CustomerRepository;
import com.example.Sale_system.repository.UserRepository;
import com.example.Sale_system.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import java.util.Map;
import java.util.Optional;


@Controller
@RequestMapping("/auth")
public class AuthController {
    private final UserService userService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ActiveSessionRepository activeSessionRepository;
    @Autowired
    private CustomerRepository customerRepository;



    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // Đăng ký người dùng
    @PostMapping("/register")
    public String registerUser(@ModelAttribute User user, Model model) {
        try {
            userService.registerUser(user);  // gọi service để đăng ký người dùng
            return "redirect:/auth/login";   // chuyển đến trang đăng nhập sau khi đăng ký thành công
        } catch (RuntimeException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "register";  // trả về lại trang đăng ký nếu có lỗi
        }
    }

    // Lấy thông tin người dùng theo tên đăng nhập
    @GetMapping("/user/{username}")
    public User getUserByUsername(@PathVariable String username) {
        return userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User không tồn tại"));
    }

    // Kiểm tra trạng thái đăng nhập của người dùng
    @GetMapping("/auth/status")
    public ResponseEntity<?> checkLoginStatus(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            return ResponseEntity.ok("User is authenticated as: " + authentication.getName());
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authenticated.");
    }

    // Hiển thị trang đăng nhập và xử lý lỗi từ session nếu có
    @GetMapping("/login")
    public String showLoginPage(HttpServletRequest request, Model model) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object errorMessage = session.getAttribute("errorMessage");
            if (errorMessage != null) {
                model.addAttribute("errorMessage", errorMessage.toString());
                session.removeAttribute("errorMessage"); // clear lỗi sau khi load
            }
        }
        return "login";  // Trả về trang đăng nhập
    }

    // Xử lý đăng nhập và lưu userId vào session
   /* @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password, HttpSession session, Model model) {
        try {
            User user = userService.authenticateUser(username, password);
            Optional<Customer> customerOpt = customerRepository.findByEmail(user.getEmail());

            if (!customerOpt.isPresent()) {
                throw new RuntimeException("Không tìm thấy thông tin khách hàng!");
            }

            String sessionId = session.getId();
            Long userId = customerOpt.get().getId();

            // ✅ Lưu `user_id` vào bảng `active_sessions`
            activeSessionRepository.save(new ActiveSession(sessionId, userId));

            System.out.println("🔑 Đã lưu user ID vào database: " + userId + " với sessionId: " + sessionId);

            return "redirect:/dashboard";
        } catch (RuntimeException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "login";
        }
    }*/

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password, HttpSession session, Model model) {
        try {
            User user = userService.authenticateUser(username, password);
            Optional<Customer> customerOpt = customerRepository.findByEmail(user.getEmail());

            if (!customerOpt.isPresent()) {
                throw new RuntimeException("Không tìm thấy thông tin khách hàng!");
            }

            String sessionId = session.getId();
            Long userId = user.getId();

            // ✅ Lưu `userId` vào session
            session.setAttribute("userId", userId);

            // ✅ Lưu `user_id` vào bảng `active_sessions`
            activeSessionRepository.save(new ActiveSession(sessionId, userId));

            System.out.println("🔑 Đã lưu user ID vào session & database: " + userId);

            return "redirect:/dashboard";
        } catch (RuntimeException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "login";
        }
    }



    // Hiển thị trang đăng ký
    @GetMapping("/register")
    public String showRegisterPage() {
        return "register";  // Trả về trang đăng ký
    }
}

