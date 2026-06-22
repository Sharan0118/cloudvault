package com.example.cloudvault.service;

import com.example.cloudvault.entity.ActivityAction;
import com.example.cloudvault.entity.ActivityLog;
import com.example.cloudvault.repository.ActivityLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ActivityLogService {

    private final ActivityLogRepository activityLogRepository;

    public ActivityLogService(ActivityLogRepository activityLogRepository) {
        this.activityLogRepository = activityLogRepository;
    }

    public void log(ActivityAction action, Long fileId, String fileName, String details) {
        activityLogRepository.save(new ActivityLog(action, fileId, fileName, details));
    }

    public List<ActivityLog> getRecentActivities() {
        return activityLogRepository.findTop20ByOrderByTimestampDesc();
    }
}
