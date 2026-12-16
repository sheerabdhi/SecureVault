
package com.securevault.repository;

import com.securevault.entity.StoredFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StoredFileRepository
        extends JpaRepository<StoredFile, Long> {

    List<StoredFile> findByOwnerEmailOrderByUploadedAtDesc(
            String ownerEmail
    );

    Optional<StoredFile> findByIdAndOwnerEmail(
            Long id,
            String ownerEmail
    );
}
