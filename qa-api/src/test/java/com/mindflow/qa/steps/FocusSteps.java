package com.mindflow.qa.steps;

import com.mindflow.qa.context.ScenarioContext;
import com.mindflow.qa.helpers.TaskHelper;
import com.mindflow.qa.models.request.StopFocusRequest;
import com.mindflow.qa.models.response.TaskResponse;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.qameta.allure.Allure;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

public class FocusSteps {

        private final ScenarioContext ctx;

        public FocusSteps(ScenarioContext ctx) {
                this.ctx = ctx;
        }

        // ── Givens ──────────────────────────────────────────────────────────────

        @Given("una sesión de enfoque activa")
        public void unaSessionDeEnfoqueActiva() {
                TaskResponse task = TaskHelper.createPendingTask(ctx.spec);
                ctx.lastTaskId = task.getTaskId();
                given().spec(ctx.spec)
                                .body(Map.of("taskId", ctx.lastTaskId))
                                .post("/focus/start");

                Allure.addAttachment("Sesion de enfoque activa preparada",
                                "TaskId: " + ctx.lastTaskId + "\n" +
                                                "Title: " + task.getTitle());
        }

        @Given("una sesión de enfoque pausada")
        public void unaSessionDeEnfoquePausada() {
                TaskResponse task = TaskHelper.createPendingTask(ctx.spec);
                ctx.lastTaskId = task.getTaskId();
                given().spec(ctx.spec).body(Map.of("taskId", ctx.lastTaskId)).post("/focus/start");
                given().spec(ctx.spec).post("/focus/pause");

                Allure.addAttachment("Sesion de enfoque pausada preparada",
                                "TaskId: " + ctx.lastTaskId + "\n" +
                                                "Title: " + task.getTitle());
        }

        @Given("una sesión de enfoque activa con tiempo transcurrido")
        public void unaSessionDeEnfoqueActivaConTiempoTranscurrido() {
                TaskResponse task = TaskHelper.createPendingTask(ctx.spec);
                ctx.lastTaskId = task.getTaskId();
                given().spec(ctx.spec).body(Map.of("taskId", ctx.lastTaskId)).post("/focus/start");
                try {
                        Thread.sleep(1100);
                } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                }

                Allure.addAttachment("Sesion de enfoque activa con tiempo transcurrido",
                                "TaskId: " + ctx.lastTaskId + "\n" + "Title: " + task.getTitle());
        }

        @Given("una sesión de enfoque detenida")
        public void unaSessionDeEnfoqueDetenida() {
                TaskResponse task = TaskHelper.createPendingTask(ctx.spec);
                ctx.lastTaskId = task.getTaskId();
                given().spec(ctx.spec).body(Map.of("taskId", ctx.lastTaskId)).post("/focus/start");
                given().spec(ctx.spec)
                                .body(StopFocusRequest.builder().cognitiveLoad(3).happinessScore(4).build())
                                .post("/focus/stop");

                Allure.addAttachment("Sesion de enfoque detenida preparada",
                                "TaskId: " + ctx.lastTaskId + "\n" + "Title: " + task.getTitle());
        }

        @Given("una sesión de enfoque pausada con tiempo acumulado")
        public void unaSessionDeEnfoquePausadaConTiempoAcumulado() {
                TaskResponse task = TaskHelper.createPendingTask(ctx.spec);
                ctx.lastTaskId = task.getTaskId();
                given().spec(ctx.spec).body(Map.of("taskId", ctx.lastTaskId)).post("/focus/start");
                try {
                        Thread.sleep(1100);
                } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                }
                // pause persiste focus_elapsed_seconds en BD; abandon limpia la sesión de Redis
                // preservando el tiempo acumulado para que el siguiente start lo cargue
                given().spec(ctx.spec).post("/focus/pause");
                given().spec(ctx.spec).post("/focus/abandon");

                Allure.addAttachment("Sesion de enfoque pausada con tiempo acumulado",
                                "TaskId: " + ctx.lastTaskId + "\n" + "Title: " + task.getTitle());
        }

        // ── Whens ───────────────────────────────────────────────────────────────

        @When("inicia una sesión de enfoque para esa tarea")
        public void iniciaUnaSessionDeEnfoque() {
                Allure.addAttachment("Iniciando sesion de enfoque", "TaskId: " + ctx.lastTaskId);

                ctx.lastResponse = given()
                                .spec(ctx.spec)
                                .body(Map.of("taskId", ctx.lastTaskId))
                                .post("/focus/start")
                                .then().extract().response();
        }

        @When("intenta iniciar otra sesión de enfoque")
        public void intentaIniciarOtraSession() {
                TaskResponse otherTask = TaskHelper.createPendingTask(ctx.spec);

                Allure.addAttachment("Intentando iniciar otra sesion de enfoque",
                                "TaskId de la nueva tarea: " + otherTask.getTaskId() + "\n" +
                                                "TaskId de la sesion activa: " + ctx.lastTaskId);

                ctx.lastResponse = given()
                                .spec(ctx.spec)
                                .body(Map.of("taskId", otherTask.getTaskId()))
                                .post("/focus/start")
                                .then().extract().response();
        }

        @When("pausa la sesión de enfoque")
        public void pausaLaSession() {
                ctx.lastResponse = given()
                                .spec(ctx.spec)
                                .post("/focus/pause")
                                .then().extract().response();
                given().spec(ctx.spec).post("/focus/abandon");

                Allure.addAttachment("Resultado de pausa de sesion",
                                "Status Code: " + ctx.lastResponse.getStatusCode() + "\n" +
                                                "Response Body: " + ctx.lastResponse.getBody().asString());
        }

        @When("reanuda la sesión de enfoque")
        public void reanudaLaSession() {
                ctx.lastResponse = given()
                                .spec(ctx.spec)
                                .post("/focus/resume")
                                .then().extract().response();
                given().spec(ctx.spec).post("/focus/abandon");

                Allure.addAttachment("Resultado de reanudacion de sesion",
                                "Status Code: " + ctx.lastResponse.getStatusCode() + "\n" +
                                                "Response Body: " + ctx.lastResponse.getBody().asString());
        }

        @When("detiene la sesión con cognitiveLoad {int} y happinessScore {int}")
        public void detieneConPayloadValido(int cognitiveLoad, int happinessScore) {
                Allure.addAttachment("Deteniendo sesion de enfoque",
                                "CognitiveLoad: " + cognitiveLoad + "\n" +
                                                "HappinessScore: " + happinessScore);

                ctx.lastResponse = given()
                                .spec(ctx.spec)
                                .body(StopFocusRequest.builder()
                                                .cognitiveLoad(cognitiveLoad)
                                                .happinessScore(happinessScore)
                                                .build())
                                .post("/focus/stop")
                                .then().extract().response();
        }

        @When("intenta detener la sesión con cognitiveLoad {int} y happinessScore {int}")
        public void intentaDetenserConPayloadInvalido(int cognitiveLoad, int happinessScore) {
                Allure.addAttachment("Intentando detener sesion con payload invalido",
                                "CognitiveLoad: " + cognitiveLoad + "\n" +
                                                "HappinessScore: " + happinessScore);

                ctx.lastResponse = given()
                                .spec(ctx.spec)
                                .body(StopFocusRequest.builder()
                                                .cognitiveLoad(cognitiveLoad)
                                                .happinessScore(happinessScore)
                                                .build())
                                .post("/focus/stop")
                                .then().extract().response();
                given().spec(ctx.spec).post("/focus/abandon");
        }

        @When("abandona la sesión de enfoque")
        public void abandonaLaSession() {
                ctx.lastResponse = given()
                                .spec(ctx.spec)
                                .post("/focus/abandon")
                                .then().extract().response();

                Allure.addAttachment("Resultado de abandono de sesion",
                                "Status Code: " + ctx.lastResponse.getStatusCode());
        }

        @When("envía un heartbeat")
        public void enviaUnHeartbeat() {
                ctx.lastResponse = given()
                                .spec(ctx.spec)
                                .post("/focus/heartbeat")
                                .then().extract().response();
                given().spec(ctx.spec).post("/focus/abandon");

                Allure.addAttachment("Resultado de heartbeat",
                                "Status Code: " + ctx.lastResponse.getStatusCode() + "\n" +
                                                "Response Body: " + ctx.lastResponse.getBody().asString());
        }

        @When("consulta la sesión activa")
        public void consultaLaSessionActiva() {
                ctx.lastResponse = given()
                                .spec(ctx.spec)
                                .get("/focus/session")
                                .then().extract().response();

                Allure.addAttachment("Sesion activa obtenida",
                                "Status Code: " + ctx.lastResponse.getStatusCode() + "\n" +
                                                "Response Body: " + ctx.lastResponse.getBody().asString());
        }

        // ── Thens ───────────────────────────────────────────────────────────────

        @Then("la sesión tiene status {string}")
        public void laSessionTieneStatus(String expectedStatus) {
                Allure.addAttachment("Verificando status de sesion",
                                "Esperado: " + expectedStatus + "\n" +
                                                "Obtenido: " + ctx.lastResponse.jsonPath().getString("status"));

                assertThat(ctx.lastResponse.jsonPath().getString("status")).isEqualTo(expectedStatus);
        }

        @Then("la tarea queda en status {string}")
        public void laTareaQuedaEnStatus(String expectedStatus) {
                String actualStatus = given()
                                .spec(ctx.spec)
                                .get("/tasks/{id}", ctx.lastTaskId)
                                .then()
                                .statusCode(200)
                                .extract()
                                .jsonPath().getString("status");

                Allure.addAttachment("Verificando status de tarea post-sesion",
                                "TaskId: " + ctx.lastTaskId + "\n" +
                                                "Esperado: " + expectedStatus + "\n" +
                                                "Obtenido: " + actualStatus);

                assertThat(actualStatus).isEqualTo(expectedStatus);
        }

        @Then("la sesión tiene elapsedSeconds mayor que cero")
        public void laSessionTieneElapsedSecondsMayorQueCero() {
                Integer elapsed = ctx.lastResponse.jsonPath().getInt("elapsedSeconds");
                Allure.addAttachment("Verificando elapsedSeconds", "Obtenido: " + elapsed);
                assertThat(elapsed).isGreaterThan(0);
        }

        @Then("ya no hay sesión activa")
        public void yaNoHaySessionActiva() {
                given()
                                .spec(ctx.spec)
                                .get("/focus/session")
                                .then()
                                .statusCode(204);

                Allure.addAttachment("Verificando que no hay sesion activa", "204 No Content confirmado");
        }
}
