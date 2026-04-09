package com.aiproctoring.trainingservice.service;

import com.aiproctoring.trainingservice.entity.ModelType;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MinioStorageService {

    private final MinioClient minioClient;

    @Value("${minio.bucket}")
    private String bucket;

    public String uploadTrainedModel(UUID trainingJobId, ModelType modelType, byte[] content) throws Exception {
        boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
        if (!exists) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
        }

        String extension = modelType == ModelType.YOLO ? ".pt" : ".h5";
        String objectName = "models/" + trainingJobId + extension;

        minioClient.putObject(PutObjectArgs.builder()
                .bucket(bucket)
                .object(objectName)
                .stream(new ByteArrayInputStream(content), content.length, -1)
                .contentType("application/octet-stream")
                .build());

        return bucket + "/" + objectName;
    }
}