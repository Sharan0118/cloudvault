package com.example.cloudvault.service;

/**
 * AI-style storage insights derived from existing file metadata.
 * No external APIs — intelligent analysis computed in-app.
 */
public class StorageInsights {

    private final boolean hasData;
    private final String mostUploadedType;
    private final String mostUploadedTypeIcon;
    private final long mostUploadedTypeCount;
    private final String largestFileName;
    private final String largestFileSize;
    private final String averageFileSize;
    private final long duplicatesSaved;
    private final int storageEfficiencyPercent;
    private final String aiSummary;

    public StorageInsights(boolean hasData, String mostUploadedType, String mostUploadedTypeIcon,
                           long mostUploadedTypeCount, String largestFileName, String largestFileSize,
                           String averageFileSize, long duplicatesSaved, int storageEfficiencyPercent,
                           String aiSummary) {
        this.hasData = hasData;
        this.mostUploadedType = mostUploadedType;
        this.mostUploadedTypeIcon = mostUploadedTypeIcon;
        this.mostUploadedTypeCount = mostUploadedTypeCount;
        this.largestFileName = largestFileName;
        this.largestFileSize = largestFileSize;
        this.averageFileSize = averageFileSize;
        this.duplicatesSaved = duplicatesSaved;
        this.storageEfficiencyPercent = storageEfficiencyPercent;
        this.aiSummary = aiSummary;
    }

    public static StorageInsights empty() {
        return new StorageInsights(false, "—", "📊", 0, "—", "0 B", "0 B",
                0, 0, "Upload files to unlock AI-powered storage insights.");
    }

    public boolean isHasData() { return hasData; }
    public String getMostUploadedType() { return mostUploadedType; }
    public String getMostUploadedTypeIcon() { return mostUploadedTypeIcon; }
    public long getMostUploadedTypeCount() { return mostUploadedTypeCount; }
    public String getLargestFileName() { return largestFileName; }
    public String getLargestFileSize() { return largestFileSize; }
    public String getAverageFileSize() { return averageFileSize; }
    public long getDuplicatesSaved() { return duplicatesSaved; }
    public int getStorageEfficiencyPercent() { return storageEfficiencyPercent; }
    public String getAiSummary() { return aiSummary; }
}
