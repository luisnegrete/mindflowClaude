package com.mindflow.qa.tasks;

import com.mindflow.qa.BaseTest;
import com.mindflow.qa.helpers.TaskHelper;
import com.mindflow.qa.models.response.TaskResponse;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@Feature("Tasks")
@DisplayName("Transiciones de estado")
class TaskStatusTest extends BaseTest {

    @Test
    @Story("Transición válida")
    @DisplayName("RAW → PENDING")
    void transition_rawToPending_returns200() {
        TaskResponse raw = TaskHelper.createRawTask(spec);

        given()
                .spec(spec)
                .body(Map.of("status", "PENDING"))
                .patch("/tasks/{id}/status", raw.getTaskId())
                .then()
                .statusCode(200)
                .body("status", equalTo("PENDING"));
    }

    @Test
    @Story("Transición válida")
    @DisplayName("PENDING → IN_PROGRESS")
    void transition_pendingToInProgress_returns200() {
        TaskResponse pending = TaskHelper.createPendingTask(spec);

        given()
                .spec(spec)
                .body(Map.of("status", "IN_PROGRESS"))
                .patch("/tasks/{id}/status", pending.getTaskId())
                .then()
                .statusCode(200)
                .body("status", equalTo("IN_PROGRESS"));
    }

    @Test
    @Story("Transición válida")
    @DisplayName("IN_PROGRESS → COMPLETED")
    void transition_inProgressToCompleted_returns200() {
        TaskResponse inProgress = TaskHelper.createInProgressTask(spec);

        given()
                .spec(spec)
                .body(Map.of("status", "COMPLETED"))
                .patch("/tasks/{id}/status", inProgress.getTaskId())
                .then()
                .statusCode(200)
                .body("status", equalTo("COMPLETED"));
    }

    @Test
    @Story("Transición inválida")
    @DisplayName("COMPLETED → IN_PROGRESS devuelve 409")
    void transition_completedToInProgress_returns409() {
        TaskResponse inProgress = TaskHelper.createInProgressTask(spec);
        TaskHelper.transitionTo(spec, inProgress.getTaskId(), "COMPLETED");

        given()
                .spec(spec)
                .body(Map.of("status", "IN_PROGRESS"))
                .patch("/tasks/{id}/status", inProgress.getTaskId())
                .then()
                .statusCode(409);
    }

    @Test
    @Story("Transición inválida")
    @DisplayName("PENDING → COMPLETED (saltarse IN_PROGRESS) devuelve 409")
    void transition_pendingToCompleted_returns409() {
        TaskResponse pending = TaskHelper.createPendingTask(spec);

        given()
                .spec(spec)
                .body(Map.of("status", "COMPLETED"))
                .patch("/tasks/{id}/status", pending.getTaskId())
                .then()
                .statusCode(409);
    }

    @Test
    @Story("Transición inválida")
    @DisplayName("Transición manual a DEFERRED devuelve 409")
    void transition_toDeferredManually_returns409() {
        TaskResponse pending = TaskHelper.createPendingTask(spec);

        given()
                .spec(spec)
                .body(Map.of("status", "DEFERRED"))
                .patch("/tasks/{id}/status", pending.getTaskId())
                .then()
                .statusCode(409);
    }
}
