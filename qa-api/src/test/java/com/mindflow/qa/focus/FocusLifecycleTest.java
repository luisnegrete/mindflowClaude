package com.mindflow.qa.focus;

import com.mindflow.qa.BaseTest;
import com.mindflow.qa.helpers.TaskHelper;
import com.mindflow.qa.models.request.StopFocusRequest;
import com.mindflow.qa.models.response.FocusSessionResponse;
import com.mindflow.qa.models.response.TaskResponse;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

@Feature("Focus")
@DisplayName("Ciclo de vida de sesión de enfoque")
class FocusLifecycleTest extends BaseTest {

    @Test
    @Story("Start")
    @DisplayName("Iniciar sesión en tarea PENDING devuelve status ACTIVE")
    void start_pendingTask_returnsActiveSession() {
        TaskResponse task = TaskHelper.createPendingTask(spec);

        given()
                .spec(spec)
                .body(Map.of("taskId", task.getTaskId()))
                .post("/focus/start")
                .then()
                .statusCode(200)
                .body("taskId", equalTo(task.getTaskId()))
                .body("status", equalTo("ACTIVE"))
                .body("elapsedSeconds", notNullValue());
    }

    @Test
    @Story("Start — error")
    @DisplayName("Segunda sesión simultánea devuelve 409")
    void start_sessionAlreadyActive_returns409() {
        TaskResponse task1 = TaskHelper.createPendingTask(spec);
        TaskResponse task2 = TaskHelper.createPendingTask(spec);

        given().spec(spec).body(Map.of("taskId", task1.getTaskId())).post("/focus/start");

        given()
                .spec(spec)
                .body(Map.of("taskId", task2.getTaskId()))
                .post("/focus/start")
                .then()
                .statusCode(409);

        // cleanup
        given().spec(spec).post("/focus/abandon");
    }

    @Test
    @Story("Pause")
    @DisplayName("Pausar sesión activa devuelve status PAUSED")
    void pause_activeSession_returnsPausedSession() {
        TaskResponse task = TaskHelper.createPendingTask(spec);
        given().spec(spec).body(Map.of("taskId", task.getTaskId())).post("/focus/start");

        given()
                .spec(spec)
                .post("/focus/pause")
                .then()
                .statusCode(200)
                .body("status", equalTo("PAUSED"));

        given().spec(spec).post("/focus/abandon");
    }

    @Test
    @Story("Resume")
    @DisplayName("Reanudar sesión pausada devuelve status ACTIVE")
    void resume_pausedSession_returnsActiveSession() {
        TaskResponse task = TaskHelper.createPendingTask(spec);
        given().spec(spec).body(Map.of("taskId", task.getTaskId())).post("/focus/start");
        given().spec(spec).post("/focus/pause");

        given()
                .spec(spec)
                .post("/focus/resume")
                .then()
                .statusCode(200)
                .body("status", equalTo("ACTIVE"));

        given().spec(spec).post("/focus/abandon");
    }

    @Test
    @Story("Stop")
    @DisplayName("Stop con cognitiveLoad y happinessScore válidos devuelve 200 y tarea IN_PROGRESS")
    void stop_validPayload_returns200AndTaskInProgress() {
        TaskResponse task = TaskHelper.createPendingTask(spec);
        given().spec(spec).body(Map.of("taskId", task.getTaskId())).post("/focus/start");

        given()
                .spec(spec)
                .body(StopFocusRequest.builder()
                        .cognitiveLoad(3)
                        .happinessScore(4)
                        .build())
                .post("/focus/stop")
                .then()
                .statusCode(200);

        given()
                .spec(spec)
                .get("/tasks/{id}", task.getTaskId())
                .then()
                .body("status", equalTo("IN_PROGRESS"));
    }

    @Test
    @Story("Stop — validación")
    @DisplayName("Stop con cognitiveLoad fuera de rango devuelve 400")
    void stop_cognitiveLoadOutOfRange_returns400() {
        TaskResponse task = TaskHelper.createPendingTask(spec);
        given().spec(spec).body(Map.of("taskId", task.getTaskId())).post("/focus/start");

        given()
                .spec(spec)
                .body(StopFocusRequest.builder()
                        .cognitiveLoad(10)
                        .happinessScore(3)
                        .build())
                .post("/focus/stop")
                .then()
                .statusCode(400);

        given().spec(spec).post("/focus/abandon");
    }

    @Test
    @Story("Abandon")
    @DisplayName("Abandon devuelve 204 y elimina la sesión de Redis")
    void abandon_activeSession_returns204AndSessionGone() {
        TaskResponse task = TaskHelper.createPendingTask(spec);
        given().spec(spec).body(Map.of("taskId", task.getTaskId())).post("/focus/start");

        given()
                .spec(spec)
                .post("/focus/abandon")
                .then()
                .statusCode(204);

        given()
                .spec(spec)
                .get("/focus/session")
                .then()
                .statusCode(204);
    }

    @Test
    @Story("Heartbeat")
    @DisplayName("Heartbeat con sesión activa devuelve 204")
    void heartbeat_activeSession_returns204() {
        TaskResponse task = TaskHelper.createPendingTask(spec);
        given().spec(spec).body(Map.of("taskId", task.getTaskId())).post("/focus/start");

        given()
                .spec(spec)
                .post("/focus/heartbeat")
                .then()
                .statusCode(204);

        given().spec(spec).post("/focus/abandon");
    }

    @Test
    @Story("Session")
    @DisplayName("GET /focus/session sin sesión activa devuelve 204")
    void getSession_noActiveSession_returns204() {
        given()
                .spec(spec)
                .get("/focus/session")
                .then()
                .statusCode(204);
    }

    @Test
    @Story("Session")
    @DisplayName("GET /focus/session con sesión activa devuelve los datos de la sesión")
    void getSession_activeSession_returnsSessionData() {
        TaskResponse task = TaskHelper.createPendingTask(spec);
        given().spec(spec).body(Map.of("taskId", task.getTaskId())).post("/focus/start");

        FocusSessionResponse session = given()
                .spec(spec)
                .get("/focus/session")
                .then()
                .statusCode(200)
                .extract()
                .as(FocusSessionResponse.class);

        assertThat(session.getStatus()).isEqualTo("ACTIVE");
        assertThat(session.getTaskId()).isEqualTo(task.getTaskId());

        given().spec(spec).post("/focus/abandon");
    }
}
