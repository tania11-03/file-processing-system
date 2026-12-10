package com.tania.fileprocessor.repository;

import com.tania.fileprocessor.model.ErrorRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ErrorRecordRepository extends JpaRepository<ErrorRecord,Long> {
    List<ErrorRecord> findByFileId(Long fileId);
    long countByFileId(Long fileId);
}
