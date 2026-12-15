
    package com.tania.fileprocessor.controller;

import com.tania.fileprocessor.model.FileStatus;
import com.tania.fileprocessor.model.FileUpload;
import com.tania.fileprocessor.repository.FileUploadRepository;
import com.tania.fileprocessor.service.FileProcessingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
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
    @Tag(name = "2. File Processing", description = "Upload CSV files and track batch processing results")
    public class FileController {



        private static final String EXPECTED_HEADER =
                "transactionId,customerName,productName,quantity,unitPrice,transactionDate";

        private final FileUploadRepository repository;
        private final FileProcessingService processingService;

        public FileController(FileUploadRepository repository,FileProcessingService processingService) {
            this.repository = repository;
            this.processingService=processingService;
        }
        @Operation(
                summary = "Upload a CSV file",
                description = "Uploads a CSV file of sales transactions, validates each row, saves valid rows to MySQL, and logs any row errors."
        )
        @ApiResponses(value = {
                @ApiResponse(responseCode = "200", description = "File processed successfully"),
                @ApiResponse(responseCode = "400", description = "Invalid or empty CSV file"),
                @ApiResponse(responseCode = "500", description = "Server error while processing the file")
        })

        @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
        public ResponseEntity<?> upload(@Parameter(description = "Select the .csv file to upload", required = true)
                                                @RequestPart("file") MultipartFile file) throws Exception {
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
        @Operation(
                summary = "Get file processing details",
                description = "Fetch the status and summary of an uploaded file by its ID."
        )

        @GetMapping("/{id}")
        public ResponseEntity<?> status(@Parameter(description = "ID of the uploaded file", example = "1")
                                                @PathVariable Long id) {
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

