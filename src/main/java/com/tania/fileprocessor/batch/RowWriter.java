package com.tania.fileprocessor.batch;

import com.tania.fileprocessor.model.ErrorRecord;
import com.tania.fileprocessor.model.FileUpload;
import com.tania.fileprocessor.model.SalesTransaction;
import com.tania.fileprocessor.repository.ErrorRecordRepository;
import com.tania.fileprocessor.repository.FileUploadRepository;
import com.tania.fileprocessor.repository.SalesTransactionRepository;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RowWriter implements ItemWriter<ProcessedRow> {
private static volatile boolean failOnce=Boolean.getBoolean("failonce");
    private final SalesTransactionRepository salesRepo;
    private final ErrorRecordRepository errorRepo;
    private final FileUploadRepository fileRepo;
    private final Long fileId;

    public RowWriter(SalesTransactionRepository salesRepo,
                     ErrorRecordRepository errorRepo, FileUploadRepository fileRepo,Long fileId) {
        this.salesRepo = salesRepo;
        this.errorRepo = errorRepo;
        this.fileRepo=fileRepo;
        this.fileId = fileId;
    }

    @Override
    public void write(Chunk<? extends ProcessedRow> chunk) {
        long lastRowInChunk = 0;
        for (ProcessedRow row : chunk.getItems()) {
            lastRowInChunk = Math.max(lastRowInChunk, row.rowNumber());
        }
        if (failOnce && lastRowInChunk >= 3000) {
            failOnce = false;
            throw new RuntimeException("Simulated failure for restart test");
        }
        List<SalesTransaction> valid = new ArrayList<>();
        List<ErrorRecord> errors = new ArrayList<>();

        // 1. Collect the transaction IDs of the valid rows in this chunk
        List<String> ids = new ArrayList<>();
        for (ProcessedRow row : chunk.getItems()) {
            if (row.result().isValid()) {
                ids.add(row.result().transaction().getTransactionId());
            }
        }

        // 2. Ask the database which of these IDs already exist (one query per chunk)
        Set<String> seen = new HashSet<>();
        for (SalesTransaction existing : salesRepo.findByTransactionIdIn(ids)) {
            seen.add(existing.getTransactionId());
        }

        // 3. Sort each row into valid or error
        for (ProcessedRow row : chunk.getItems()) {
            if (!row.result().isValid()) {
                errors.add(error(row, row.result().error()));
            } else {
                SalesTransaction t = row.result().transaction();
                if (seen.add(t.getTransactionId())) {
                    valid.add(t);
                } else {
                    errors.add(error(row, "duplicate transactionId " + t.getTransactionId()));
                }
            }
        }

        salesRepo.saveAll(valid);
        errorRepo.saveAll(errors);

        FileUpload f = fileRepo.findById(fileId).orElseThrow();
        f.setLastRow(lastRowInChunk);
        fileRepo.save(f);
    }

    private ErrorRecord error(ProcessedRow row, String reason) {
        ErrorRecord e = new ErrorRecord();
        e.setFileId(fileId);
        e.setRowNumber(row.rowNumber());
        e.setRawRow(row.line());
        e.setReason(reason);
        return e;
    }
}