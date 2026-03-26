package com.aidevplatform.dto.request;

import lombok.Data;
import java.util.List;

@Data
public class DocGenRequest {
    private Long projectId;
    private String scope = "ALL";
    private List<String> filePaths;
    private String docType = "DESIGN_DOC";
    private boolean includeClassDiagram = true;
    private boolean includeSequenceDiagram = true;
}
