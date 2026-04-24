package com.mindflow.qa.helpers;

import com.mindflow.qa.models.request.TaskRequest;
import com.mindflow.qa.models.response.TaskResponse;
import com.mindflow.qa.utils.DataFactory;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class TaskHelper {

    public static TaskResponse createRawTask(RequestSpecification spec) {
        return given()
                .spec(spec)
                .body(DataFactory.quickInRequest())
                .post("/tasks/quick")
                .then()
                .statusCode(201)
                .extract()
                .as(TaskResponse.class);
    }

    public static TaskResponse createRawTask(RequestSpecification spec, TaskRequest request) {
        return given()
                .spec(spec)
                .body(request)
                .post("/tasks/quick")
                .then()
                .statusCode(201)
                .extract()
                .as(TaskResponse.class);
    }

    public static TaskResponse transitionTo(RequestSpecification spec, Integer taskId, String targetStatus) {
        return given()
                .spec(spec)
                .body(Map.of("status", targetStatus))
                .patch("/tasks/{id}/status", taskId)
                .then()
                .statusCode(200)
                .extract()
                .as(TaskResponse.class);
    }

    public static TaskResponse createPendingTask(RequestSpecification spec) {
        TaskResponse raw = createRawTask(spec);
        return transitionTo(spec, raw.getTaskId(), "PENDING");
    }

    public static TaskResponse createInProgressTask(RequestSpecification spec) {
        TaskResponse pending = createPendingTask(spec);
        return transitionTo(spec, pending.getTaskId(), "IN_PROGRESS");
    }
}
