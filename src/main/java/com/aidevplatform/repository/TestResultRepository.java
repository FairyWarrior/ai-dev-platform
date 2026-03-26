package com.aidevplatform.repository;

import com.aidevplatform.entity.TestResult;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TestResultRepository extends JpaRepository<TestResult, Long> {
    List<TestResult> findByCodeFileId(Long codeFileId);
}
