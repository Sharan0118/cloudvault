package com.example.cloudvault.service;

import com.example.cloudvault.entity.ActivityAction;
import com.example.cloudvault.entity.FileCategory;
import com.example.cloudvault.entity.FileData;
import com.example.cloudvault.entity.Permission;
import com.example.cloudvault.repository.FileRepository;
import com.example.cloudvault.util.FileClassifier;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class FileService {

    private final FileRepository fileRepository;
    private final ActivityLogService activityLogService;

    @Value("${cloudvault.upload-dir:uploads}")
    private String uploadDir;

    public FileService(FileRepository fileRepository, ActivityLogService activityLogService) {
        this.fileRepository = fileRepository;
        this.activityLogService = activityLogService;
    }

    @PostConstruct
    public void init() throws IOException {
        Path path = Paths.get(uploadDir);
        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }
    }

    public List<FileData> getAllFiles() {
        return fileRepository.findAllByOrderByUploadedAtDesc();
    }

    /**
     * Search, filter by category, and sort files.
     * sort: date-desc | date-asc | size-desc | size-asc
     */
    public List<FileData> searchFiles(String search, String category, String sort) {
        List<FileData> files = new ArrayList<>(fileRepository.findAll());

        if (search != null && !search.isBlank()) {
            String q = search.trim().toLowerCase();
            files = files.stream()
                    .filter(f -> f.getFileName().toLowerCase().contains(q))
                    .collect(Collectors.toList());
        }

        if (category != null && !category.isBlank() && !"all".equalsIgnoreCase(category)) {
            try {
                FileCategory cat = FileCategory.valueOf(category.toUpperCase());
                files = files.stream()
                        .filter(f -> f.getCategory() == cat)
                        .collect(Collectors.toList());
            } catch (IllegalArgumentException ignored) {
                // legacy MIME filter fallback
                String type = category.toLowerCase();
                files = files.stream()
                        .filter(f -> f.getFileType() != null && f.getFileType().toLowerCase().contains(type))
                        .collect(Collectors.toList());
            }
        }

        Comparator<FileData> comparator = switch (sort != null ? sort : "date-desc") {
            case "date-asc" -> Comparator.comparing(FileData::getUploadedAt,
                    Comparator.nullsLast(Comparator.naturalOrder()));
            case "size-desc" -> Comparator.comparing(FileData::getFileSize,
                    Comparator.nullsLast(Comparator.reverseOrder()));
            case "size-asc" -> Comparator.comparing(FileData::getFileSize,
                    Comparator.nullsLast(Comparator.naturalOrder()));
            default -> Comparator.comparing(FileData::getUploadedAt,
                    Comparator.nullsLast(Comparator.reverseOrder()));
        };
        files.sort(comparator);
        return files;
    }

    public Optional<FileData> getById(Long id) {
        return fileRepository.findById(id);
    }

    public Optional<FileData> getByShareCode(String shareCode) {
        return fileRepository.findByShareCode(shareCode);
    }

    public FileData uploadFile(MultipartFile file) throws IOException {
        String originalName = sanitizeFileName(file.getOriginalFilename());
        byte[] fileBytes = file.getBytes();
        String fileHash = computeSha256(fileBytes);

        boolean deduplicated = false;
        String storedPath;

        Optional<FileData> existingByHash = fileRepository.findFirstByFileHash(fileHash);
        if (existingByHash.isPresent()) {
            storedPath = existingByHash.get().getFilePath();
            deduplicated = true;
        } else {
            String uniqueName = UUID.randomUUID() + "_" + originalName;
            Path targetPath = Paths.get(uploadDir).resolve(uniqueName);
            Files.write(targetPath, fileBytes);
            storedPath = targetPath.toString();
        }

        int versionNo = 1;
        Optional<FileData> latest = fileRepository.findTopByFileNameOrderByVersionNoDesc(originalName);
        if (latest.isPresent()) {
            versionNo = latest.get().getVersionNo() + 1;
        }

        String mimeType = file.getContentType() != null ? file.getContentType() : guessType(originalName);

        FileData fileData = new FileData();
        fileData.setFileName(originalName);
        fileData.setFileType(mimeType);
        fileData.setFileSize(file.getSize());
        fileData.setFilePath(storedPath);
        fileData.setVersionNo(versionNo);
        fileData.setUploadedAt(LocalDateTime.now());
        fileData.setShareCode(generateShareCode());
        fileData.setPermission(Permission.OWNER);
        fileData.setFileHash(fileHash);
        fileData.setDeduplicated(deduplicated);
        fileData.setCategory(FileClassifier.classify(originalName, mimeType));
        fileData.setDownloadCount(0);

        FileData saved = fileRepository.save(fileData);

        String detail = deduplicated
                ? "v" + versionNo + " · " + saved.getCategory().getLabel() + " · deduplicated"
                : "v" + versionNo + " · " + saved.getCategory().getLabel();
        activityLogService.log(ActivityAction.UPLOAD, saved.getId(), originalName, detail);

        return saved;
    }

    public Resource loadAsResource(FileData fileData) throws IOException {
        Path path = Paths.get(fileData.getFilePath());
        Resource resource = new UrlResource(path.toUri());
        if (!resource.exists() || !resource.isReadable()) {
            throw new IOException("File not found on disk: " + fileData.getFileName());
        }
        return resource;
    }

    public String readTextContent(FileData fileData) throws IOException {
        Path path = Paths.get(fileData.getFilePath());
        long size = Files.size(path);
        if (size > 512_000) {
            return Files.readString(path, StandardCharsets.UTF_8).substring(0, 512_000)
                    + "\n\n… [truncated – file too large for full preview]";
        }
        return Files.readString(path, StandardCharsets.UTF_8);
    }

    public void deleteFile(Long id) throws IOException {
        FileData fileData = fileRepository.findById(id)
                .orElseThrow(() -> new IOException("File not found: " + id));

        String filePath = fileData.getFilePath();
        String name = fileData.getFileName();
        int version = fileData.getVersionNo();

        fileRepository.delete(fileData);

        if (fileRepository.countByFilePath(filePath) == 0) {
            Files.deleteIfExists(Paths.get(filePath));
        }

        activityLogService.log(ActivityAction.DELETE, id, name, "Deleted v" + version);
    }

    public void recordDownload(FileData fileData) {
        fileData.setDownloadCount(fileData.getDownloadCount() + 1);
        fileRepository.save(fileData);
        activityLogService.log(ActivityAction.DOWNLOAD, fileData.getId(),
                fileData.getFileName(), "Download #" + fileData.getDownloadCount());
    }

    public void logShareAccess(FileData fileData) {
        activityLogService.log(ActivityAction.SHARE_ACCESS, fileData.getId(),
                fileData.getFileName(), "Share link opened");
    }

    public void logPreview(FileData fileData) {
        activityLogService.log(ActivityAction.PREVIEW, fileData.getId(),
                fileData.getFileName(), "Previewed v" + fileData.getVersionNo());
    }

    public StorageAnalytics getStorageAnalytics() {
        List<FileData> all = fileRepository.findAll();
        long totalFiles = all.size();
        long logical = fileRepository.sumLogicalStorage();

        Map<String, Long> pathToSize = new HashMap<>();
        for (FileData f : all) {
            pathToSize.putIfAbsent(f.getFilePath(), f.getFileSize() != null ? f.getFileSize() : 0L);
        }
        long physical = pathToSize.values().stream().mapToLong(Long::longValue).sum();
        long saved = Math.max(0, logical - physical);
        long duplicatesAvoided = fileRepository.countByDeduplicatedTrue();
        long sharedFiles = fileRepository.countByShareCodeIsNotNull();
        long totalDownloads = fileRepository.sumDownloadCounts();

        int efficiency = 0;
        if (logical > 0) {
            efficiency = (int) Math.round((saved * 100.0) / logical);
        }

        return new StorageAnalytics(totalFiles, logical, physical, saved,
                duplicatesAvoided, sharedFiles, totalDownloads, efficiency);
    }

    /**
     * AI-powered storage insights — rule-based analysis of existing metadata.
     * Computes patterns: top category, largest file, averages, dedup savings.
     */
    public StorageInsights getStorageInsights() {
        List<FileData> all = fileRepository.findAll();
        if (all.isEmpty()) {
            return StorageInsights.empty();
        }

        // Most uploaded file type (by smart category)
        Map<FileCategory, Long> categoryCounts = new EnumMap<>(FileCategory.class);
        for (FileData f : all) {
            FileCategory cat = f.getCategory();
            categoryCounts.merge(cat, 1L, Long::sum);
        }
        Map.Entry<FileCategory, Long> topCategory = categoryCounts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElse(Map.entry(FileCategory.OTHER, 0L));

        // Largest file
        FileData largest = all.stream()
                .max(Comparator.comparing(f -> f.getFileSize() != null ? f.getFileSize() : 0L))
                .orElse(all.get(0));

        // Average file size
        long totalSize = all.stream()
                .mapToLong(f -> f.getFileSize() != null ? f.getFileSize() : 0L)
                .sum();
        long avgBytes = totalSize / all.size();

        long duplicatesSaved = fileRepository.countByDeduplicatedTrue();
        long logical = fileRepository.sumLogicalStorage();
        Map<String, Long> pathToSize = new HashMap<>();
        for (FileData f : all) {
            pathToSize.putIfAbsent(f.getFilePath(), f.getFileSize() != null ? f.getFileSize() : 0L);
        }
        long physical = pathToSize.values().stream().mapToLong(Long::longValue).sum();
        long savedBytes = Math.max(0, logical - physical);
        int efficiency = logical > 0 ? (int) Math.round((savedBytes * 100.0) / logical) : 0;

        String summary = buildAiSummary(topCategory.getKey(), topCategory.getValue(),
                largest, avgBytes, duplicatesSaved, efficiency, all.size());

        return new StorageInsights(
                true,
                topCategory.getKey().getLabel(),
                topCategory.getKey().getIcon(),
                topCategory.getValue(),
                largest.getFileName(),
                largest.getFormattedSize(),
                formatBytes(avgBytes),
                duplicatesSaved,
                efficiency,
                summary
        );
    }

    private String buildAiSummary(FileCategory topCat, long topCount, FileData largest,
                                  long avgBytes, long duplicatesSaved, int efficiency, int totalFiles) {
        StringBuilder sb = new StringBuilder();
        sb.append("Analysis: ").append(topCat.getLabel())
                .append(" dominate your vault (").append(topCount).append(" of ").append(totalFiles).append(" files). ");
        sb.append("Largest asset is \"").append(largest.getFileName()).append("\" at ")
                .append(largest.getFormattedSize()).append(". ");
        sb.append("Average upload size is ").append(formatBytes(avgBytes)).append(". ");
        if (duplicatesSaved > 0) {
            sb.append("Deduplication prevented ").append(duplicatesSaved)
                    .append(" duplicate").append(duplicatesSaved == 1 ? "" : "s")
                    .append(", achieving ").append(efficiency).append("% storage efficiency.");
        } else {
            sb.append("Upload identical files to activate deduplication savings.");
        }
        return sb.toString();
    }

    private static String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        if (bytes < 1024L * 1024 * 1024) return String.format("%.1f MB", bytes / (1024.0 * 1024));
        return String.format("%.1f GB", bytes / (1024.0 * 1024 * 1024));
    }

    private String computeSha256(byte[] data) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(data));
        } catch (NoSuchAlgorithmException e) {
            throw new IOException("SHA-256 unavailable", e);
        }
    }

    private String generateShareCode() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }

    private String sanitizeFileName(String name) {
        if (name == null || name.isBlank()) return "unnamed_file";
        return Paths.get(name).getFileName().toString();
    }

    private String guessType(String fileName) {
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".pdf")) return "application/pdf";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".gif")) return "image/gif";
        if (lower.endsWith(".webp")) return "image/webp";
        if (lower.endsWith(".txt")) return "text/plain";
        if (lower.endsWith(".doc")) return "application/msword";
        if (lower.endsWith(".docx")) return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        if (lower.endsWith(".zip")) return "application/zip";
        if (lower.endsWith(".mp4")) return "video/mp4";
        return "application/octet-stream";
    }
}
