package com.buslovskii.covertertopdfservice.service.converter;

import com.buslovskii.dto.FileToConvertEvent;
import com.buslovskii.dto.FileType;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

@Slf4j
@Component
public class JpgConverter implements Converter {

    @Override
    public boolean supports(String fileType) {

        return  fileType.equalsIgnoreCase(FileType.JPG.toString());
    }

    @Override
    public byte[] covertToPdf(InputStream source, String key) throws IOException {
        byte[] imageBytes = source.readAllBytes();
        try (PDDocument doc = new PDDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);
            PDImageXObject image = PDImageXObject.createFromByteArray(doc, imageBytes, "jpg");
            float margin = 36;
            float pw = page.getMediaBox().getWidth();
            float ph = page.getMediaBox().getHeight();
            float scale = Math.min((pw - 2 * margin) / image.getWidth(),
                    (ph - 2 * margin) / image.getHeight());
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.drawImage(image, margin, margin,
                        image.getWidth() * scale, image.getHeight() * scale);
            }
            doc.save(out);
            return out.toByteArray();
        }
    }
}
