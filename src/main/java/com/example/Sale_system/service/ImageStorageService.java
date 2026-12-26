package com.example.Sale_system.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import javax.imageio.ImageIO;
import java.io.*;
import java.nio.file.*;
import java.util.UUID;

@Service
public class ImageStorageService {
    public String saveImage(MultipartFile file) {
        try (var stream = file.getInputStream(); var input = ImageIO.createImageInputStream(stream)) {
            var readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new IllegalArgumentException();
            var reader = readers.next();
            try {
                reader.setInput(input);
                String format = reader.getFormatName();
                if (!("PNG".equalsIgnoreCase(format) || "JPEG".equalsIgnoreCase(format))
                        || (long) reader.getWidth(0) * reader.getHeight(0) > 16000000)
                    throw new IllegalArgumentException();
                var image = reader.read(0);
                String name = UUID.randomUUID() + (format.equalsIgnoreCase("PNG") ? ".png" : ".jpg");
                Path dir = Files.createDirectories(Path.of("uploads"));
                if (!ImageIO.write(image, format, dir.resolve(name).toFile())) throw new IllegalArgumentException();
                return "/uploads/" + name;
            } finally {
                reader.dispose();
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Не удалось сохранить изображение", e);
        }
    }
}
