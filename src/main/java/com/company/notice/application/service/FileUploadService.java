package com.company.notice.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileUploadService {

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    public String uploadFile(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("업로드할 파일이 없습니다.");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || containsInvalidPath(originalFilename) || !isAllowedFileType(originalFilename)) {
            throw new IllegalArgumentException("허용되지 않는 파일 형식입니다.");
        }

        // 고유한 파일명 생성
        String fileExtension = getFileExtension(originalFilename);
        String fileName = UUID.randomUUID().toString() + "." + fileExtension;

        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        Path filePath = uploadPath.resolve(fileName);

        // MIME 타입 검증을 위해 임시 파일 생성
        Path tempFile = Files.createTempFile("upload-", "." + fileExtension);
        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, tempFile, StandardCopyOption.REPLACE_EXISTING);
        }
        String mimeType = Files.probeContentType(tempFile);
        if (!isAllowedMimeType(mimeType)) {
            Files.deleteIfExists(tempFile);
            throw new IllegalArgumentException("허용되지 않는 파일 형식입니다.");
        }

        Files.move(tempFile, filePath, StandardCopyOption.REPLACE_EXISTING);

        log.info("파일 업로드 완료: {}", fileName);
        return fileName;
    }

    public void deleteFile(String fileName) throws IOException {
        if (containsInvalidPath(fileName)) {
            throw new IllegalArgumentException("허용되지 않는 파일 경로입니다.");
        }

        Path filePath = Paths.get(uploadDir).resolve(fileName).normalize();
        if (Files.exists(filePath)) {
            Files.delete(filePath);
            log.info("파일 삭제 완료: {}", fileName);
        }
    }

    private boolean isAllowedFileType(String filename) {
        String extension = getFileExtension(filename).toLowerCase();
        return ALLOWED_EXTENSIONS.contains(extension);
    }

    private boolean isAllowedMimeType(String mimeType) {
        return mimeType != null && ALLOWED_MIME_TYPES.contains(mimeType.toLowerCase());
    }

    private boolean containsInvalidPath(String filename) {
        return filename.contains("..") || filename.contains("/") || filename.contains("\\");
    }

    private String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        return lastDotIndex > 0 ? filename.substring(lastDotIndex + 1) : "";
    }

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
        "jpg", "jpeg", "png", "gif", "pdf", "doc", "docx", "txt"
    );

    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
        "image/jpeg", "image/png", "image/gif",
        "application/pdf", "application/msword",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "text/plain"
    );
}
