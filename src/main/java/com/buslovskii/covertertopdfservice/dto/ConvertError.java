package com.buslovskii.covertertopdfservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ConvertError {

    private String pathToFile;

    private String key;
}
