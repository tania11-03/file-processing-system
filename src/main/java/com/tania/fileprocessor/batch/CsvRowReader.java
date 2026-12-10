package com.tania.fileprocessor.batch;

import org.springframework.batch.infrastructure.item.ItemReader;

import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class CsvRowReader implements ItemReader<RawRow> {

    private final Path path;
    private BufferedReader reader;
    private long rowNumber = 0;

    public CsvRowReader(Path path) {
        this.path = path;
    }

    @Override
    public RawRow read() throws Exception {
        if (reader == null) {
            reader = Files.newBufferedReader(path, StandardCharsets.UTF_8);
            reader.readLine(); // skip the header line
        }
        String line;
        while ((line = reader.readLine()) != null) {
            rowNumber++;
            if (!line.isBlank()) {
                return new RawRow(rowNumber, line);
            }
        }
        reader.close();
        return null; // null tells Spring Batch the file has ended
    }
}
