
package com.securevault.service;

import com.securevault.entity.StoredFile;
import com.securevault.repository.StoredFileRepository;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class FileStorageService {

public StoredFile getOwnedFile(Long id, String ownerEmail) {

    return storedFileRepository.findByIdAndOwnerEmail(id, ownerEmail)
            .orElseThrow(() ->
                    new RuntimeException("File not found or access denied."));
}

public byte[] downloadFile(Long id, String ownerEmail)
        throws IOException {

    StoredFile storedFile = getOwnedFile(id, ownerEmail);

    Path filePath = storageDirectory
            .resolve(storedFile.getStoragePath())
            .normalize();

    if (!filePath.startsWith(storageDirectory) ||
            !Files.isRegularFile(filePath)) {
        throw new IOException("Stored file is missing.");
    }

    byte[] data = Files.readAllBytes(filePath);

    try {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");

        String currentHash = HexFormat.of()
                .formatHex(digest.digest(data));

        if (!currentHash.equals(storedFile.getSha256Hash())) {
            auditLogService.recordActivity(
                    ownerEmail,
                    "FILE INTEGRITY CHECK",
                    "FAILED",
                    "Stored file fingerprint mismatch: "
                            + storedFile.getFileName()
            );

            throw new SecurityException(
                    "File integrity verification failed!"
            );
        }

    } catch (SecurityException e) {
        throw e;
    } catch (Exception e) {
        throw new IllegalStateException(
                "Unable to verify file integrity.", e
        );
    }

    auditLogService.recordActivity(
            ownerEmail,
            "FILE DOWNLOAD",
            "SUCCESS",
            "Encrypted file downloaded: " + storedFile.getFileName()
    );

    return data;
}

public void deleteFile(Long id, String ownerEmail)
        throws IOException {

    StoredFile storedFile = getOwnedFile(id, ownerEmail);

    Path filePath = storageDirectory
            .resolve(storedFile.getStoragePath())
            .normalize();

    if (!filePath.startsWith(storageDirectory)) {
        throw new SecurityException("Invalid storage path.");
    }

    Files.deleteIfExists(filePath);

    storedFileRepository.delete(storedFile);

    auditLogService.recordActivity(
            ownerEmail,
            "FILE DELETE",
            "SUCCESS",
            "Encrypted file deleted: " + storedFile.getFileName()
    );
}

    private final StoredFileRepository storedFileRepository;
    private final AuditLogService auditLogService;

    private final Path storageDirectory =
            Paths.get("securevault-storage").toAbsolutePath().normalize();

    public FileStorageService(
            StoredFileRepository storedFileRepository,
            AuditLogService auditLogService) {

        this.storedFileRepository = storedFileRepository;
        this.auditLogService = auditLogService;
    }

    public StoredFile uploadFile(
            MultipartFile file,
            String ownerEmail) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a file.");
        }

        String originalName = file.getOriginalFilename();

        if (originalName == null ||
                !originalName.toLowerCase().endsWith(".svault")) {
            throw new IllegalArgumentException(
                    "Only SecureVault .svault files are allowed."
            );
        }

        Files.createDirectories(storageDirectory);

        byte[] fileData = file.getBytes();

        String hash;

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            hash = HexFormat.of().formatHex(digest.digest(fileData));
        } catch (Exception e) {
            throw new IllegalStateException("Unable to calculate file hash.", e);
        }

        String storedName = UUID.randomUUID() + ".svault";

        Path destination = storageDirectory.resolve(storedName).normalize();

        if (!destination.startsWith(storageDirectory)) {
            throw new SecurityException("Invalid storage path.");
        }

        Files.write(destination, fileData);

        try {
            StoredFile storedFile = new StoredFile();

            storedFile.setOwnerEmail(ownerEmail);
            storedFile.setFileName(Paths.get(originalName).getFileName().toString());
            storedFile.setStoragePath(storedName);
            storedFile.setFileSize(file.getSize());
            storedFile.setSha256Hash(hash);

            StoredFile savedFile = storedFileRepository.save(storedFile);

            auditLogService.recordActivity(
                    ownerEmail,
                    "FILE UPLOAD",
                    "SUCCESS",
                    "Encrypted file uploaded: " + storedFile.getFileName()
            );

            return savedFile;

        } catch (RuntimeException e) {
            Files.deleteIfExists(destination);
            throw e;
        }
    }
}
