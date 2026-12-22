package com.buslovskii.covertertopdfservice.kafka.consumer;

import com.buslovskii.covertertopdfservice.service.MinioFileService;
import com.buslovskii.covertertopdfservice.service.converter.Converter;
import com.buslovskii.dto.ConvertError;
import com.buslovskii.dto.ConvertResult;
import com.buslovskii.dto.FileToConvertEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.io.InputStream;

@Component
@RequiredArgsConstructor
public class FileConvertConsumer {

    private final MinioFileService minioFileService;

    private final Converter converter;

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @KafkaListener(topics = "files", groupId = "converter-group")
    public void onMessage(FileToConvertEvent event) {
        try (InputStream input = minioFileService.download(event.getPathToFile(), event.getKey())) {
            byte[] pdfBytes = converter.covertToPdf(input, event.getKey());

            String pdfKey = event.getKey() + "pdf";
            minioFileService.upload(pdfKey, pdfBytes, "pdf-files");

            kafkaTemplate.send("file-convert-out",
                    new ConvertResult(event.getPathToFile(), pdfKey));

        } catch (Exception e) {
            kafkaTemplate.send("file-convert-err",
                    new ConvertError(event.getPathToFile(), e.getMessage()));
        }
    }

}
