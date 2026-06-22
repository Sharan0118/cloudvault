package com.example.cloudvault.repository;

import com.example.cloudvault.entity.FileData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FileRepository extends JpaRepository<FileData, Long> {

    Optional<FileData> findTopByFileNameOrderByVersionNoDesc(String fileName);

    Optional<FileData> findByShareCode(String shareCode);

    Optional<FileData> findFirstByFileHash(String fileHash);

    long countByFilePath(String filePath);

    List<FileData> findAllByOrderByUploadedAtDesc();

    List<FileData> findByFileNameContainingIgnoreCaseOrderByUploadedAtDesc(String fileName);

    List<FileData> findByFileTypeContainingOrderByUploadedAtDesc(String fileType);

    List<FileData> findByFileNameContainingIgnoreCaseAndFileTypeContainingOrderByUploadedAtDesc(
            String fileName, String fileType);

    @Query("SELECT COALESCE(SUM(f.fileSize), 0) FROM FileData f")
    long sumLogicalStorage();

    @Query("SELECT COALESCE(SUM(f.downloadCount), 0) FROM FileData f")
    long sumDownloadCounts();

    long countByDeduplicatedTrue();

    long countByShareCodeIsNotNull();
}
