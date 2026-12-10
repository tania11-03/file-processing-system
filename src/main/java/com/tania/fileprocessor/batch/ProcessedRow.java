package com.tania.fileprocessor.batch;

import com.tania.fileprocessor.service.ValidationResult;

public record ProcessedRow(long rowNumber, String line, ValidationResult result) {
}
