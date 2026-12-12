package com.koda.kodadesk.storage.health;

import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

import com.koda.kodadesk.storage.config.FileStorageProperties;

@Component("fileStorage")
public class FileStorageHealthIndicator implements HealthIndicator {
    private final Path rootDirectory;

    public FileStorageHealthIndicator(FileStorageProperties properties) {
        this.rootDirectory = Path.of(properties.rootDirectory()).toAbsolutePath().normalize();
    }

    @Override
    public Health health() {
        try {
            if (!Files.isDirectory(rootDirectory)) {
                return Health.down().withDetail("reason", "Storage directory unavailable").build();
            }

            boolean readable = Files.isReadable(rootDirectory);

            boolean writable = Files.isWritable(rootDirectory);

            if (!readable || !writable) {
                return Health.down()
                        .withDetail("readable", readable)
                        .withDetail("writable", writable)
                        .build();
            }

            return Health.up()
                    .withDetail("readable", readable)
                    .withDetail("writable", writable)
                    .build();
        } catch (SecurityException e) {
            return Health.down()
                    .withDetail("reason", "Storage access denied")
                    .build();
        }

    }

}