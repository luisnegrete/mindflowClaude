package com.negrete.mindflow.dto.analytics;

public record SessionDataPoint(
        Integer taskId,
        String taskTitle,
        double focusMinutes,
        int cognitiveLoad,
        int happinessScore) {
}