package com.example.Sale_system.service;

import com.example.Sale_system.model.User;
import com.example.Sale_system.model.Customer;
import com.example.Sale_system.repository.UserRepository;
import com.example.Sale_system.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    @Autowired
    public UserService(UserRepository userRepository,
                       CustomerRepository customerRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

    // Đăng ký người dùng mới và tự động đăng nhập
    public User registerUser(User user) {
        if (user == null || user.getUsername() == null || user.getPassword() == null ||
                user.getName() == null || user.getEmail() == null || user.getPhone() == null) {
            throw new IllegalArgumentException("Thiếu thông tin cần thiết!");
        }

        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new RuntimeException("Tài khoản đã tồn tại. Vui lòng chọn tên khác!");
        }

        String rawPassword = user.getPassword();
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole("ROLE_CUSTOMER");

        User savedUser = userRepository.save(user);
        System.out.println("✅ User đã được lưu vào database: " + savedUser.getUsername());

        Customer customer = new Customer();
        customer.setName(user.getName());
        customer.setEmail(user.getEmail());
        customer.setPhone(user.getPhone());
        if (user.getCompany() != null) {
            customer.setCompany(user.getCompany());
        }
        customer.setUser(savedUser);
        customerRepository.save(customer);
        System.out.println("✅ Customer đã được lưu vào database: " + customer.getName());

        // Tự động đăng nhập
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getUsername(), rawPassword)
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        System.out.println("✅ User đã được tự động đăng nhập: " + savedUser.getUsername());

        return savedUser;
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }



    public Optional<User> findByUsername(String username) {
        if (username == null || username.isEmpty()) {
            throw new IllegalArgumentException("Tên đăng nhập không hợp lệ!");
        }
        return userRepository.findByUsername(username);
    }

    public List<User> searchUsers(String keyword) {
        return userRepository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(keyword, keyword);
    }


    // Lấy thông tin người dùng hiện tại từ SecurityContext
    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getPrincipal().equals("anonymousUser")) {
            throw new RuntimeException("Người dùng chưa đăng nhập!");
        }

        String username = auth.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng: " + username));
    }

    public User authenticateUser(String username, String password) {
        try {
            // Thực hiện xác thực với Spring Security
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );

            // Lưu thông tin vào SecurityContext
            SecurityContextHolder.getContext().setAuthentication(authentication);

            return userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
        } catch (Exception e) {
            throw new RuntimeException("Đăng nhập thất bại: " + e.getMessage());
        }
    }


    // Cập nhật thông tin cá nhân của người dùng đang đăng nhập
    public void updateUserProfile(User updatedUser) {
        User currentUser = getCurrentUser(); // không dùng id cố định nữa
        currentUser.setEmail(updatedUser.getEmail());
        currentUser.setPhone(updatedUser.getPhone());
        currentUser.setName(updatedUser.getName());

        if (updatedUser.getPassword() != null && !updatedUser.getPassword().isEmpty()) {
            currentUser.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
        }

        userRepository.save(currentUser);
        System.out.println("✅ Thông tin cá nhân đã được cập nhật: " + currentUser.getUsername());
    }

    // Lấy thông tin admin đang đăng nhập
    public User getCurrentAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String adminEmail = authentication.getName();
        return (User) userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new RuntimeException("Admin không tồn tại!"));
    }

    public boolean authenticate(String username, String password) {
        Optional<User> userOptional = userRepository.findByUsername(username);

        if (userOptional.isPresent()) {
            User user = userOptional.get();

            // So sánh mật khẩu nhập vào với mật khẩu mã hóa trong cơ sở dữ liệu
            return passwordEncoder.matches(password, user.getPassword());
        }

        return false;  // Trả về false nếu không tìm thấy người dùng hoặc mật khẩu không khớp
    }


    public void updateUser(Long id, User updatedUser) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setName(updatedUser.getName());
        user.setEmail(updatedUser.getEmail());
        user.setRole(updatedUser.getRole());

        userRepository.save(user);
    }

    public void createUser(User user) {
        userRepository.save(user);
    }


    public void deleteUser(Long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
        } else {
            throw new RuntimeException("User not found");
        }
    }







    // Lấy tất cả người dùng
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Tìm người dùng theo ID
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    // Cập nhật thông tin người dùng
    public User updateUser(User user) {
        return userRepository.save(user);
    }

}
