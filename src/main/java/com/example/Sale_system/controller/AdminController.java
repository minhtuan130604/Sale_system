    package com.example.Sale_system.controller;

    import com.example.Sale_system.model.*;
    import com.example.Sale_system.repository.UserRepository;
    import com.example.Sale_system.service.ImageStorageService;
    import com.example.Sale_system.service.OrderService;
    import com.example.Sale_system.service.ProductService;
    import com.example.Sale_system.service.UserService;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.stereotype.Controller;
    import org.springframework.ui.Model;
    import org.springframework.web.bind.annotation.*;
    import org.springframework.web.multipart.MultipartFile;

    import java.util.List;

    @Controller
    @RequestMapping("/admin")
    public class AdminController {

        private final UserService userService;
        private final ProductService productService;
        private final OrderService orderService;
        @Autowired
        private ImageStorageService imageStorageService;
        @Autowired
        private UserRepository userRepository;



        @Autowired
        public AdminController(UserService userService, ProductService productService, OrderService orderService) {
            this.userService = userService;
            this.productService = productService;
            this.orderService = orderService;
        }

        @GetMapping
        public String redirectToDashboard() {
            return "redirect:/admin/dashboard"; // Chuyển hướng đến trang dashboard
        }


        @GetMapping("/dashboard")
        public String adminDashboard(Model model) {
            try {
                long totalProducts = productService.getAllProducts().size();
                long totalOrders = orderService.getAllOrders().size();
                long totalCustomers = userRepository.countByRole("ROLE_CUSTOMER");

                System.out.println("🛒 Tổng sản phẩm: " + totalProducts);
                System.out.println("📦 Tổng đơn hàng: " + totalOrders);

                model.addAttribute("totalProducts", totalProducts);
                model.addAttribute("totalOrders", totalOrders);
                model.addAttribute("totalCustomers", totalCustomers);

                return "admin-dashboard.html"; // Đảm bảo khớp với file `admin-dashboard.html`
            } catch (Exception e) {
                System.out.println("❌ Lỗi trong AdminController: " + e.getMessage());
                model.addAttribute("errorMessage", "Lỗi khi lấy dữ liệu: " + e.getMessage());
                return "error-page"; // Chuyển hướng đến trang lỗi tùy chỉnh
            }
        }



        // Quản lý người dùng
        @GetMapping("/users")
        public String manageUsers(@RequestParam(required = false) String keyword, Model model) {
            List<User> users;

            if (keyword != null && !keyword.isEmpty()) {
                users = userService.searchUsers(keyword);
            } else {
                users = userService.findAll(); // Hiển thị tất cả nếu không có từ khóa tìm kiếm
            }

            model.addAttribute("users", users);
            return "manage-users";
        }


        @PostMapping("/user/{id}/edit")
        public String editUser(@PathVariable Long id, @ModelAttribute User user) {
            User existingUser = userService.getUserById(id)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Lấy role từ user (ví dụ: "ADMIN" hoặc "CUSTOMER")
            String rawRole = user.getRole();
            // Thêm "ROLE_" trước tên role
            if (!rawRole.startsWith("ROLE_")) {
                rawRole = "ROLE_" + rawRole;
            }

            existingUser.setName(user.getName());
            existingUser.setEmail(user.getEmail());
            existingUser.setRole(user.getRole());
            existingUser.setPhone(user.getPhone());

            userService.updateUser(id, existingUser);
            return "redirect:/admin/users";
        }




        //@PostMapping("/user/{id}/update")
        //public String updateUser(@PathVariable Long id, @ModelAttribute User user) {
            //userService.updateUser(user);
           //return "redirect:/admin/users";
        //}


        @RequestMapping(value = "/user/{id}/delete")
        public String deleteUser(@PathVariable Long id) {
            try {
                userService.deleteUser(id);  // Gọi dịch vụ để xóa người dùng
            } catch (RuntimeException e) {
                // Ghi log hoặc xử lý ngoại lệ tại đây nếu cần
                System.out.println("Error: " + e.getMessage());
                return "redirect:/admin/users?error=true"; // Quay lại trang danh sách người dùng nếu có lỗi
            }
            return "redirect:/admin/users";  // Quay lại trang danh sách người dùng sau khi xóa thành công
        }




        @GetMapping("/user/{id}/edit")
        public String editUserForm(@PathVariable Long id, Model model) {
            User user = userService.getUserById(id)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            model.addAttribute("user", user);
            return "edit-users"; // Đảm bảo đúng đường dẫn tới file HTML
        }




        // Lấy danh sách sản phẩm
        @GetMapping("/products")
        public String manageProducts(@RequestParam(required = false) String category,
                                     @RequestParam(required = false) String keyword,
                                     Model model) {
            List<Product> products;

            if ((category != null && !category.isEmpty()) || (keyword != null && !keyword.isEmpty())) {
                products = productService.searchByCategoryAndKeyword(category, keyword);
            } else {
                products = productService.findAll();
            }

            model.addAttribute("products", products);
            return "manage-products";
        }




        // Thêm sản phẩm mới
        @GetMapping("/product/add")
        public String addProductForm(Model model) {
            model.addAttribute("product", new Product());
            return "add-product";
        }

        @PostMapping("/product/add")
        public String addProduct(@RequestParam String name, @RequestParam String category,
                                 @RequestParam Double price, @RequestParam("imageFile") MultipartFile imageFile) {
            if (imageFile.isEmpty()) {
                return "redirect:/admin/product/add?error=image-required";
            }

            // Kiểm tra thông tin về file
            System.out.println("Received file: " + imageFile.getOriginalFilename());

            // Lưu ảnh
            String imageUrl = imageStorageService.saveImage(imageFile);

            Product product = new Product();
            product.setName(name);
            product.setCategory(category);
            product.setPrice(price);
            product.setImageUrl(imageUrl);

            productService.saveProduct(product);
            return "redirect:/admin/products";
        }




        // Sửa thông tin sản phẩm
        @GetMapping("/product/{id}/edit")
        public String editProduct(@PathVariable Long id, Model model) {
            Product product = productService.getProductById(id).orElseThrow(() -> new RuntimeException("Product not found"));
            model.addAttribute("product", product);
            return "edit-product";
        }

        @PostMapping("/product/{id}/edit")
        public String updateProduct(@PathVariable Long id, @ModelAttribute Product product,
                                    @RequestParam(required = false) MultipartFile imageFile,
                                    @RequestParam(required = false) String existingImageUrl) {
            Product existingProduct = productService.getProductById(id)
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            existingProduct.setName(product.getName());
            existingProduct.setCategory(product.getCategory());
            existingProduct.setPrice(product.getPrice());

            // Kiểm tra nếu người dùng tải ảnh mới, lưu ảnh mới
            if (imageFile != null && !imageFile.isEmpty()) {
                String imageUrl = imageStorageService.saveImage(imageFile);
                existingProduct.setImageUrl(imageUrl);
            }
            // Nếu không có ảnh mới nhưng ảnh cũ bị null, giữ nguyên ảnh từ database
            else if (existingImageUrl != null && !existingImageUrl.isEmpty()) {
                existingProduct.setImageUrl(existingImageUrl);
            } else {
                existingProduct.setImageUrl(existingProduct.getImageUrl()); // Giữ ảnh cũ từ database
            }

            productService.updateProduct(id, existingProduct);
            return "redirect:/admin/products";
        }





        @GetMapping("/product/{id}/delete")
        public String deleteProduct(@PathVariable Long id) {
            productService.deleteProduct(id);
            return "redirect:/admin/products"; // ✅
        }



        // Quản lý đơn hàng
        @GetMapping("/orders")
        public String manageOrders(Model model) {
            List<Order> orders = orderService.getAllOrders();

            for (Order o : orders) {
                System.out.println("Order ID: " + o.getId());
                if (o.getUser() == null) {
                    System.out.println("⚠️ User is NULL for order ID: " + o.getId());
                } else {
                    System.out.println("✅ User: " + o.getUser().getName());
                }
            }

            model.addAttribute("orders", orders);
            return "manage-orders";
        }


        @PostMapping("/order/{id}/update-status")
        public String updateOrderStatus(@PathVariable Long id, @RequestParam String status) {
            orderService.updateOrderStatus(id, status);
            return "redirect:/admin/orders";
        }


        @GetMapping("/order/{id}/edit")
        public String editOrder(@PathVariable Long id, Model model) {
            Order order = orderService.getOrderById(id).orElseThrow(() -> new RuntimeException("Order not found"));
            model.addAttribute("order", order);
            return "edit-order";
        }

        @PostMapping("/order/{id}/edit")
        public String updateOrder(@PathVariable Long id, @ModelAttribute Order order) {
            orderService.updateOrder(id, order);
            return "redirect:/admin/orders";
        }

        @GetMapping("/revenue")
        public String viewRevenue(Model model) {
            double monthlyRevenue = orderService.calculateMonthlyRevenue();
            long totalOrders = orderService.countAllOrders();
            long totalProductsSold = orderService.countTotalProductsSold();
            List<ProductSalesDTO> topProducts = orderService.getTopSellingProducts();

            model.addAttribute("monthlyRevenue", monthlyRevenue);
            model.addAttribute("totalOrders", totalOrders);
            model.addAttribute("totalProductsSold", totalProductsSold);
            model.addAttribute("topProducts", topProducts);

            return "revenue-report";
        }



    }
