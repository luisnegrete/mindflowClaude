package com.negrete.mindflow.dto.analytics;

import java.time.LocalDate;

public record IncompleteTaskResponse(
        Integer taskId,
        String title,
        String status,
        String priority,
        boolean isNonNegotiable,
        Integer estimatedMinutes,
        int focusElapsedSeconds,
        LocalDate targetDate,
        LocalDate planningWeek,
        Integer categoryId,
        String categoryName,
        String colorCode) {}
