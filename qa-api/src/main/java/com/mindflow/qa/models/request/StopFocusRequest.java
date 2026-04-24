package com.mindflow.qa.models.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StopFocusRequest {
    private Integer cognitiveLoad;
    private Integer happinessScore;
    private String interruptionNote;
}
