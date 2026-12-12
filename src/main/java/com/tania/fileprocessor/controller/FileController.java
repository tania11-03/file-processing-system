
    package com.tania.fileprocessor.controller;

import com.tania.fileprocessor.model.FileStatus;
import com.tania.fileprocessor.model.FileUpload;
import com.tania.fileprocessor.repository.FileUploadRepository;
import com.tania.fileprocessor.service.FileProcessingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

    @RestController
    @RequestMapping("/files")
    public class FileController {

        private static final String EXPECTED_HEADER =
                "transactionId,customerName,productName,quantity,unitPrice,transactionDate";

        private final FileUploadRepository repository;
        private final FileProcessingService processingService;

        public FileController(FileUploadRepository repository,FileProcessingService processingService) {
            this.repository = repository;
            this.processingService=processingService;
        }

        @PostMapping
        public ResponseEntity<?> upload(@RequestParam("file") MultipartFile file) throws Exception {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("File is empty");
            }
            String name = file.getOriginalFilename();
            if (name == null || !name.toLowerCase().endsWith(".csv")) {
                return ResponseEntity.badRequest().body("Only .csv files are allowed");
            }

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
                String header = reader.readLine();
                if (header == null || !header.trim().equals(EXPECTED_HEADER)) {
                    return ResponseEntity.badRequest().body("Invalid header. Expected: " + EXPECTED_HEADER);
                }
            }

            Path dir = Paths.get("uploads");
            Files.createDirectories(dir);

            FileUpload upload = new FileUpload();
            upload.setFileName(name);
            upload = repository.save(upload);

            Path target = dir.resolve(upload.getId() + ".csv");
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
processingService.processAsync(upload.getId());
            return ResponseEntity.ok(upload);
        }

        @GetMapping("/{id}")
        public ResponseEntity<?> status(@PathVariable Long id) {
            return repository.findById(id)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        }
        @PostMapping("/{id}/restart")
        public ResponseEntity<?> restart(@PathVariable Long id) {
            return repository.findById(id).<ResponseEntity<?>>map(f -> {
                if (f.getStatus() != FileStatus.FAILED) {
                    return ResponseEntity.badRequest().body("Only FAILED files can be restarted");
                }
                processingService.processAsync(id);
                return ResponseEntity.ok("Restart started from row " + (f.getLastRow() + 1));
            }).orElse(ResponseEntity.notFound().build());
        }
    }

