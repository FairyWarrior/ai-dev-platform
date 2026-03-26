package com.aidevplatform.service.document;

import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.stream.Collectors;

@Service
public class DocumentParserService {

    public String parseDocument(MultipartFile file) {
        try {
            InputStreamResource resource = new InputStreamResource(file.getInputStream());
            TikaDocumentReader reader = new TikaDocumentReader(resource);
            return reader.get().stream()
                    .map(doc -> doc.getText())
                    .collect(Collectors.joining("\n"));
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse document: " + file.getOriginalFilename(), e);
        }
    }
}
