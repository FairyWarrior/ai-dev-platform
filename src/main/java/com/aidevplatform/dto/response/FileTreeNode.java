package com.aidevplatform.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileTreeNode {
    private String name;
    private String path;
    private boolean directory;
    private List<FileTreeNode> children;
    private long size;
}
