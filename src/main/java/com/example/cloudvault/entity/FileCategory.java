package com.example.cloudvault.entity;

/** Smart file classification categories. */
public enum FileCategory {
    IMAGE,
    DOCUMENT,
    ARCHIVE,
    VIDEO,
    OTHER;

    public String getLabel() {
        return name().charAt(0) + name().substring(1).toLowerCase();
    }

    public String getIcon() {
        return switch (this) {
            case IMAGE -> "🖼";
            case DOCUMENT -> "📄";
            case ARCHIVE -> "📦";
            case VIDEO -> "🎬";
            case OTHER -> "📎";
        };
    }
}
