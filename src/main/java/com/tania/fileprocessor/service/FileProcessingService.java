package com.tania.fileprocessor.service;

import com.tania.fileprocessor.batch.*;
import com.tania.fileprocessor.model.FileStatus;
import com.tania.fileprocessor.model.FileUpload;
import com.tania.fileprocessor.repository.*;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;

import java.nio.file.Paths;

@Service
public class FileProcessingService {

    private final JobRepository jobRepository;
    private final JobOperator jobOperator;
    private final PlatformTransactionManager transactionManager;
    private final RowValidator validator;
    private final FileUploadRepository fileRepo;
    private final SalesTransactionRepository salesRepo;
    private final ErrorRecordRepository errorRepo;

    public FileProcessingService(JobRepository jobRepository, JobOperator jobOperator,
                                 PlatformTransactionManager transactionManager,
                                 RowValidator validator, FileUploadRepository fileRepo,
                                 SalesTransactionRepository salesRepo,
                                 ErrorRecordRepository errorRepo) {
        this.jobRepository = jobRepository;
        this.jobOperator = jobOperator;
        this.transactionManager = transactionManager;
        this.validator = validator;
        this.fileRepo = fileRepo;
        this.salesRepo = salesRepo;
        this.errorRepo = errorRepo;
    }
    @Async
    public void processAsync(Long fileId) {
        FileUpload upload = fileRepo.findById(fileId).orElseThrow();
        long startAfter = upload.getLastRow();
        upload.setStatus(FileStatus.PROCESSING);
        fileRepo.save(upload);

        boolean ok = false;
        try {
            Step step = new StepBuilder("processFile-" + fileId, jobRepository)
                    .<RawRow, ProcessedRow>chunk(1000)
                    .transactionManager(transactionManager)
                    .reader(new CsvRowReader(Paths.get("uploads", fileId + ".csv"), startAfter))
                    .processor(new RowProcessor(validator, fileId))
                    .writer(new RowWriter(salesRepo, errorRepo, fileRepo, fileId))
                    .build();

            Job job = new JobBuilder("fileJob-" + fileId, jobRepository)
                    .start(step)
                    .build();

            JobParameters params = new JobParametersBuilder()
                    .addLong("fileId", fileId)
                    .addLong("attempt", System.currentTimeMillis())
                    .toJobParameters();

            JobExecution execution = jobOperator.start(job, params);
            ok = execution.getStatus() == BatchStatus.COMPLETED;
        } catch (Exception e) {
            ok = false;
        }

        FileUpload fresh = fileRepo.findById(fileId).orElseThrow();
        long valid = salesRepo.countByFileId(fileId);
        long errors = errorRepo.countByFileId(fileId);
        fresh.setValidRows(valid);
        fresh.setErrorRows(errors);
        fresh.setTotalRows(valid + errors);
        fresh.setStatus(ok ? FileStatus.COMPLETED : FileStatus.FAILED);
        fileRepo.save(fresh);
    }

}
