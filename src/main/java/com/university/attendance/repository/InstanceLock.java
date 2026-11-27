package com.university.attendance.repository;

import com.university.attendance.exception.StorageException;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/** Enforces exactly one application instance per data directory. */
@Component
public class InstanceLock {
    private final Path lockFile;
    private FileChannel channel;
    private FileLock lock;

    public InstanceLock(@Value("${DATA_DIR:./data}") String dataDirectory) {
        this.lockFile = Path.of(dataDirectory).resolve(".instance.lock");
    }

    /** Acquires the exclusive lock during startup. */
    @PostConstruct
    public void acquire() {
        try {
            Files.createDirectories(lockFile.getParent());
            channel = FileChannel.open(lockFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
            lock = channel.tryLock();
            if (lock == null) {
                throw new StorageException("Another instance is already using DATA_DIR. "
                        + "This application must run as exactly one instance.");
            }
        } catch (IOException ex) {
            throw new StorageException("Unable to acquire the instance lock.", ex);
        }
    }

    /** Releases the lock during shutdown. */
    @PreDestroy
    public void release() {
        try {
            if (lock != null) {
                lock.release();
            }
            if (channel != null) {
                channel.close();
            }
        } catch (IOException ignored) {
            // Shutdown cleanup is best effort.
        }
    }
}
