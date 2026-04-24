package com.mindflow.qa.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FocusSessionResponse {
    private Integer taskId;
    private String taskTitle;
    private String status;
    private String startTime;
    private Long elapsedSeconds;
    private Long totalPausedSeconds;
    private String nudgeSentAt;
}
