package com.mindflow.qa.tasks;

import com.mindflow.qa.config.RestConfig;
import com.mindflow.qa.helpers.AuthHelper;
import com.mindflow.qa.helpers.TaskHelper;
import com.mindflow.qa.models.request.RegisterRequest;
import com.mindflow.qa.models.response.AuthResponse;
import com.mindflow.qa.models.response.TaskResponse;
import com.mindflow.qa.utils.DataFactory;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

@Feature("Tasks")
@DisplayName("Seguridad — acceso entre usuarios")
class TaskSecurityTest {

    private RequestSpecification specUserA;
    private RequestSpecification specUserB;
    private TaskResponse taskOfUserA;

    @BeforeEach
    void setUp() {
        RegisterRequest regA = DataFactory.uniqueRegisterRequest();
        AuthResponse authA = AuthHelper.registerAndLogin(regA);
        specUserA = RestConfig.authenticatedSpec(authA.getAccessToken());

        RegisterRequest regB = DataFactory.uniqueRegisterRequest();
        AuthResponse authB = AuthHelper.registerAndLogin(regB);
        specUserB = RestConfig.authenticatedSpec(authB.getAccessToken());

        taskOfUserA = TaskHelper.createRawTask(specUserA);
    }

    @Test
    @Story("Acceso cross-user")
    @DisplayName("GET tarea de otro usuario devuelve 404")
    void getTask_otherUsersTask_returns404() {
        given()
                .spec(specUserB)
                .get("/tasks/{id}", taskOfUserA.getTaskId())
                .then()
                .statusCode(404);
    }

    @Test
    @Story("Acceso cross-user")
    @DisplayName("PUT tarea de otro usuario devuelve 404")
    void updateTask_otherUsersTask_returns404() {
        given()
                .spec(specUserB)
                .body(DataFactory.fullTaskRequest())
                .put("/tasks/{id}", taskOfUserA.getTaskId())
                .then()
                .statusCode(404);
    }

    @Test
    @Story("Acceso cross-user")
    @DisplayName("DELETE tarea de otro usuario devuelve 404")
    void deleteTask_otherUsersTask_returns404() {
        given()
                .spec(specUserB)
                .delete("/tasks/{id}", taskOfUserA.getTaskId())
                .then()
                .statusCode(404);
    }

    @Test
    @Story("Sin autenticación")
    @DisplayName("GET /tasks sin token devuelve 401")
    void listTasks_noToken_returns401() {
        given()
                .spec(RestConfig.baseSpec())
                .get("/tasks")
                .then()
                .statusCode(401);
    }
}
