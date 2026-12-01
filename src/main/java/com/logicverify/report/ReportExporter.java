
package com.logicverify.report;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ReportExporter {

    public void export(
            Path filePath,
            String content) throws IOException {

        if (filePath == null) {

            throw new IllegalArgumentException(
                "File path cannot be null"
            );
        }

        if (content == null || content.isBlank()) {

            throw new IllegalArgumentException(
                "Report content cannot be empty"
            );
        }

        Files.writeString(
            filePath,
            content,
            StandardCharsets.UTF_8
        );
    }
}
