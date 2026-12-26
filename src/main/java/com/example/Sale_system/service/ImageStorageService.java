package com.example.Sale_system.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class ImageStorageService {
    private final String uploadDir = System.getProperty("user.dir") + "/uploads/";

    public String saveImage(MultipartFile file) {
        try {
            // Kiểm tra nếu file rỗng
            if (file.isEmpty()) {
                throw new RuntimeException("Файл пустой, загрузка невозможна.");
            }

            // Tạo tên file duy nhất
            String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Path filePath = Paths.get(uploadDir, fileName);

            // Đảm bảo thư mục tồn tại
            Files.createDirectories(Paths.get(uploadDir));

            // Lưu file vào thư mục
            Files.copy(file.getInputStream(), filePath);

            return "/uploads/" + fileName; // Trả về đường dẫn ảnh
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при сохранении изображения: " + e.getMessage());
        }
    }
}
