package com.resolution.video.video.controllers;

import com.resolution.video.video.service.UploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.services.s3.S3Client;

import java.io.IOException;

@RestController
@RequestMapping("/video")
public class UploadController {
    @Autowired
    UploadService uploadService;

    @PostMapping("/asset")
    public ResponseEntity<HttpStatus> uploadVideoToS3(@RequestParam("file") MultipartFile file) throws IOException {
        uploadService.uploadVideoToS3(file);
        return ResponseEntity.ok().build();
    }
}
