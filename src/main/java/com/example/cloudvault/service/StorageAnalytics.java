package com.example.cloudvault.service;

/** Dashboard analytics and storage health metrics. */
public class StorageAnalytics {

    private long totalFiles;
    private long logicalStorageBytes;
    private long physicalStorageBytes;
    private long storageSavedBytes;
    private long duplicatesAvoided;
    private long sharedFiles;
    private long totalDownloads;
    private int deduplicationEfficiencyPercent;

    public StorageAnalytics(long totalFiles, long logicalStorageBytes,
                            long physicalStorageBytes, long storageSavedBytes,
                            long duplicatesAvoided, long sharedFiles,
                            long totalDownloads, int deduplicationEfficiencyPercent) {
        this.totalFiles = totalFiles;
        this.logicalStorageBytes = logicalStorageBytes;
        this.physicalStorageBytes = physicalStorageBytes;
        this.storageSavedBytes = storageSavedBytes;
        this.duplicatesAvoided = duplicatesAvoided;
        this.sharedFiles = sharedFiles;
        this.totalDownloads = totalDownloads;
        this.deduplicationEfficiencyPercent = deduplicationEfficiencyPercent;
    }

    public long getTotalFiles() { return totalFiles; }
    public long getLogicalStorageBytes() { return logicalStorageBytes; }
    public long getPhysicalStorageBytes() { return physicalStorageBytes; }
    public long getStorageSavedBytes() { return storageSavedBytes; }
    public long getDuplicatesAvoided() { return duplicatesAvoided; }
    public long getSharedFiles() { return sharedFiles; }
    public long getTotalDownloads() { return totalDownloads; }
    public int getDeduplicationEfficiencyPercent() { return deduplicationEfficiencyPercent; }

    public String getFormattedLogical() { return formatBytes(logicalStorageBytes); }
    public String getFormattedPhysical() { return formatBytes(physicalStorageBytes); }
    public String getFormattedSaved() { return formatBytes(storageSavedBytes); }

    /** Physical storage as % of logical (for progress bar) */
    public int getPhysicalPercent() {
        if (logicalStorageBytes == 0) return 0;
        return (int) Math.min(100, (physicalStorageBytes * 100) / logicalStorageBytes);
    }

    /** Saved storage as % of logical */
    public int getSavedPercent() {
        if (logicalStorageBytes == 0) return 0;
        return (int) Math.min(100, (storageSavedBytes * 100) / logicalStorageBytes);
    }

    private static String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        if (bytes < 1024L * 1024 * 1024) return String.format("%.1f MB", bytes / (1024.0 * 1024));
        return String.format("%.1f GB", bytes / (1024.0 * 1024 * 1024));
    }
}
