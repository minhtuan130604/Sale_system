package com.example.Sale_system.service;

import com.example.Sale_system.model.Customer;
import com.example.Sale_system.model.User;
import com.example.Sale_system.repository.CustomerRepository;
import com.example.Sale_system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository users;
    private final CustomerRepository customers;
    private final PasswordEncoder encoder;

    @Transactional
    public User register(String username, String password, String name, String email, String phone) {
        if (username.isBlank() || username.length() > 64 || users.findByUsername(username).isPresent()
                || customers.findByEmail(email).isPresent()) throw new IllegalArgumentException();
        User user = new User();
        user.setUsername(username);
        user.setRole("ROLE_CUSTOMER");
        user.setPassword(hash(password));
        setContact(user, name, email, phone);
        users.save(user);
        syncCustomer(user, new Customer());
        return user;
    }

    private String hash(String password) {
        if (password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72)
            throw new IllegalArgumentException();
        return encoder.encode(password);
    }

    private void setContact(User user, String name, String email, String phone) {
        if (name == null || name.isBlank() || phone == null || phone.isBlank() || email == null
                || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) throw new IllegalArgumentException();
        user.setName(name);
        user.setEmail(email);
        user.setPhone(phone);
    }

    private void syncCustomer(User user, Customer customer) {
        customer.setUser(user);
        customer.setName(user.getName());
        customer.setPhone(user.getPhone());
        customer.setEmail(user.getEmail());
        customers.save(customer);
    }

    public User getCurrentUser() {
        return users.findByUsername(SecurityContextHolder.getContext().getAuthentication().getName()).orElseThrow();
    }

    @Transactional
    public void updateUserProfile(User input) {
        User user = getCurrentUser();
        setContact(user, input.getName(), input.getEmail(), input.getPhone());
        if (input.getPassword() != null && !input.getPassword().isEmpty()) user.setPassword(hash(input.getPassword()));
        customers.findByUserId(user.getId()).ifPresent(customer -> syncCustomer(user, customer));
    }

    public List<User> searchUsers(String keyword) {
        return users.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(keyword, keyword);
    }

    @Transactional
    public void updateUser(Long id, User input) {
        User user = users.findById(id).orElseThrow();
        if (!List.of("ROLE_ADMIN", "ROLE_CUSTOMER").contains(input.getRole())
                || (id.equals(getCurrentUser().getId()) && !input.getRole().equals(user.getRole())))
            throw new IllegalArgumentException();
        setContact(user, input.getName(), input.getEmail(), input.getPhone());
        user.setRole(input.getRole());
        customers.findByUserId(id).ifPresent(customer -> syncCustomer(user, customer));
    }
}
