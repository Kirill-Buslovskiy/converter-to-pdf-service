package com.buslovskii.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ConvertResult {

    private String pathToFile;

    private String key;
}
