package com.util;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;

public class RequestLogger {
    private static final Path LOG_FILE = Path.of("logs", "api.log");

    private RequestLogger() {
    }

    public static synchronized void log(String method, String path, int status) {
        try {
            Files.createDirectories(LOG_FILE.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(LOG_FILE,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
                writer.write(LocalDateTime.now() + " " + method + " " + path + " " + status);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Could not write request log: " + e.getMessage());
        }
    }
}
