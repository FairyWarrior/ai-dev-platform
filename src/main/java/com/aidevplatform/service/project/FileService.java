package com.aidevplatform.service.project;

import com.aidevplatform.dto.response.FileTreeNode;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class FileService {

    private final ProjectService projectService;

    public FileService(ProjectService projectService) {
        this.projectService = projectService;
    }

    public FileTreeNode getFileTree(Long projectId) {
        String workspacePath = projectService.getWorkspacePath(projectId);
        Path root = Paths.get(workspacePath);
        return buildTreeNode(root);
    }

    public String getFileTreeAsText(Long projectId) {
        String workspacePath = projectService.getWorkspacePath(projectId);
        Path root = Paths.get(workspacePath);
        StringBuilder sb = new StringBuilder();
        buildTreeText(root, "", sb);
        return sb.toString();
    }

    public String readFile(Long projectId, String relativePath) {
        Path filePath = resolveAndValidate(projectId, relativePath);
        try {
            return Files.readString(filePath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read file: " + relativePath, e);
        }
    }

    public void writeFile(Long projectId, String relativePath, String content) {
        Path filePath = resolveAndValidate(projectId, relativePath);
        try {
            Files.createDirectories(filePath.getParent());
            Files.writeString(filePath, content);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write file: " + relativePath, e);
        }
    }

    public void deleteFile(Long projectId, String relativePath) {
        Path filePath = resolveAndValidate(projectId, relativePath);
        try {
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete file: " + relativePath, e);
        }
    }

    public String getCodeSamples(Long projectId, List<String> filePaths) {
        String workspacePath = projectService.getWorkspacePath(projectId);
        StringBuilder sb = new StringBuilder();

        if (filePaths != null && !filePaths.isEmpty()) {
            for (String fp : filePaths) {
                appendFileContent(sb, Paths.get(workspacePath, fp));
            }
        } else {
            // Auto-scan: collect up to 10 source files
            Path root = Paths.get(workspacePath);
            try (Stream<Path> walk = Files.walk(root, 5)) {
                walk.filter(Files::isRegularFile)
                    .filter(p -> isSourceFile(p.getFileName().toString()))
                    .limit(10)
                    .forEach(p -> appendFileContent(sb, p));
            } catch (IOException e) {
                sb.append("Error scanning files: ").append(e.getMessage());
            }
        }
        return sb.toString();
    }

    private void appendFileContent(StringBuilder sb, Path path) {
        try {
            if (Files.exists(path) && Files.size(path) < 50_000) {
                sb.append("\n### ").append(path.getFileName()).append("\n```\n");
                sb.append(Files.readString(path));
                sb.append("\n```\n");
            }
        } catch (IOException ignored) {
        }
    }

    private boolean isSourceFile(String name) {
        return name.endsWith(".java") || name.endsWith(".py") || name.endsWith(".js")
                || name.endsWith(".ts") || name.endsWith(".go") || name.endsWith(".rs")
                || name.endsWith(".cpp") || name.endsWith(".c") || name.endsWith(".h")
                || name.endsWith(".xml") || name.endsWith(".yml") || name.endsWith(".yaml")
                || name.endsWith(".json") || name.endsWith(".sql");
    }

    private Path resolveAndValidate(Long projectId, String relativePath) {
        String workspacePath = projectService.getWorkspacePath(projectId);
        Path root = Paths.get(workspacePath).toAbsolutePath().normalize();
        Path resolved = root.resolve(relativePath).toAbsolutePath().normalize();

        if (!resolved.startsWith(root)) {
            throw new SecurityException("Path traversal attempt detected: " + relativePath);
        }
        return resolved;
    }

    private FileTreeNode buildTreeNode(Path path) {
        FileTreeNode node = FileTreeNode.builder()
                .name(path.getFileName() != null ? path.getFileName().toString() : path.toString())
                .path(path.toString())
                .directory(Files.isDirectory(path))
                .build();

        if (Files.isDirectory(path)) {
            try (Stream<Path> children = Files.list(path)) {
                List<FileTreeNode> childNodes = children
                        .sorted(Comparator.comparing(p -> !Files.isDirectory(p)))
                        .map(this::buildTreeNode)
                        .collect(Collectors.toList());
                node.setChildren(childNodes);
            } catch (IOException e) {
                node.setChildren(new ArrayList<>());
            }
        } else {
            try {
                node.setSize(Files.size(path));
            } catch (IOException ignored) {
            }
        }
        return node;
    }

    private void buildTreeText(Path path, String indent, StringBuilder sb) {
        sb.append(indent).append(path.getFileName()).append(Files.isDirectory(path) ? "/" : "").append("\n");
        if (Files.isDirectory(path)) {
            try (Stream<Path> children = Files.list(path)) {
                children.sorted(Comparator.comparing(p -> !Files.isDirectory(p)))
                        .forEach(child -> buildTreeText(child, indent + "  ", sb));
            } catch (IOException ignored) {
            }
        }
    }
}
