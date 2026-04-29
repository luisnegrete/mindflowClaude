package com.mindflow.qa.steps;

import com.mindflow.qa.config.RestConfig;
import com.mindflow.qa.context.ScenarioContext;
import com.mindflow.qa.helpers.AuthHelper;
import com.mindflow.qa.helpers.TaskHelper;
import com.mindflow.qa.models.request.RegisterRequest;
import com.mindflow.qa.models.request.TaskRequest;
import com.mindflow.qa.models.response.AuthResponse;
import com.mindflow.qa.models.response.TaskResponse;
import com.mindflow.qa.utils.DataFactory;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.qameta.allure.Allure;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

public class TaskSteps {

        private final ScenarioContext ctx;
        private TaskRequest lastRequest;

        public TaskSteps(ScenarioContext ctx) {
                this.ctx = ctx;
        }

        // ── Givens ──────────────────────────────────────────────────────────────

        @Given("una tarea creada en el sistema")
        public void unaTareaCreada() {
                TaskResponse task = TaskHelper.createRawTask(ctx.spec);
                ctx.lastTaskId = task.getTaskId();

                // Agrega al reporte de Allure los detalles de la tarea creada para tener un
                // registro de las tareas creadas en las pruebas que requieren una tarea previa
                Allure.addAttachment("Tarea creada en el sistema",
                                "TaskId: " + task.getTaskId() + "\n" +
                                                "Title: " + task.getTitle() + "\n" +
                                                "Status: " + task.getStatus());
        }

        @Given("existe al menos una tarea creada")
        public void existeAlMenosUnaTarea() {
                TaskResponse task = TaskHelper.createRawTask(ctx.spec);

                // Agrega al reporte de Allure los detalles de la tarea creada para tener un
                // registro de las tareas creadas en las pruebas de listado de tareas
                Allure.addAttachment("Tarea creada para listado de tareas",
                                "TaskId: " + task.getTaskId() + "\n" +
                                                "Title: " + task.getTitle());
        }

        @Given("una tarea en status {string}")
        public void unaTareaEnStatus(String status) {
                TaskResponse task = switch (status) {
                        case "RAW" -> TaskHelper.createRawTask(ctx.spec);
                        case "PENDING" -> TaskHelper.createPendingTask(ctx.spec);
                        case "IN_PROGRESS" -> TaskHelper.createInProgressTask(ctx.spec);
                        case "PAUSED" -> {
                                TaskResponse t = TaskHelper.createInProgressTask(ctx.spec);
                                yield TaskHelper.transitionTo(ctx.spec, t.getTaskId(), "PAUSED");
                        }
                        case "COMPLETED" -> {
                                TaskResponse t = TaskHelper.createInProgressTask(ctx.spec);
                                yield TaskHelper.transitionTo(ctx.spec, t.getTaskId(), "COMPLETED");
                        }
                        default -> throw new IllegalArgumentException("Status no soportado: " + status);
                };
                ctx.lastTaskId = task.getTaskId();

                // Agrega al reporte de Allure los detalles de la tarea creada para tener un
                // registro de las tareas creadas en las pruebas de transición de status
                Allure.addAttachment("Tarea creada en status " + status,
                                "TaskId: " + task.getTaskId() + "\n" +
                                                "Title: " + task.getTitle() + "\n" +
                                                "Status: " + task.getStatus());
        }

        @Given("dos usuarios autenticados con una tarea del primer usuario")
        public void dosUsuariosAutenticados() {
                RegisterRequest regB = DataFactory.uniqueRegisterRequest();

                Allure.addAttachment("Usuario registrado",
                                "Email: " + regB.getEmail() + "\n" +
                                                "Username: " + regB.getUsername() + "\n" +
                                                "Password: " + regB.getPassword() + "\n" +
                                                "Access Token: " + ctx.accessToken + "\n" +
                                                "Refresh Token: " + ctx.refreshToken);

                AuthResponse authB = AuthHelper.registerAndLogin(regB);
                ctx.secondSpec = RestConfig.authenticatedSpec(authB.getAccessToken());

                TaskResponse task = TaskHelper.createRawTask(ctx.spec);
                ctx.lastTaskId = task.getTaskId();

                // Agrega al reporte de Allure los detalles de la tarea creada para tener un
                // registro de las tareas creadas en las pruebas que requieren una tarea previa
                Allure.addAttachment("Tarea creada para pruebas de seguridad",
                                "TaskId: " + task.getTaskId() + "\n" +
                                                "Title: " + task.getTitle());
        }

        // ── Whens — CRUD ────────────────────────────────────────────────────────

        @When("crea una tarea rápida con título {string}")
        public void creaUnaTareaRapida(String title) {
                // Agrega al reporte de Allure el título de la tarea rápida que se va a crear
                Allure.addAttachment("Creando tarea rápida con título", title);

                ctx.lastResponse = given()
                                .spec(ctx.spec)
                                .body(TaskRequest.builder().title(title).build())
                                .post("/tasks/quick")
                                .then().extract().response();
                if (ctx.lastResponse.getStatusCode() == 201) {
                        ctx.lastTaskId = ctx.lastResponse.jsonPath().getInt("taskId");
                }

                // Agrega al reporte de Allure la taskId de la tarea rápida creada, si la
                // creación fue exitosa
                if (ctx.lastResponse.getStatusCode() == 201) {
                        Allure.addAttachment("Tarea rápida creada con ID", String.valueOf(ctx.lastTaskId));
                } else {
                        Allure.addAttachment("No se pudo crear la tarea rápida",
                                        "Status Code: " + ctx.lastResponse.getStatusCode()
                                                        + "\nResponse Body: " + ctx.lastResponse.getBody().asString());
                }
        }

        @When("crea una tarea rápida con título {string} y rawData")
        public void creaUnaTareaRapidaConRawData(String title) {
                Allure.addAttachment("Creando tarea rápida con rawData", "Título: " + title);

                ctx.lastResponse = given()
                                .spec(ctx.spec)
                                .body(Map.of(
                                        "title", title,
                                        "rawData", Map.of("source", "voice", "note", "urgente antes de las 10am")))
                                .post("/tasks/quick")
                                .then().extract().response();
                if (ctx.lastResponse.getStatusCode() == 201) {
                        ctx.lastTaskId = ctx.lastResponse.jsonPath().getInt("taskId");
                        Allure.addAttachment("Tarea rápida con rawData creada", String.valueOf(ctx.lastTaskId));
                }
        }

        @When("intenta crear una tarea rápida sin título")
        public void intentaCrearTareaRapidaSinTitulo() {
                ctx.lastResponse = given()
                                .spec(ctx.spec)
                                .body("{}")
                                .post("/tasks/quick")
                                .then().extract().response();

                Allure.addAttachment("Resultado de crear tarea sin título",
                                "Status Code: " + ctx.lastResponse.getStatusCode() + "\n" +
                                                "Response Body: " + ctx.lastResponse.getBody().asString());
        }

        @When("crea una tarea completa con todos los campos")
        public void creaUnaTareaCompleta() {
                lastRequest = DataFactory.fullTaskRequest();

                // Agrega al reporte de Allure los datos de la tarea que se va a crear para
                // tener un registro de las tareas creadas en las pruebas
                Allure.addAttachment("Creando tarea completa con datos",
                                "Título: " + lastRequest.getTitle() + "\n" +
                                                "Descripción: " + lastRequest.getDescription() + "\n" +
                                                "Prioridad: " + lastRequest.getPriority() + "\n" +
                                                "No Negociable: " + lastRequest.getIsNonNegotiable() + "\n" +
                                                "Minutos Estimados: " + lastRequest.getEstimatedMinutes());

                ctx.lastResponse = given()
                                .spec(ctx.spec)
                                .body(lastRequest)
                                .post("/tasks")
                                .then().extract().response();
                if (ctx.lastResponse.getStatusCode() == 201) {
                        ctx.lastTaskId = ctx.lastResponse.jsonPath().getInt("taskId");
                        Allure.addAttachment("Tarea completa creada con ID", String.valueOf(ctx.lastTaskId));
                } else {
                        Allure.addAttachment("No se pudo crear la tarea completa",
                                        "Status Code: " + ctx.lastResponse.getStatusCode() + "\n" +
                                                        "Response Body: " + ctx.lastResponse.getBody().asString());
                }
        }

        @When("lista sus tareas")
        public void listaSusTareas() {
                ctx.lastResponse = given()
                                .spec(ctx.spec)
                                .get("/tasks")
                                .then().extract().response();

                // Agrega al reporte de Allure las tareas obtenidas en la respuesta
                List<TaskResponse> tasks = ctx.lastResponse.jsonPath().getList("$", TaskResponse.class);
                Allure.addAttachment("Número de tareas listadas", String.valueOf(tasks.size()));
                for (TaskResponse task : tasks) {
                        Allure.addAttachment("TaskId: " + task.getTaskId(), String.valueOf(task.getTaskId()) + "\n" +
                                        "Título: " + task.getTitle() + "\n" +
                                        "Status: " + task.getStatus());
                }
        }

        @When("solicita la tarea por su ID")
        public void solicitaLaTareaPorSuId() {
                Allure.addAttachment("Solicitando tarea por ID", "TaskId: " + ctx.lastTaskId);

                ctx.lastResponse = given()
                                .spec(ctx.spec)
                                .get("/tasks/{id}", ctx.lastTaskId)
                                .then().extract().response();
        }

        @When("solicita la tarea con id {int}")
        public void solicitaLaTareaConId(int id) {
                Allure.addAttachment("Solicitando tarea con ID", "ID: " + id);

                ctx.lastResponse = given()
                                .spec(ctx.spec)
                                .get("/tasks/{id}", id)
                                .then().extract().response();
        }

        @When("actualiza el título a {string} y el estimado a {int} minutos")
        public void actualizaLaTarea(String title, int minutes) {
                Allure.addAttachment("Actualizando tarea",
                                "TaskId: " + ctx.lastTaskId + "\n" +
                                                "Nuevo titulo: " + title + "\n" +
                                                "Minutos estimados: " + minutes);

                ctx.lastResponse = given()
                                .spec(ctx.spec)
                                .body(TaskRequest.builder().title(title).estimatedMinutes(minutes).build())
                                .put("/tasks/{id}", ctx.lastTaskId)
                                .then().extract().response();
        }

        @When("elimina la tarea")
        public void eliminaLaTarea() {
                Allure.addAttachment("Eliminando tarea", "TaskId: " + ctx.lastTaskId);

                ctx.lastResponse = given()
                                .spec(ctx.spec)
                                .delete("/tasks/{id}", ctx.lastTaskId)
                                .then().extract().response();
        }

        // ── Whens — Status transitions ──────────────────────────────────────────

        @When("cambia el status a {string}")
        public void cambiaElStatusA(String targetStatus) {
                Allure.addAttachment("Cambiando status de tarea",
                                "TaskId: " + ctx.lastTaskId + "\n" +
                                                "Target Status: " + targetStatus);

                ctx.lastResponse = given()
                                .spec(ctx.spec)
                                .body(Map.of("status", targetStatus))
                                .patch("/tasks/{id}/status", ctx.lastTaskId)
                                .then().extract().response();
        }

        // ── Whens — Security ────────────────────────────────────────────────────

        @When("el segundo usuario solicita la tarea del primero")
        public void elSegundoUsuarioSolicitaLaTarea() {
                // Agrega al reporte de Allure la taskId que el segundo usuario está intentando
                // acceder para tener un registro de las tareas accedidas en las pruebas de
                // seguridad
                Allure.addAttachment("Segundo usuario intenta acceder a tarea del primer usuario",
                                "TaskId: " + ctx.lastTaskId);

                ctx.lastResponse = given()
                                .spec(ctx.secondSpec)
                                .get("/tasks/{id}", ctx.lastTaskId)
                                .then().extract().response();
        }

        @When("el segundo usuario actualiza la tarea del primero")
        public void elSegundoUsuarioActualizaLaTarea() {
                Allure.addAttachment("Segundo usuario intenta actualizar tarea del primer usuario",
                                "TaskId: " + ctx.lastTaskId);

                ctx.lastResponse = given()
                                .spec(ctx.secondSpec)
                                .body(DataFactory.fullTaskRequest())
                                .put("/tasks/{id}", ctx.lastTaskId)
                                .then().extract().response();
        }

        @When("el segundo usuario elimina la tarea del primero")
        public void elSegundoUsuarioEliminaLaTarea() {
                Allure.addAttachment("Segundo usuario intenta eliminar tarea del primer usuario",
                                "TaskId: " + ctx.lastTaskId);

                ctx.lastResponse = given()
                                .spec(ctx.secondSpec)
                                .delete("/tasks/{id}", ctx.lastTaskId)
                                .then().extract().response();
        }

        @When("se solicita GET \\/tasks sin token")
        public void seSolicitaListadoSinToken() {
                ctx.lastResponse = given()
                                .spec(RestConfig.baseSpec())
                                .get("/tasks")
                                .then().extract().response();

                Allure.addAttachment("Solicitud GET /tasks sin token",
                                "Status Code: " + ctx.lastResponse.getStatusCode());
        }

        @When("envía una petición con token JWT alterado a GET \\/tasks")
        public void enviaPeticionConJwtAlterado() {
                String[] parts = ctx.accessToken.split("\\.");
                // Añade un carácter al payload para invalidar la firma sin romper el formato JWT
                String tamperedToken = parts[0] + "." + parts[1] + "X." + parts[2];

                ctx.lastResponse = given()
                                .spec(RestConfig.baseSpec())
                                .header("Authorization", "Bearer " + tamperedToken)
                                .get("/tasks")
                                .then().extract().response();

                Allure.addAttachment("JWT alterado enviado a GET /tasks",
                                "Token payload modificado (añadido 'X' al payload)\n" +
                                "Status Code: " + ctx.lastResponse.getStatusCode());
        }

        @When("consulta el health check sin token")
        public void consultaElHealthCheckSinToken() {
                ctx.lastResponse = given()
                                .spec(RestConfig.baseSpec())
                                .get("/health")
                                .then().extract().response();

                Allure.addAttachment("GET /health sin token",
                                "Status: " + ctx.lastResponse.getStatusCode() + "\n" +
                                ctx.lastResponse.getBody().asPrettyString());
        }

        // ── Thens ───────────────────────────────────────────────────────────────

        @Then("la tarea tiene status {string}")
        public void laTareaTieneStatus(String expectedStatus) {
                // Agrega al reporte de Allure el status obtenido en la respuesta para tener un
                // registro de los status obtenidos en las pruebas de transición de status
                Allure.addAttachment("Status obtenido en la respuesta",
                                "TaskId: " + ctx.lastResponse.jsonPath().getString("taskId") + "\n" +
                                                "Title: " + ctx.lastResponse.jsonPath().getString("title") + "\n" +
                                                "Status obtenido: " + ctx.lastResponse.jsonPath().getString("status"));

                assertThat(ctx.lastResponse.jsonPath().getString("status")).isEqualTo(expectedStatus);
        }

        @Then("la lista no está vacía")
        public void laListaNoEstaVacia() {
                assertThat(ctx.lastResponse.jsonPath().getList("$")).isNotEmpty();
        }

        @Then("la tarea corresponde a la creada")
        public void laTareaCorrespondeALaCreada() {
                assertThat(ctx.lastResponse.jsonPath().getInt("taskId")).isEqualTo(ctx.lastTaskId);

                // Agrega al reporte de Allure la taskId obtenida en la respuesta para tener un
                // registro de las tareas obtenidas en las pruebas de obtención de tarea por ID
                Allure.addAttachment("Tarea obtenida en la respuesta",
                                "TaskId: " + String.valueOf(ctx.lastResponse.jsonPath().getInt("taskId")) + "\n" +
                                                "Title: " + ctx.lastResponse.jsonPath().getString("title"));
        }

        @Then("la tarea tiene título {string}")
        public void laTareaTieneTitulo(String expectedTitle) {
                Allure.addAttachment("Verificando titulo de tarea",
                                "Titulo esperado: " + expectedTitle + "\n" +
                                                "Titulo obtenido: " + ctx.lastResponse.jsonPath().getString("title"));

                assertThat(ctx.lastResponse.jsonPath().getString("title")).isEqualTo(expectedTitle);
        }

        @Then("la tarea tiene los datos correctos")
        public void laTareaTieneLosDatosCorrectos() {
                // Agrega al reporte de Allure los datos obtenidos en la respuesta para tener un
                // registro de las tareas creadas y sus detalles en las pruebas de creación de
                // tareas completas
                Allure.addAttachment("Datos de la tarea obtenidos en la respuesta",
                                "Título: " + lastRequest.getTitle() + "\n" +
                                                "Estimated Minutes: " + lastRequest.getEstimatedMinutes());

                assertThat(ctx.lastResponse.jsonPath().getString("title")).isEqualTo(lastRequest.getTitle());
                assertThat(ctx.lastResponse.jsonPath().getInt("estimatedMinutes"))
                                .isEqualTo(lastRequest.getEstimatedMinutes());
        }

        @Then("la lista no contiene tareas con status {string}")
        public void laListaNoContieneTareasConStatus(String forbiddenStatus) {
                List<String> statuses = ctx.lastResponse.jsonPath().getList("status", String.class);
                Allure.addAttachment("Validación: status prohibido en listado",
                                "Status prohibido: " + forbiddenStatus + "\n" +
                                                "Statuses obtenidos: " + statuses);
                assertThat(statuses).doesNotContain(forbiddenStatus);
        }

        @Then("la tarea tiene targetDate de hoy")
        public void laTareaTieneTargetDateDeHoy() {
                String expectedDate = LocalDate.now().toString();
                String actualDate = ctx.lastResponse.jsonPath().getString("targetDate");
                Allure.addAttachment("Validación targetDate=today",
                                "Esperado: " + expectedDate + "\nObtenido: " + actualDate);
                assertThat(actualDate).isEqualTo(expectedDate);
        }

        @Then("la tarea ya no existe")
        public void laTareaYaNoExiste() {
                given()
                                .spec(ctx.spec)
                                .get("/tasks/{id}", ctx.lastTaskId)
                                .then()
                                .statusCode(404);

                Allure.addAttachment("Tarea eliminada verificada",
                                "TaskId: " + ctx.lastTaskId + " confirmado como eliminado (404)");
        }
}
