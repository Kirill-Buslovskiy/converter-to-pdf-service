package com.buslovskii.covertertopdfservice.service;

import com.buslovskii.covertertopdfservice.dto.ConvertError;
import com.buslovskii.covertertopdfservice.dto.ConvertResult;
import com.buslovskii.covertertopdfservice.dto.FileToConvertEvent;
import com.buslovskii.covertertopdfservice.kafka.producer.FileEventProducer;
import com.buslovskii.covertertopdfservice.service.converter.ConvertService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.InputStream;

@Service
@RequiredArgsConstructor
public class FileProcessingService {

    private final MinioFileService minioFileService;

    private final FileEventProducer fileEventProducer;

    private final ConvertService convertService;

    public void convertFile(FileToConvertEvent event) {
        try (InputStream input = minioFileService.download(event.getPathToFile(), event.getKey())) {

            byte[] pdfBytes = convertService.convertToPdf(input, event.getKey());

            String pdfKey = event.getKey() + "pdf";
            minioFileService.upload(pdfKey, pdfBytes, "pdf-files");

            fileEventProducer.send("file-convert-out",
                    new ConvertResult(event.getPathToFile(), pdfKey));

        } catch (Exception e) {
            fileEventProducer.send("file-convert-err",
                    new ConvertError(event.getPathToFile(), e.getMessage()));
        }
    }
}
