package com.buslovskii.covertertopdfservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class FileToConvertEvent {

    private String pathToFile;

    private String key;

}
