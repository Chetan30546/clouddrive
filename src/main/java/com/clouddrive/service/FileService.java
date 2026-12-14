
package com.clouddrive.service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;

import com.clouddrive.entity.FileEntity;
import com.clouddrive.repository.FileRepository;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;

@Service
public class FileService {

    private final S3Client s3Client;
    private final FileRepository fileRepository;

    @Value("${aws.s3.bucket}")
    private String bucketName;

    public FileService(S3Client s3Client,
                       FileRepository fileRepository) {
        this.s3Client = s3Client;
        this.fileRepository = fileRepository;
    }

    // Upload file to AWS S3
    public FileEntity uploadFile(MultipartFile file, String email)
            throws IOException {

        String originalName = file.getOriginalFilename();

        String objectKey = UUID.randomUUID().toString()
                + "_" + originalName;

        String contentType = file.getContentType();

        if (contentType == null) {
            contentType = "application/octet-stream";
        }

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(objectKey)
                .contentType(contentType)
                .build();

        s3Client.putObject(
                request,
                RequestBody.fromInputStream(
                        file.getInputStream(), file.getSize()));

        FileEntity entity = new FileEntity();

        entity.setFileName(originalName);
        entity.setFileType(contentType);
        entity.setFileSize(file.getSize());
        entity.setStorageName(objectKey);
        entity.setOwnerEmail(email);
        entity.setUploadDate(LocalDateTime.now());

        return fileRepository.save(entity);
    }

    // List user's files
    public List<FileEntity> getMyFiles(String email) {
        return fileRepository.findByOwnerEmail(email);
    }

    // Find file belonging to the logged-in user
    public FileEntity getFileById(Long id, String email) {
        return fileRepository.findByIdAndOwnerEmail(id, email);
    }

    // Download file from AWS S3
    public byte[] downloadFile(String storageName) {

        GetObjectRequest request = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(storageName)
                .build();

        ResponseBytes<GetObjectResponse> objectBytes =
                s3Client.getObjectAsBytes(request);

        return objectBytes.asByteArray();
    }

    // Delete file from AWS S3 and MySQL
    @Transactional
    public String deleteFile(Long id, String email) {

        FileEntity file =
                fileRepository.findByIdAndOwnerEmail(id, email);

        if (file == null) {
            return "File not found!";
        }

        DeleteObjectRequest request = DeleteObjectRequest.builder()
                .bucket(bucketName)
                .key(file.getStorageName())
                .build();

        s3Client.deleteObject(request);

        fileRepository.delete(file);

        return "File deleted successfully!";
    }
}
