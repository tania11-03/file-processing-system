package com.tania.fileprocessor.batch;

import com.tania.fileprocessor.model.ErrorRecord;
import com.tania.fileprocessor.model.SalesTransaction;
import com.tania.fileprocessor.repository.ErrorRecordRepository;
import com.tania.fileprocessor.repository.SalesTransactionRepository;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;

import java.util.ArrayList;
import java.util.List;

public class RowWriter implements ItemWriter<ProcessedRow> {

    private final SalesTransactionRepository salesRepo;
    private final ErrorRecordRepository errorRepo;
    private final Long fileId;

    public RowWriter(SalesTransactionRepository salesRepo,
                     ErrorRecordRepository errorRepo, Long fileId) {
        this.salesRepo = salesRepo;
        this.errorRepo = errorRepo;
        this.fileId = fileId;
    }

    @Override
    public void write(Chunk<? extends ProcessedRow> chunk) {
        List<SalesTransaction> valid = new ArrayList<>();
        List<ErrorRecord> errors = new ArrayList<>();

        for (ProcessedRow row : chunk.getItems()) {
            if (row.result().isValid()) {
                valid.add(row.result().transaction());
            } else {
                ErrorRecord e = new ErrorRecord();
                e.setFileId(fileId);
                e.setRowNumber(row.rowNumber());
                e.setRawRow(row.line());
                e.setReason(row.result().error());
                errors.add(e);
            }
        }
        salesRepo.saveAll(valid);
        errorRepo.saveAll(errors);
    }
}