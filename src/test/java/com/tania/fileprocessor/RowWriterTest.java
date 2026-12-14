package com.tania.fileprocessor;

import com.tania.fileprocessor.batch.ProcessedRow;
import com.tania.fileprocessor.batch.RowWriter;
import com.tania.fileprocessor.model.ErrorRecord;
import com.tania.fileprocessor.model.FileUpload;
import com.tania.fileprocessor.model.SalesTransaction;
import com.tania.fileprocessor.repository.ErrorRecordRepository;
import com.tania.fileprocessor.repository.FileUploadRepository;
import com.tania.fileprocessor.repository.SalesTransactionRepository;
import com.tania.fileprocessor.service.RowValidator;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.batch.infrastructure.item.Chunk;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RowWriterTest {

    private final RowValidator validator = new RowValidator();

    private ProcessedRow row(long n, String line) {
        return new ProcessedRow(n, line, validator.validate(line, 1L));
    }

    @Test
    @SuppressWarnings("unchecked")
    void savesValidRowsAndLogsInvalidAndDuplicateRows() {
        SalesTransactionRepository salesRepo = mock(SalesTransactionRepository.class);
        ErrorRecordRepository errorRepo = mock(ErrorRecordRepository.class);
        FileUploadRepository fileRepo = mock(FileUploadRepository.class);

        // T9 already exists in the database
        SalesTransaction existing = new SalesTransaction();
        existing.setTransactionId("T9");
        when(salesRepo.findByTransactionIdIn(any())).thenReturn(List.of(existing));
        when(fileRepo.findById(1L)).thenReturn(Optional.of(new FileUpload()));

        RowWriter writer = new RowWriter(salesRepo, errorRepo, fileRepo, 1L);

        Chunk<ProcessedRow> chunk = new Chunk<>(List.of(
                row(1, "T1,Asha,Keyboard,2,799.00,2026-11-01"),   // valid
                row(2, "T2,,Mouse,1,399.50,2026-11-02"),           // missing customer
                row(3, "T1,Asha,Keyboard,2,799.00,2026-11-01"),   // repeat inside the file
                row(4, "T9,Ravi,Cable,1,150.00,2026-11-04")));     // already in the database

        writer.write(chunk);

        ArgumentCaptor<List<SalesTransaction>> saved = ArgumentCaptor.forClass(List.class);
        verify(salesRepo).saveAll(saved.capture());
        assertEquals(1, saved.getValue().size());
        assertEquals("T1", saved.getValue().get(0).getTransactionId());

        ArgumentCaptor<List<ErrorRecord>> errors = ArgumentCaptor.forClass(List.class);
        verify(errorRepo).saveAll(errors.capture());
        assertEquals(3, errors.getValue().size());
        assertEquals("customerName is missing", errors.getValue().get(0).getReason());
        assertEquals("duplicate transactionId T1", errors.getValue().get(1).getReason());
        assertEquals("duplicate transactionId T9", errors.getValue().get(2).getReason());
    }
}