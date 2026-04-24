package com.mindflow.qa.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.time.LocalDate;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TaskResponse {
    private Integer taskId;
    private String title;
    private String description;
    private String priority;
    private Boolean isNonNegotiable;
    private String status;
    private Integer estimatedMinutes;
    private LocalDate targetDate;
    private LocalDate planningWeek;
    private Integer categoryId;
    private Integer parentTaskId;
    private Integer focusElapsedSeconds;
}
