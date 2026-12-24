package com.buslovskii.covertertopdfservice.kafka.consumer;

import com.buslovskii.covertertopdfservice.dto.FileToConvertEvent;
import com.buslovskii.covertertopdfservice.service.FileProcessingService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FileConvertConsumer {

    private final FileProcessingService fileProcessingService;

    @KafkaListener(topics = "files", groupId = "converter-group")
    public void onMessage(FileToConvertEvent event) {
        fileProcessingService.convertFile(event);
    }

}
