package com.HireHub.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.nio.file.Path;

@Component
public class ResumeStorageProperties {
    private final Path directory;
    private final long maxFileSize;

    public ResumeStorageProperties(
            @Value("${hirehub.resume.storage-path:${user.home}/hirehub-uploads/resumes}") String directory,
            @Value("${hirehub.resume.max-file-size:5242880}") long maxFileSize) {
        this.directory = Path.of(directory).toAbsolutePath().normalize();
        this.maxFileSize = maxFileSize;
    }

    public Path getDirectory() { return directory; }
    public long getMaxFileSize() { return maxFileSize; }
}
