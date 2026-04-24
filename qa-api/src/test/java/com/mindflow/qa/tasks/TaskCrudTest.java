package com.mindflow.qa.tasks;

import com.mindflow.qa.BaseTest;
import com.mindflow.qa.helpers.TaskHelper;
import com.mindflow.qa.models.request.TaskRequest;
import com.mindflow.qa.models.response.TaskResponse;
import com.mindflow.qa.utils.DataFactory;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

@Feature("Tasks")
@DisplayName("CRUD de tareas")
class TaskCrudTest extends BaseTest {

    @Test
    @Story("Quick-In")
    @DisplayName("Quick-In con solo título crea tarea en status RAW")
    void quickIn_titleOnly_createsRawTask() {
        TaskRequest req = DataFactory.quickInRequest();

        given()
                .spec(spec)
                .body(req)
                .post("/tasks/quick")
                .then()
                .statusCode(201)
                .body("taskId", notNullValue())
                .body("title", equalTo(req.getTitle()))
                .body("status", equalTo("RAW"));
    }

    @Test
    @Story("Quick-In")
    @DisplayName("Quick-In sin título devuelve 400")
    void quickIn_noTitle_returns400() {
        given()
                .spec(spec)
                .body("{}")
                .post("/tasks/quick")
                .then()
                .statusCode(400);
    }

    @Test
    @Story("Crear tarea completa")
    @DisplayName("POST /tasks con todos los campos devuelve tarea completa")
    void createTask_fullPayload_returnsTask() {
        TaskRequest req = DataFactory.fullTaskRequest();

        TaskResponse task = given()
                .spec(spec)
                .body(req)
                .post("/tasks")
                .then()
                .statusCode(201)
                .extract()
                .as(TaskResponse.class);

        assertThat(task.getTaskId()).isNotNull();
        assertThat(task.getTitle()).isEqualTo(req.getTitle());
        assertThat(task.getPriority()).isEqualTo(req.getPriority());
        assertThat(task.getEstimatedMinutes()).isEqualTo(req.getEstimatedMinutes());
    }

    @Test
    @Story("Listar tareas")
    @DisplayName("GET /tasks devuelve lista de tareas del usuario autenticado")
    void listTasks_authenticated_returnsList() {
        TaskHelper.createRawTask(spec);

        given()
                .spec(spec)
                .get("/tasks")
                .then()
                .statusCode(200)
                .body("$", not(empty()));
    }

    @Test
    @Story("Obtener tarea")
    @DisplayName("GET /tasks/{id} devuelve la tarea correcta")
    void getTaskById_existingTask_returnsTask() {
        TaskResponse created = TaskHelper.createRawTask(spec);

        given()
                .spec(spec)
                .get("/tasks/{id}", created.getTaskId())
                .then()
                .statusCode(200)
                .body("taskId", equalTo(created.getTaskId()))
                .body("title", equalTo(created.getTitle()));
    }

    @Test
    @Story("Obtener tarea")
    @DisplayName("GET /tasks/{id} con ID inexistente devuelve 404")
    void getTaskById_notFound_returns404() {
        given()
                .spec(spec)
                .get("/tasks/{id}", 999999)
                .then()
                .statusCode(404);
    }

    @Test
    @Story("Actualizar tarea")
    @DisplayName("PUT /tasks/{id} actualiza título y estimado")
    void updateTask_validPayload_returnsUpdatedTask() {
        TaskResponse task = TaskHelper.createRawTask(spec);

        given()
                .spec(spec)
                .body(TaskRequest.builder()
                        .title("Título actualizado")
                        .estimatedMinutes(90)
                        .build())
                .put("/tasks/{id}", task.getTaskId())
                .then()
                .statusCode(200)
                .body("title", equalTo("Título actualizado"))
                .body("estimatedMinutes", equalTo(90));
    }

    @Test
    @Story("Eliminar tarea")
    @DisplayName("DELETE /tasks/{id} devuelve 204 y la tarea deja de existir")
    void deleteTask_existingTask_returns204() {
        TaskResponse task = TaskHelper.createRawTask(spec);

        given()
                .spec(spec)
                .delete("/tasks/{id}", task.getTaskId())
                .then()
                .statusCode(204);

        given()
                .spec(spec)
                .get("/tasks/{id}", task.getTaskId())
                .then()
                .statusCode(404);
    }
}
