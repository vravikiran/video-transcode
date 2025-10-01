package com.resolution.video.video.service;

import com.resolution.video.video.util.Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetUrlRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;

@Service
public class UploadService {
    @Autowired
    S3Client s3Client;
    @Autowired
    MediaConvertService mediaConvertService;

    public void uploadVideoToS3(MultipartFile file) throws IOException {
        String key = "test/"+file.getOriginalFilename();
        PutObjectRequest putObjectRequest = PutObjectRequest.builder().bucket(Constants.PROFILE_BUCKET).key(key).build();
        s3Client.putObject(putObjectRequest,
                RequestBody.fromInputStream(file.getInputStream(), file.getBytes().length));
        GetUrlRequest request = GetUrlRequest.builder().bucket(Constants.PROFILE_BUCKET).key(key).build();
        s3Client.utilities().getUrl(request);
        mediaConvertService.convertVideo("test/"+file.getOriginalFilename());
    }

}
