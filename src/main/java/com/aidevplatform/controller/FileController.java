package com.aidevplatform.controller;

import com.aidevplatform.dto.response.FileTreeNode;
import com.aidevplatform.service.project.FileService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @GetMapping("/tree/{projectId}")
    public ResponseEntity<FileTreeNode> getTree(@PathVariable Long projectId) {
        return ResponseEntity.ok(fileService.getFileTree(projectId));
    }

    @GetMapping("/content/{projectId}")
    public ResponseEntity<Map<String, String>> readFile(
            @PathVariable Long projectId,
            @RequestParam String path) {
        String content = fileService.readFile(projectId, path);
        return ResponseEntity.ok(Map.of("content", content, "path", path));
    }

    @PostMapping("/content/{projectId}")
    public ResponseEntity<Map<String, String>> writeFile(
            @PathVariable Long projectId,
            @RequestParam String path,
            @RequestBody String content) {
        fileService.writeFile(projectId, path, content);
        return ResponseEntity.ok(Map.of("status", "success", "path", path));
    }

    @DeleteMapping("/{projectId}")
    public ResponseEntity<Void> deleteFile(
            @PathVariable Long projectId,
            @RequestParam String path) {
        fileService.deleteFile(projectId, path);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/upload/{projectId}")
    public ResponseEntity<Map<String, String>> upload(
            @PathVariable Long projectId,
            @RequestParam String path,
            @RequestParam("file") MultipartFile file) {
        try {
            fileService.writeFile(projectId, path + "/" + file.getOriginalFilename(),
                    new String(file.getBytes()));
            return ResponseEntity.ok(Map.of("status", "success",
                    "fileName", file.getOriginalFilename()));
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
