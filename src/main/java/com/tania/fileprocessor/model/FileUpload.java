package com.tania.fileprocessor.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Schema(description = "Details of an uploaded CSV file")
public class FileUpload {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Auto-generated ID", example = "1")
    private Long id;

    @Schema(description = "Original CSV filename", example = "sales_data.csv")
    private String fileName;
    @Enumerated(EnumType.STRING)
    @Schema(description = "Processing status", example = "COMPLETED")
    private FileStatus status=FileStatus.PENDING;
    private long totalRows;
    private long validRows;
    private long errorRows;
    private long lastRow;

    public long getLastRow() {
        return lastRow;
    }

    public void setLastRow(long lastRow) {
        this.lastRow = lastRow;
    }

    private LocalDateTime uploadedAt=LocalDateTime.now();

    public Long getId() {
        return id;
    }



    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public FileStatus getStatus() {
        return status;
    }

    public void setStatus(FileStatus status) {
        this.status = status;
    }

    public long getTotalRows() {
        return totalRows;
    }

    public void setTotalRows(long totalRows) {
        this.totalRows = totalRows;
    }

    public long getValidRows() {
        return validRows;
    }

    public void setValidRows(long validRows) {
        this.validRows = validRows;
    }

    public long getErrorRows() {
        return errorRows;
    }

    public void setErrorRows(long errorRows) {
        this.errorRows = errorRows;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }
}
