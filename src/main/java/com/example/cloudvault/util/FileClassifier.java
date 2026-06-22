package com.example.cloudvault.util;

import com.example.cloudvault.entity.FileCategory;

/** Auto-classifies files into categories based on name and MIME type. */
public final class FileClassifier {

    private FileClassifier() {}

    public static FileCategory classify(String fileName, String fileType) {
        String lower = fileName != null ? fileName.toLowerCase() : "";
        String mime = fileType != null ? fileType.toLowerCase() : "";

        if (mime.startsWith("image/") || endsWithAny(lower, ".png", ".jpg", ".jpeg", ".gif", ".webp", ".bmp", ".svg")) {
            return FileCategory.IMAGE;
        }
        if (mime.startsWith("video/") || endsWithAny(lower, ".mp4", ".avi", ".mov", ".mkv", ".webm")) {
            return FileCategory.VIDEO;
        }
        if (mime.contains("zip") || mime.contains("archive") || mime.contains("compressed")
                || endsWithAny(lower, ".zip", ".rar", ".7z", ".tar", ".gz")) {
            return FileCategory.ARCHIVE;
        }
        if (mime.startsWith("text/") || mime.contains("pdf") || mime.contains("word")
                || mime.contains("document") || mime.contains("msword")
                || endsWithAny(lower, ".pdf", ".txt", ".doc", ".docx", ".rtf", ".odt")) {
            return FileCategory.DOCUMENT;
        }
        return FileCategory.OTHER;
    }

    private static boolean endsWithAny(String name, String... extensions) {
        for (String ext : extensions) {
            if (name.endsWith(ext)) return true;
        }
        return false;
    }
}
