package com.buslovskii.covertertopdfservice.service.converter;

import com.buslovskii.covertertopdfservice.dto.FileType;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Component
public class TxtConverter implements Converter {
    @Override
    public boolean supports(String fileType) {
        return fileType.equalsIgnoreCase(FileType.TXT.toString());
    }

    @Override
    public byte[] covertToPdf(InputStream source, String key) throws IOException {
        String text = new String(source.readAllBytes(), StandardCharsets.UTF_8);

        try (PDDocument doc = new PDDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            PDFont font = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            float fontSize = 12;
            float margin = 50;
            float leading = fontSize * 1.5f;
            float maxWidth = PDRectangle.A4.getWidth() - 2 * margin;

            List<String> allLines = new ArrayList<>();
            for (String line : text.split("\\R", -1)) {
                allLines.addAll(wrapLine(line, font, fontSize, maxWidth));
            }

            float usableHeight = PDRectangle.A4.getHeight() - 2 * margin;
            int linesPerPage = Math.max(1, (int) (usableHeight / leading));

            for (int i = 0; i < allLines.size(); i += linesPerPage) {
                List<String> pageLines = allLines.subList(i,
                        Math.min(i + linesPerPage, allLines.size()));
                writePage(doc, pageLines, font, fontSize, margin, leading);
            }


            doc.save(out);
            return out.toByteArray();
        }
    }

    private List<String> wrapLine(String line, PDFont font, float fontSize, float maxWidth) throws IOException {
        List<String> result = new ArrayList<>();
        if (line.isEmpty()) {
            result.add("");
            return result;
        }

        StringBuilder current = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            current.append(c);

            float width = font.getStringWidth(current.toString()) / 1000 * fontSize;
            if (width > maxWidth) {
                current.deleteCharAt(current.length() - 1);
                if (!current.isEmpty()) {
                    result.add(current.toString());
                }
                current = new StringBuilder();
                current.append(c);
            }
        }
        if (!current.isEmpty()) {
            result.add(current.toString());
        }
        return result;
    }

    private void writePage(PDDocument doc, List<String> lines, PDFont font, float fontSize,
                           float margin, float leading) throws IOException {
        PDPage page = new PDPage(PDRectangle.A4);
        doc.addPage(page);

        try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
            cs.beginText();
            cs.setFont(font, fontSize);
            cs.newLineAtOffset(margin, page.getMediaBox().getHeight() - margin);

            float y = page.getMediaBox().getHeight() - margin;
            for (String line : lines) {
                if (y < margin + leading) {
                    break;
                }
                cs.showText(line);
                cs.newLineAtOffset(0, -leading);
                y -= leading;
            }
            cs.endText();
        }
    }
}
