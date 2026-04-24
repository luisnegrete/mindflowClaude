package com.mindflow.qa.models.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TaskRequest {
    private String title;
    private String description;
    private String priority;
    private Boolean isNonNegotiable;
    private Integer estimatedMinutes;
    private LocalDate targetDate;
    private Integer categoryId;
}
