package com.tania.fileprocessor.repository;

import com.tania.fileprocessor.model.FileUpload;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FileUploadRepository extends JpaRepository<FileUpload,Long> {
}
