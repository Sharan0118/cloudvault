package com.example.cloudvault.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * File metadata stored in MySQL.
 * Physical bytes live in the uploads/ folder; deduplication reuses filePath.
 */
@Entity
@Table(name = "file_data")
public class FileData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fileName;

    private String fileType;

    private Long fileSize;

    @Column(nullable = false)
    private String filePath;

    @Column(nullable = false)
    private Integer versionNo = 1;

    private LocalDateTime uploadedAt;

    @Column(unique = true)
    private String shareCode;

    @Enumerated(EnumType.STRING)
    private Permission permission = Permission.OWNER;

    @Column(nullable = false)
    private String fileHash;

    /** True when physical storage was reused via SHA-256 deduplication */
    private boolean deduplicated = false;

    /** Smart classification: IMAGE, DOCUMENT, ARCHIVE, VIDEO, OTHER */
    @Enumerated(EnumType.STRING)
    private FileCategory category = FileCategory.OTHER;

    /** Per-file download counter */
    @Column(nullable = false)
    private int downloadCount = 0;

    public FileData() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }

    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public Integer getVersionNo() { return versionNo; }
    public void setVersionNo(Integer versionNo) { this.versionNo = versionNo; }

    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }

    public String getShareCode() { return shareCode; }
    public void setShareCode(String shareCode) { this.shareCode = shareCode; }

    public Permission getPermission() { return permission; }
    public void setPermission(Permission permission) { this.permission = permission; }

    public String getFileHash() { return fileHash; }
    public void setFileHash(String fileHash) { this.fileHash = fileHash; }

    public boolean isDeduplicated() { return deduplicated; }
    public void setDeduplicated(boolean deduplicated) { this.deduplicated = deduplicated; }

    public FileCategory getCategory() {
        return category != null ? category : FileCategory.OTHER;
    }
    public void setCategory(FileCategory category) { this.category = category; }

    public int getDownloadCount() { return downloadCount; }
    public void setDownloadCount(int downloadCount) { this.downloadCount = downloadCount; }

    /** First 8 characters of SHA-256 hash for UI display */
    @Transient
    public String getShortHash() {
        if (fileHash == null || fileHash.length() < 8) return fileHash;
        return fileHash.substring(0, 8) + "…";
    }

    @Transient
    public String getFormattedSize() {
        if (fileSize == null) return "0 B";
        if (fileSize < 1024) return fileSize + " B";
        if (fileSize < 1024 * 1024) return String.format("%.1f KB", fileSize / 1024.0);
        if (fileSize < 1024 * 1024 * 1024) return String.format("%.1f MB", fileSize / (1024.0 * 1024));
        return String.format("%.1f GB", fileSize / (1024.0 * 1024 * 1024));
    }

    @Transient
    public boolean isImagePreviewable() {
        if (fileType == null) return false;
        return fileType.startsWith("image/");
    }

    @Transient
    public boolean isTextPreviewable() {
        if (fileType == null) return false;
        return fileType.startsWith("text/") || fileName.toLowerCase().endsWith(".txt");
    }

    @Transient
    public boolean isPdfPreviewable() {
        return fileType != null && fileType.contains("pdf");
    }
}
