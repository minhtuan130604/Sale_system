package com.example.Sale_system.controller;

import com.example.Sale_system.model.*;
import com.example.Sale_system.repository.*;
import com.example.Sale_system.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.time.YearMonth;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {
    private final ProductService catalog;
    private final ProductRepository products;
    private final UserRepository users;
    private final UserService accounts;
    private final OrderService sales;
    private final OrderRepository orders;
    private final ImageStorageService images;
    private final SupportRequestRepository support;

    @GetMapping({"", "/dashboard", "/revenue"})
    String dashboard(@RequestParam(required = false) String month, Model model) {
        YearMonth period = month == null || month.isBlank() ? YearMonth.now() : YearMonth.parse(month);
        model.addAttribute("period", period);
        model.addAttribute("report", sales.report(period));
        model.addAttribute("totalProducts", products.count());
        model.addAttribute("totalOrders", orders.count());
        model.addAttribute("recent", orders.findTop5ByOrderByOrderDateDesc());
        model.addAttribute("totalCustomers", users.countByRole("ROLE_CUSTOMER"));
        return "admin-dashboard";
    }

    @GetMapping("/users")
    String users(@RequestParam(defaultValue = "") String keyword, Model model) {
        model.addAttribute("users", keyword.isBlank() ? users.findAll() : accounts.searchUsers(keyword));
        return "manage-users";
    }

    @GetMapping("/user/{id}/edit")
    String editUser(@PathVariable Long id, Model model) {
        model.addAttribute("user", users.findById(id).orElseThrow());
        return "edit-users";
    }

    @PostMapping("/user/{id}/edit")
    String updateUser(@PathVariable Long id, @ModelAttribute User user) {
        accounts.updateUser(id, user);
        return "redirect:/admin/users";
    }

    @PostMapping("/user/{id}/delete")
    String deleteUser(@PathVariable Long id) {
        if (accounts.getCurrentUser().getId().equals(id)) throw new IllegalArgumentException();
        users.deleteById(id);
        return "redirect:/admin/users";
    }

    @GetMapping("/products")
    String products(@ModelAttribute("filter") ProductService.Filter filter, @RequestParam(defaultValue="0") int page,
                    Model model) {
        var result = catalog.search(filter, page);
        model.addAttribute("result", result);
        model.addAttribute("products", result.getContent());
        return "manage-products";
    }

    @GetMapping({"/product/add", "/product/{id}/edit"})
    String edit(@PathVariable(required = false) Long id, Model model) {
        model.addAttribute("product", id == null ? new Product() : products.findById(id).orElseThrow());
        return "edit-product";
    }

    @PostMapping({"/product/add", "/product/{id}/edit"})
    String save(@PathVariable(required = false) Long id, @RequestParam String name, @RequestParam String category,
                @RequestParam BigDecimal price, @RequestParam(defaultValue = "") String description,
                @RequestParam(required = false) MultipartFile imageFile) {
        if (name.isBlank() || category.isBlank() || price.signum() < 0 || price.scale() > 2
                || price.compareTo(new BigDecimal("1000000000000")) >= 0 || description.length() > 255)
            throw new IllegalArgumentException();
        Product product = id == null ? new Product() : products.findById(id).orElseThrow();
        product.setName(name.strip());
        product.setDescription(description.strip());
        product.setCategory(category);
        product.setPrice(price);
        if (imageFile != null && !imageFile.isEmpty()) product.setImageUrl(images.saveImage(imageFile));
        products.save(product);
        return "redirect:/admin/products";
    }

    @PostMapping("/product/{id}/delete")
    String delete(@PathVariable Long id) {
        products.deleteById(id);
        return "redirect:/admin/products";
    }

    @GetMapping("/orders")
    String orders(Model model) {
        model.addAttribute("orders", orders.findAllByOrderByOrderDateDesc());
        return "manage-orders";
    }

    @PostMapping("/order/{id}/update-status")
    String transition(@PathVariable Long id, @RequestParam OrderStatus status) {
        sales.updateOrderStatus(id, status);
        return "redirect:/admin/orders";
    }

    @GetMapping("/support")
    String requests(Model model) {
        model.addAttribute("tickets", support.findAll());
        return "dashboard/support";
    }

    @PostMapping("/support/{id}/resolve")
    String resolve(@PathVariable Long id) {
        var ticket = support.findById(id).orElseThrow();
        ticket.setStatus("Решено");
        support.save(ticket);
        return "redirect:/admin/support";
    }

    @ExceptionHandler({DataIntegrityViolationException.class, IllegalArgumentException.class, java.time.DateTimeException.class})
    String invalid(RedirectAttributes flash) {
        flash.addFlashAttribute("error", "Изменения не сохранены. Проверьте поля и связанные записи.");
        return "redirect:/admin/dashboard";
    }
}
