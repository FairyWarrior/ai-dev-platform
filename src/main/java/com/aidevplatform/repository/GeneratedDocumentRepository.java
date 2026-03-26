package com.aidevplatform.repository;

import com.aidevplatform.entity.GeneratedDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GeneratedDocumentRepository extends JpaRepository<GeneratedDocument, Long> {
    List<GeneratedDocument> findByProjectId(Long projectId);
    List<GeneratedDocument> findByProjectIdAndType(Long projectId, String type);
}
