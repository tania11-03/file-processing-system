package com.tania.fileprocessor;

import com.tania.fileprocessor.batch.CsvRowReader;
import com.tania.fileprocessor.batch.RawRow;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class CsvRowReaderTest {

    @TempDir
    Path dir;

    private Path makeFile() throws Exception {
        Path file = dir.resolve("test.csv");
        Files.writeString(file, "header\nA,1\n\nB,2\nC,3\n");
        return file;
    }

    @Test
    void readsAllRowsAndSkipsHeaderAndBlankLines() throws Exception {
        CsvRowReader reader = new CsvRowReader(makeFile(), 0);
        RawRow first = reader.read();
        assertEquals("A,1", first.line());
        assertEquals(1, first.rowNumber());
        assertEquals("B,2", reader.read().line());
        assertEquals("C,3", reader.read().line());
        assertNull(reader.read());
    }
    @Test
    void resumesAfterCheckpoint() throws Exception {
        // rows are numbered A=1, blank=2, B=3, C=4
        CsvRowReader reader = new CsvRowReader(makeFile(), 3);
        RawRow row = reader.read();
        assertEquals("C,3", row.line());
        assertEquals(4, row.rowNumber());
        assertNull(reader.read());
    }

}