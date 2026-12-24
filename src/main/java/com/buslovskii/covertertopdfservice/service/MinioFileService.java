package com.buslovskii.covertertopdfservice.service;

import io.minio.*;
import io.minio.messages.Item;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class MinioFileService {

    private final MinioClient minioClient;

    public List<String> listObjectNames(String bucketName) throws Exception {
        List<String> names = new ArrayList<>();
        Iterable<Result<Item>> results = minioClient.listObjects(
                ListObjectsArgs.builder()
                        .bucket(bucketName)
                        .recursive(true)
                        .build()
        );
        for (Result<Item> result : results) {
            names.add(result.get().objectName());
        }
        return names;
    }

    public void upload(String key, byte[] content, String contentType) throws Exception {

        try (ByteArrayInputStream inputContentStream = new ByteArrayInputStream(content)) {

            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket("pdf-files")
                            .object(key)
                            .stream(inputContentStream, content.length, -1)
                            .contentType(contentType)
                            .build());
        }
    }

    public InputStream download(String bucket, String key) throws Exception {
        return minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(bucket)
                        .object(key)
                        .build());
    }

}
