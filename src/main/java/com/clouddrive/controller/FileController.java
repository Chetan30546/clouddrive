
package com.clouddrive.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ContentDisposition;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.clouddrive.entity.FileEntity;
import com.clouddrive.service.FileService;

@RestController
@RequestMapping("/api/files")
@CrossOrigin(origins = "*")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    // Upload file
    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        try {
            FileEntity uploadedFile = fileService.uploadFile(
                    file, authentication.getName());

            return ResponseEntity.ok(uploadedFile);

        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body("File upload failed: " + e.getMessage());
        }
    }

    // List user's files
    @GetMapping
    public ResponseEntity<List<FileEntity>> getMyFiles(
            Authentication authentication) {

        List<FileEntity> files =
                fileService.getMyFiles(authentication.getName());

        return ResponseEntity.ok(files);
    }

    // Download file
    @GetMapping("/{id}/download")
    public ResponseEntity<?> downloadFile(
            @PathVariable Long id,
            Authentication authentication) {

        FileEntity file = fileService.getFileById(
                id, authentication.getName());

        if (file == null) {
            return ResponseEntity.notFound().build();
        }

        byte[] data = fileService.downloadFile(
                file.getStorageName());

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.getFileType()))
                .header(
                    HttpHeaders.CONTENT_DISPOSITION,
                    ContentDisposition.attachment()
                        .filename(file.getFileName())
                        .build().toString()
                )
                .body(data);
    }

    // Delete file
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFile(
            @PathVariable Long id,
            Authentication authentication) {

        String result = fileService.deleteFile(
                id, authentication.getName());

        if (result.equals("File not found!")) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(result);
    }
}
