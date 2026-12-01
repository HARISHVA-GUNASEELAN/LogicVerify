
package com.logicverify.report;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ReportExporterTest {

    @TempDir
    Path tempDirectory;

    private final ReportExporter exporter =
        new ReportExporter();

    @Test
    void shouldExportTextFile() throws IOException {

        Path file =
            tempDirectory.resolve("report.txt");

        String content =
            "LogicVerify Test Report";

        exporter.export(file, content);

        assertTrue(Files.exists(file));

        assertEquals(
            content,
            Files.readString(file)
        );
    }

    @Test
    void shouldExportCsvFile() throws IOException {

        Path file =
            tempDirectory.resolve("report.csv");

        String content =
            "Input,Output\n1,0\n";

        exporter.export(file, content);

        assertEquals(
            content,
            Files.readString(file)
        );
    }

    @Test
    void shouldOverwriteExistingFile()
            throws IOException {

        Path file =
            tempDirectory.resolve("report.txt");

        exporter.export(file, "Old report");

        exporter.export(file, "New report");

        assertEquals(
            "New report",
            Files.readString(file)
        );
    }

    @Test
    void shouldRejectEmptyContent() {

        Path file =
            tempDirectory.resolve("report.txt");

        assertThrows(
            IllegalArgumentException.class,
            () -> exporter.export(file, "")
        );
    }

    @Test
    void shouldRejectNullPath() {

        assertThrows(
            IllegalArgumentException.class,
            () -> exporter.export(
                null,
                "Test report"
            )
        );
    }

    @Test
    void shouldRejectNullContent() {

        Path file =
            tempDirectory.resolve("report.txt");

        assertThrows(
            IllegalArgumentException.class,
            () -> exporter.export(file, null)
        );
    }
}
