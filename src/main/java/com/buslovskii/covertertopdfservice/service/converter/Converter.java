package com.buslovskii.covertertopdfservice.service.converter;

import org.springframework.stereotype.Service;

import java.io.InputStream;

@Service
public interface Converter {

    boolean supports(String fileType);

    byte[] covertToPdf(InputStream source, String key) throws Exception;

}
