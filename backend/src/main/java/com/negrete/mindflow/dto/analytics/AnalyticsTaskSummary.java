package com.negrete.mindflow.dto.analytics;

public record AnalyticsTaskSummary(
        Integer taskId,
        String title,
        String status,
        Integer estimatedMinutes,
        int focusElapsedSeconds) {
}
