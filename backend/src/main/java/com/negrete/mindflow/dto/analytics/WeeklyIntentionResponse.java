package com.negrete.mindflow.dto.analytics;

import java.time.LocalDate;
import java.util.List;

public record WeeklyIntentionResponse(
        LocalDate weekStart,
        LocalDate weekEnd,
        long planned,
        long completed,
        double fulfillmentRate,
        long totalPlannedMinutes,
        long totalFocusMinutes,
        List<AnalyticsTaskSummary> tasks) {
}