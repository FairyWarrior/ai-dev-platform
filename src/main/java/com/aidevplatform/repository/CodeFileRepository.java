package com.aidevplatform.repository;

import com.aidevplatform.entity.CodeFile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CodeFileRepository extends JpaRepository<CodeFile, Long> {
    List<CodeFile> findByProjectId(Long projectId);
    Optional<CodeFile> findByProjectIdAndFilePath(Long projectId, String filePath);
}
