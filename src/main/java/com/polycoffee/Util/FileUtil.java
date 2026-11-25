package com.polycoffee.Util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import com.polycoffee.exception.ValidationException;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.Part;

/** Lab 4 - Bài 1: lưu ảnh đồ uống tải lên vào thư mục /images của ứng dụng. */
public final class FileUtil {
    private static final Set<String> ALLOWED = Set.of("jpg", "jpeg", "png", "gif", "webp");

    private FileUtil() {}

    /** Trả về tên file đã lưu, hoặc null nếu người dùng không chọn file. */
    public static String saveImage(HttpServletRequest request, String partName) throws IOException, ServletException {
        Part part = request.getContentType() != null
                && request.getContentType().toLowerCase(Locale.ROOT).startsWith("multipart/")
                ? request.getPart(partName) : null;
        if (part == null || part.getSize() == 0) {
            return null;
        }
        String submitted = part.getSubmittedFileName();
        String ext = extension(submitted);
        if (!ALLOWED.contains(ext)) {
            throw new ValidationException("Ảnh chỉ nhận định dạng jpg, jpeg, png, gif, webp");
        }
        ServletContext context = request.getServletContext();
        String dir = context == null ? null : context.getRealPath("/images");
        if (dir == null) {
            return null;
        }
        Files.createDirectories(Path.of(dir));
        String fileName = UUID.randomUUID().toString().substring(0, 8) + "." + ext;
        try (InputStream in = part.getInputStream()) {
            Files.copy(in, Path.of(dir, fileName), StandardCopyOption.REPLACE_EXISTING);
        }
        return fileName;
    }

    static String extension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }
}
