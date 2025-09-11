package com.company.notice.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileUploadServiceTest {

    @TempDir
    Path tempDir;

    private FileUploadService createService() throws Exception {
        FileUploadService service = new FileUploadService();
        Field field = FileUploadService.class.getDeclaredField("uploadDir");
        field.setAccessible(true);
        field.set(service, tempDir.toString());
        return service;
    }

    @Test
    void uploadFile_allowsValidFile() throws Exception {
        FileUploadService service = createService();
        MockMultipartFile file = new MockMultipartFile("file", "test.txt", "text/plain", "hello".getBytes());
        String savedName = service.uploadFile(file);
        assertTrue(Files.exists(tempDir.resolve(savedName)));
    }

    @Test
    void uploadFile_rejectsInvalidExtension() throws Exception {
        FileUploadService service = createService();
        MockMultipartFile file = new MockMultipartFile("file", "evil.exe", "application/octet-stream", new byte[]{0});
        assertThrows(IllegalArgumentException.class, () -> service.uploadFile(file));
    }
}
