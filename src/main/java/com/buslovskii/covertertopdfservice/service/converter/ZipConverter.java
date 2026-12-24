package com.buslovskii.covertertopdfservice.service.converter;

import com.buslovskii.covertertopdfservice.dto.FileType;
import org.apache.pdfbox.io.IOUtils;
import org.apache.pdfbox.io.RandomAccessReadBuffer;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Component
public class ZipConverter implements Converter {

    private final ConvertService convertService;

    public ZipConverter(@Lazy ConvertService convertService) {
        this.convertService = convertService;
    }

    @Override
    public boolean supports(String fileType) {
        return fileType.equalsIgnoreCase(FileType.ZIP.toString());
    }

    @Override
    public byte[] covertToPdf(InputStream source, String key) throws Exception {
        PDFMergerUtility merger = new PDFMergerUtility();
        ByteArrayOutputStream mergedOut = new ByteArrayOutputStream();
        merger.setDestinationStream(mergedOut);

        try (ZipInputStream zis = new ZipInputStream(source)) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (entry.isDirectory()) continue;

                String entryName = entry.getName();
                String ext = ConvertService.extension(entryName);

                byte[] pdfBytes;
                if (ext.equals("pdf")) {
                    pdfBytes = zis.readAllBytes();
                } else {
                    pdfBytes = convertService.convertToPdf(zis, entryName);
                }
                merger.addSource(new RandomAccessReadBuffer(pdfBytes));
            }
        }

        merger.mergeDocuments(IOUtils.createTempFileOnlyStreamCache());
        return mergedOut.toByteArray();

    }
}
