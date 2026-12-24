package com.buslovskii.covertertopdfservice.service.converter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ConvertService {

    private final List<Converter> converters;

    static String extension(String name) {
        int i = name.lastIndexOf('.');
        return i < 0 ? "" : name.substring(i + 1).toLowerCase();
    }

    public byte[] convertToPdf(InputStream in, String name) throws Exception {
        String ext = extension(name);
        return converters.stream()
                .filter(c -> c.supports(ext))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported: " + ext))
                .covertToPdf(in, name);
    }
}
