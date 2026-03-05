package com.noteapp.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class S3ServiceImpl implements S3Service {

    private final S3Client s3Client;

    private final String bucketName = "master-notes-storage";

    private final String region = "ap-southeast-1";

    @Override
    public String uploadFile(MultipartFile file) {

        try {

            String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();

            PutObjectRequest putObjectRequest =
                    PutObjectRequest.builder()
                            .bucket(bucketName)
                            .key(fileName)
                            .contentType(file.getContentType())
                            .build();

            s3Client.putObject(
                    putObjectRequest,
                    RequestBody.fromBytes(file.getBytes())
            );

            return getFileUrl(fileName);

        } catch (Exception e) {
            throw new RuntimeException("Failed to upload file to S3", e);
        }

    }

    @Override
    public void deleteFile(String fileUrl) {

        try {

            String fileName = extractFileName(fileUrl);

            DeleteObjectRequest deleteObjectRequest =
                    DeleteObjectRequest.builder()
                            .bucket(bucketName)
                            .key(fileName)
                            .build();

            s3Client.deleteObject(deleteObjectRequest);

        } catch (Exception e) {
            throw new RuntimeException("Failed to delete file from S3", e);
        }

    }

    private String getFileUrl(String fileName) {

        return "https://" + bucketName +
                ".s3." + region +
                ".amazonaws.com/" + fileName;
    }

    private String extractFileName(String fileUrl) {

        return fileUrl.substring(fileUrl.lastIndexOf("/") + 1);

    }

}