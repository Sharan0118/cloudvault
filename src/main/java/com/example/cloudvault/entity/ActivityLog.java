package com.example.cloudvault.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Audit trail entry for file operations shown on the dashboard. */
@Entity
@Table(name = "activity_log")
public class ActivityLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActivityAction action;

    private Long fileId;

    @Column(nullable = false)
    private String fileName;

    private String details;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    public ActivityLog() {}

    public ActivityLog(ActivityAction action, Long fileId, String fileName, String details) {
        this.action = action;
        this.fileId = fileId;
        this.fileName = fileName;
        this.details = details;
        this.timestamp = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ActivityAction getAction() { return action; }
    public void setAction(ActivityAction action) { this.action = action; }

    public Long getFileId() { return fileId; }
    public void setFileId(Long fileId) { this.fileId = fileId; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    /** Human-readable label for timeline UI */
    @Transient
    public String getActionLabel() {
        if (action == ActivityAction.SHARE_ACCESS) return "Share";
        String name = action.name();
        return name.charAt(0) + name.substring(1).toLowerCase();
    }

    @Transient
    public String getActionIcon() {
        return switch (action) {
            case UPLOAD -> "📤";
            case DOWNLOAD -> "⬇";
            case DELETE -> "🗑";
            case SHARE_ACCESS -> "🔗";
            case PREVIEW -> "👁";
        };
    }
}
