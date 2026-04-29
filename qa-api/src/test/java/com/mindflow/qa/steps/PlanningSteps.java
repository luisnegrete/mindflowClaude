package com.mindflow.qa.steps;

import com.mindflow.qa.config.RestConfig;
import com.mindflow.qa.context.ScenarioContext;
import com.mindflow.qa.helpers.AuthHelper;
import com.mindflow.qa.helpers.TaskHelper;
import com.mindflow.qa.models.request.RegisterRequest;
import com.mindflow.qa.models.response.AuthResponse;
import com.mindflow.qa.models.response.TaskResponse;
import com.mindflow.qa.utils.DataFactory;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.qameta.allure.Allure;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;

public class PlanningSteps {
    private final ScenarioContext ctx;

    public PlanningSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Given("existe al menos una tarea asignada a la semana de planificación actual")
    public void existeAlMenosUnaTareaAsignadaALaSemanaDePlanificacionActual() {
        ctx.currentWeekStart = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                .toString();

        TaskResponse task = TaskHelper.createRawTask(ctx.spec);
        ctx.lastTaskId = task.getTaskId();

        Allure.addAttachment("Tarea asignada a semana de planificación actual",
                "TaskId: " + task.getTaskId() + "\n" +
                        "WeekStart calculado: " + ctx.currentWeekStart);

        given()
                .spec(ctx.spec)
                .body(Map.of("weekDate", ctx.currentWeekStart))
                .put("/planning/tasks/{id}/week", ctx.lastTaskId)
                .then().extract().response();
    }

    @When("se consulta el contenedor semanal de la semana de planificación actual")
    public void seConsultaElContenedorSemanalDeLaSemanaDePlanificacionActual() {
        Allure.addAttachment("Consultando contenedor semanal", "weekStart: " + ctx.currentWeekStart);

        ctx.lastResponse = given()
                .spec(ctx.spec)
                .queryParam("date", ctx.currentWeekStart)
                .get("/planning/week")
                .then().extract().response();
    }

    @Then("el contenedor semanal tiene el weekStart y weekEnd de la semana de planificación actual")
    public void elContenedorSemanalTieneElWeekStartYWeekEnd() {
        String expectedWeekEnd = LocalDate.parse(ctx.currentWeekStart).plusDays(6).toString();
        String actualWeekStart = ctx.lastResponse.jsonPath().getString("weekStart");
        String actualWeekEnd   = ctx.lastResponse.jsonPath().getString("weekEnd");

        Allure.addAttachment("Validación de weekStart y weekEnd",
                "weekStart esperado: " + ctx.currentWeekStart + " — obtenido: " + actualWeekStart + "\n" +
                        "weekEnd esperado:   " + expectedWeekEnd   + " — obtenido: " + actualWeekEnd);

        assertThat(actualWeekStart).isEqualTo(ctx.currentWeekStart);
        assertThat(actualWeekEnd).isEqualTo(expectedWeekEnd);
    }

    @When("se consulta el contenedor semanal de una semana sin tareas")
    public void seConsultaElContenedorSemanalDeUnaSemanaVacia() {
        String emptyWeek = LocalDate.now()
                .plusYears(5)
                .with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY))
                .toString();

        Allure.addAttachment("Consultando semana garantizada vacía", "date: " + emptyWeek);

        ctx.lastResponse = given()
                .spec(ctx.spec)
                .queryParam("date", emptyWeek)
                .get("/planning/week")
                .then().extract().response();
    }

    @Then("el contenedor semanal está vacío")
    public void elContenedorSemanalEstaVacio() {
        int totalTasks = ctx.lastResponse.jsonPath().getInt("totalTasks");
        var tasks = ctx.lastResponse.jsonPath().getList("tasks");

        Allure.addAttachment("Validación contenedor vacío",
                "totalTasks: " + totalTasks + "\n" +
                        "tasks.size: " + (tasks == null ? "null" : tasks.size()));

        assertThat(totalTasks).isZero();
        assertThat(tasks).isEmpty();
    }

    @When("se asigna la tarea a la semana de planificación actual")
    public void asignarTareaASemanaDePlanificacion() {
        // Calcula la fecha del lunes de la semana siguiente
        String weekDate = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                .toString();

        Allure.addAttachment("Asignando tarea a semana de planificación",
                "TaskId: " + ctx.lastTaskId + "\n" +
                        "WeekDate (lunes): " + weekDate);

        ctx.lastResponse = given()
                .spec(ctx.spec)
                .body(Map.of("weekDate", weekDate))
                .put("/planning/tasks/{id}/week", ctx.lastTaskId)
                .then().extract().response();
    }

    @When("se asigna nuevamente la tarea a la semana siguiente")
    public void asignarTareaASemanaSiguiente() {
        // Calcula la fecha del lunes de la semana siguiente
        String weekDate = LocalDate.now().plusDays(7)
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                .toString();

        Allure.addAttachment("Asignando tarea a semana siguiente",
                "TaskId: " + ctx.lastTaskId + "\n" +
                        "WeekDate (lunes): " + weekDate);

        ctx.lastResponse = given()
                .spec(ctx.spec)
                .body(Map.of("weekDate", weekDate))
                .put("/planning/tasks/{id}/week", ctx.lastTaskId)
                .then().extract().response();
    }

    @When("se asigna la tarea a la semana actual pero con targetDate de la semana siguiente")
    public void asignarTareaASemanaActualConTargetDateDeLaSemanaSiguiente() {
        // Calcula la fecha del lunes de la semana siguiente
        String weekDate = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                .toString();

        String targetDate = LocalDate.now().plusDays(7)
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                .toString();

        Allure.addAttachment("Asignando tarea a semana siguiente",
                "TaskId: " + ctx.lastTaskId + "\n" +
                        "WeekDate (lunes): " + weekDate + "\n" +
                        "TargetDate: " + targetDate);

        ctx.lastResponse = given()
                .spec(ctx.spec)
                .body(Map.of("weekDate", weekDate, "targetDate", targetDate))
                .put("/planning/tasks/{id}/week", ctx.lastTaskId)
                .then().extract().response();
    }

    // ── Overdue & Defer — Givens ─────────────────────────────────────────────

    @Given("una tarea rezagada en status {string}")
    public void unaTareaRezagadaEnStatus(String status) {
        String lastMonday = LocalDate.now()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).minusWeeks(1)
                .toString();

        TaskResponse task = TaskHelper.createRawTask(ctx.spec);
        ctx.lastTaskId = task.getTaskId();

        given().spec(ctx.spec)
                .body(Map.of("weekDate", lastMonday, "targetDate", lastMonday))
                .put("/planning/tasks/{id}/week", ctx.lastTaskId)
                .then().extract().response();

        switch (status) {
            case "IN_PROGRESS" -> TaskHelper.transitionTo(ctx.spec, ctx.lastTaskId, "IN_PROGRESS");
            case "PAUSED" -> {
                TaskHelper.transitionTo(ctx.spec, ctx.lastTaskId, "IN_PROGRESS");
                TaskHelper.transitionTo(ctx.spec, ctx.lastTaskId, "PAUSED");
            }
            case "PENDING" -> { /* RAW → PENDING automático al asignar semana */ }
            default -> throw new IllegalArgumentException("Status no soportado para tarea rezagada: " + status);
        }

        Allure.addAttachment("Tarea rezagada",
                "TaskId: " + ctx.lastTaskId + "\n" +
                        "Status: " + status + "\n" +
                        "PlanningWeek: " + lastMonday);
    }

    @Given("una tarea rezagada diferida en el sistema")
    public void unaTareaRezagadaDiferidaEnElSistema() {
        String lastMonday = LocalDate.now()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).minusWeeks(1)
                .toString();

        TaskResponse task = TaskHelper.createRawTask(ctx.spec);
        ctx.lastTaskId = task.getTaskId();

        given().spec(ctx.spec)
                .body(Map.of("weekDate", lastMonday, "targetDate", lastMonday))
                .put("/planning/tasks/{id}/week", ctx.lastTaskId)
                .then().extract().response();

        Response deferResponse = given().spec(ctx.spec)
                .post("/planning/tasks/{id}/defer", ctx.lastTaskId)
                .then().extract().response();

        ctx.clonedTaskId = deferResponse.jsonPath().getInt("taskId");

        Allure.addAttachment("Tarea rezagada diferida",
                "OriginalId: " + ctx.lastTaskId + "\n" +
                        "ClonId: " + ctx.clonedTaskId);
    }

    @Given("dos usuarios con tareas rezagadas")
    public void dosUsuariosConTareasRezagadas() {
        String lastMonday = LocalDate.now()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).minusWeeks(1)
                .toString();

        TaskResponse taskA = TaskHelper.createRawTask(ctx.spec);
        ctx.lastTaskId = taskA.getTaskId();
        given().spec(ctx.spec)
                .body(Map.of("weekDate", lastMonday, "targetDate", lastMonday))
                .put("/planning/tasks/{id}/week", ctx.lastTaskId)
                .then().extract().response();

        RegisterRequest regB = DataFactory.uniqueRegisterRequest();
        AuthResponse authB = AuthHelper.registerAndLogin(regB);
        ctx.secondSpec = RestConfig.authenticatedSpec(authB.getAccessToken());

        TaskResponse taskB = TaskHelper.createRawTask(ctx.secondSpec);
        ctx.secondTaskId = taskB.getTaskId();
        given().spec(ctx.secondSpec)
                .body(Map.of("weekDate", lastMonday, "targetDate", lastMonday))
                .put("/planning/tasks/{id}/week", ctx.secondTaskId)
                .then().extract().response();

        Allure.addAttachment("Dos usuarios con tareas rezagadas",
                "User-A taskId: " + ctx.lastTaskId + "\n" +
                        "User-B taskId: " + ctx.secondTaskId);
    }

    @Given("dos usuarios autenticados con una tarea rezagada del segundo usuario")
    public void dosUsuariosConUnaTareaRezagadaDelSegundoUsuario() {
        String lastMonday = LocalDate.now()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).minusWeeks(1)
                .toString();

        RegisterRequest regB = DataFactory.uniqueRegisterRequest();
        AuthResponse authB = AuthHelper.registerAndLogin(regB);
        ctx.secondSpec = RestConfig.authenticatedSpec(authB.getAccessToken());

        TaskResponse taskB = TaskHelper.createRawTask(ctx.secondSpec);
        ctx.secondTaskId = taskB.getTaskId();
        given().spec(ctx.secondSpec)
                .body(Map.of("weekDate", lastMonday, "targetDate", lastMonday))
                .put("/planning/tasks/{id}/week", ctx.secondTaskId)
                .then().extract().response();

        Allure.addAttachment("Tarea rezagada del segundo usuario",
                "User-B taskId: " + ctx.secondTaskId);
    }

    @Given("existen tareas con status IN_PROGRESS y PAUSED")
    public void existenTareasConStatusINPROGRESSyPAUSED() {
        String lastMonday = LocalDate.now()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).minusWeeks(1)
                .toString();

        TaskResponse inProgress = TaskHelper.createRawTask(ctx.spec);
        given().spec(ctx.spec)
                .body(Map.of("weekDate", lastMonday, "targetDate", lastMonday))
                .put("/planning/tasks/{id}/week", inProgress.getTaskId())
                .then().extract().response();
        TaskHelper.transitionTo(ctx.spec, inProgress.getTaskId(), "IN_PROGRESS");

        TaskResponse paused = TaskHelper.createRawTask(ctx.spec);
        given().spec(ctx.spec)
                .body(Map.of("weekDate", lastMonday, "targetDate", lastMonday))
                .put("/planning/tasks/{id}/week", paused.getTaskId())
                .then().extract().response();
        TaskHelper.transitionTo(ctx.spec, paused.getTaskId(), "IN_PROGRESS");
        TaskHelper.transitionTo(ctx.spec, paused.getTaskId(), "PAUSED");

        Allure.addAttachment("Tareas para Smart Pick",
                "IN_PROGRESS taskId: " + inProgress.getTaskId() + "\n" +
                        "PAUSED taskId: " + paused.getTaskId());
    }

    @Given("existen tareas en distintos estados para Smart Pick")
    public void existenTareasEnDistintosEstadosParaSmartPick() {
        String lastMonday = LocalDate.now()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).minusWeeks(1)
                .toString();
        String nextMonday = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                .toString();

        TaskResponse paused = TaskHelper.createRawTask(ctx.spec);
        given().spec(ctx.spec)
                .body(Map.of("weekDate", lastMonday, "targetDate", lastMonday))
                .put("/planning/tasks/{id}/week", paused.getTaskId())
                .then().extract().response();
        TaskHelper.transitionTo(ctx.spec, paused.getTaskId(), "IN_PROGRESS");
        TaskHelper.transitionTo(ctx.spec, paused.getTaskId(), "PAUSED");

        TaskResponse inProgress = TaskHelper.createRawTask(ctx.spec);
        given().spec(ctx.spec)
                .body(Map.of("weekDate", lastMonday, "targetDate", lastMonday))
                .put("/planning/tasks/{id}/week", inProgress.getTaskId())
                .then().extract().response();
        TaskHelper.transitionTo(ctx.spec, inProgress.getTaskId(), "IN_PROGRESS");

        TaskResponse pendingNoDate = TaskHelper.createRawTask(ctx.spec);
        given().spec(ctx.spec)
                .body(Map.of("weekDate", nextMonday))
                .put("/planning/tasks/{id}/week", pendingNoDate.getTaskId())
                .then().extract().response();

        Allure.addAttachment("Tareas para Smart Pick ordenamiento",
                "PAUSED: " + paused.getTaskId() + "\n" +
                        "IN_PROGRESS: " + inProgress.getTaskId() + "\n" +
                        "PENDING(sin fecha): " + pendingNoDate.getTaskId());
    }

    @Given("existen 3 tareas no negociables para hoy")
    public void existen3TareasNoNegociablesParaHoy() {
        String today = LocalDate.now().toString();
        for (int i = 1; i <= 3; i++) {
            given().spec(ctx.spec)
                    .body(Map.of("title", "NN tarea " + i, "isNonNegotiable", true, "targetDate", today))
                    .post("/tasks")
                    .then().extract().response();
        }
        Allure.addAttachment("3 tareas No Negociables creadas", "targetDate: " + today);
    }

    @Given("el clon se asigna a una semana anterior")
    public void elClonSeAsignaAUnaSemanaAnterior() {
        String lastMonday = LocalDate.now()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).minusWeeks(1)
                .toString();

        given().spec(ctx.spec)
                .body(Map.of("weekDate", lastMonday, "targetDate", lastMonday))
                .put("/planning/tasks/{id}/week", ctx.clonedTaskId)
                .then().extract().response();

        Allure.addAttachment("Clon asignado a semana anterior",
                "ClonId: " + ctx.clonedTaskId + "\n" + "WeekDate: " + lastMonday);
    }

    // ── Overdue & Defer — Whens ───────────────────────────────────────────────

    @When("se consulta el smart pick")
    public void seConsultaElSmartPick() {
        ctx.lastResponse = given()
                .spec(ctx.spec)
                .get("/planning/smart-pick")
                .then().extract().response();
    }

    @When("se consulta el listado overdue")
    public void seConsultaElListadoOverdue() {
        ctx.lastResponse = given()
                .spec(ctx.spec)
                .get("/planning/overdue")
                .then().extract().response();
    }

    @When("se difiere la tarea")
    public void seDifiereLaTarea() {
        ctx.lastResponse = given()
                .spec(ctx.spec)
                .post("/planning/tasks/{id}/defer", ctx.lastTaskId)
                .then().extract().response();
    }

    @When("se difiere la tarea del segundo usuario")
    public void seDifiereLaTareaDelSegundoUsuario() {
        ctx.lastResponse = given()
                .spec(ctx.spec)
                .post("/planning/tasks/{id}/defer", ctx.secondTaskId)
                .then().extract().response();
    }

    @When("se solicita el clon de la tarea diferida")
    public void seSolicitaElClonDeLaTareaDiferida() {
        ctx.lastResponse = given()
                .spec(ctx.spec)
                .get("/tasks/{id}", ctx.clonedTaskId)
                .then().extract().response();
    }

    @When("lista sus tareas con status {string}")
    public void listaSusTareasConStatus(String status) {
        ctx.lastResponse = given()
                .spec(ctx.spec)
                .queryParam("status", status)
                .get("/tasks")
                .then().extract().response();
    }

    @When("se difiere el clon")
    public void seDiereElClon() {
        ctx.lastTaskId = ctx.clonedTaskId;
        ctx.lastResponse = given()
                .spec(ctx.spec)
                .post("/planning/tasks/{id}/defer", ctx.clonedTaskId)
                .then().extract().response();
    }

    @When("se asigna el clon diferido a la semana de planificación actual")
    public void seAsignaElClonDiferidoALaSemanaDePlanificacionActual() {
        ctx.currentWeekStart = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                .toString();

        Allure.addAttachment("Asignando clon a semana de planificación actual",
                "ClonId: " + ctx.clonedTaskId + "\n" +
                        "WeekDate (lunes): " + ctx.currentWeekStart);

        ctx.lastResponse = given()
                .spec(ctx.spec)
                .body(Map.of("weekDate", ctx.currentWeekStart))
                .put("/planning/tasks/{id}/week", ctx.clonedTaskId)
                .then().extract().response();
    }

    @When("crea una tarea no negociable para hoy")
    public void creaUnaTareaNoNegociableParaHoy() {
        String today = LocalDate.now().toString();
        ctx.lastResponse = given()
                .spec(ctx.spec)
                .body(Map.of("title", "Cuarta tarea NN", "isNonNegotiable", true, "targetDate", today))
                .post("/tasks")
                .then().extract().response();
    }

    // ── Overdue & Defer — Thens ───────────────────────────────────────────────

    @Then("el smart pick devuelve sugerencias")
    public void elSmartPickDevuelveSugerencias() {
        var suggestions = ctx.lastResponse.jsonPath().getList("suggestions");
        Allure.addAttachment("Smart Pick suggestions", "size: " + (suggestions == null ? "null" : suggestions.size()));
        assertThat(suggestions).isNotNull();
    }

    @Then("el listado overdue no está vacío")
    public void elListadoOverdueNoEstaVacio() {
        List<?> list = ctx.lastResponse.jsonPath().getList("$");
        Allure.addAttachment("Overdue list size", String.valueOf(list == null ? 0 : list.size()));
        assertThat(list).isNotEmpty();
    }

    @Then("el listado overdue está vacío")
    public void elListadoOverdueEstaVacio() {
        List<?> list = ctx.lastResponse.jsonPath().getList("$");
        Allure.addAttachment("Overdue list (debe estar vacío)", String.valueOf(list == null ? 0 : list.size()));
        assertThat(list).isEmpty();
    }

    @Then("el listado overdue no contiene tareas de otros usuarios")
    public void elListadoOverdueNoConteneTareasDeOtrosUsuarios() {
        List<Integer> taskIds = ctx.lastResponse.jsonPath().getList("taskId", Integer.class);
        Allure.addAttachment("Validación aislamiento overdue",
                "taskIds obtenidos: " + taskIds + "\n" +
                        "taskId User-B (no debe aparecer): " + ctx.secondTaskId);
        assertThat(taskIds).doesNotContain(ctx.secondTaskId);
    }

    @Then("se creó un clon con status {string} y parentTaskId correcto")
    public void seCreoUnClonConStatusYParentTaskIdCorrecto(String expectedStatus) {
        String cloneStatus = ctx.lastResponse.jsonPath().getString("status");
        Integer parentId = ctx.lastResponse.jsonPath().getInt("parentTaskId");
        ctx.clonedTaskId = ctx.lastResponse.jsonPath().getInt("taskId");

        Allure.addAttachment("Validación clon",
                "taskId clon: " + ctx.clonedTaskId + "\n" +
                        "status: " + cloneStatus + " (esperado: " + expectedStatus + ")\n" +
                        "parentTaskId: " + parentId + " (esperado: " + ctx.lastTaskId + ")");

        assertThat(cloneStatus).isEqualTo(expectedStatus);
        assertThat(parentId).isEqualTo(ctx.lastTaskId);
    }

    @Then("el parentTaskId del clon apunta a la tarea original")
    public void elParentTaskIdDelClonApuntaAlOriginal() {
        Integer parentId = ctx.lastResponse.jsonPath().getInt("parentTaskId");
        Allure.addAttachment("Validación parentTaskId",
                "parentTaskId obtenido: " + parentId + "\n" +
                        "original taskId esperado: " + ctx.lastTaskId);
        assertThat(parentId).isEqualTo(ctx.lastTaskId);
    }

    @Then("la tarea original está en DEFERRED y el clon en RAW")
    public void laTareaOriginalEstaEnDEFERREDYElClonEnRAW() {
        String originalStatus = given().spec(ctx.spec)
                .get("/tasks/{id}", ctx.lastTaskId)
                .then().extract().response()
                .jsonPath().getString("status");

        String cloneStatus = given().spec(ctx.spec)
                .get("/tasks/{id}", ctx.clonedTaskId)
                .then().extract().response()
                .jsonPath().getString("status");

        Allure.addAttachment("Validación atomicidad defer",
                "Original (" + ctx.lastTaskId + "): " + originalStatus + "\n" +
                        "Clon (" + ctx.clonedTaskId + "): " + cloneStatus);

        assertThat(originalStatus).isEqualTo("DEFERRED");
        assertThat(cloneStatus).isEqualTo("RAW");
    }

    @Then("el clon aparece en el listado de tareas")
    public void elClonApareceEnElListadoDeTareas() {
        List<Integer> taskIds = ctx.lastResponse.jsonPath().getList("taskId", Integer.class);
        Allure.addAttachment("Validación clon en listado",
                "clonedTaskId buscado: " + ctx.clonedTaskId + "\n" +
                        "taskIds en listado: " + taskIds);
        assertThat(taskIds).contains(ctx.clonedTaskId);
    }

    @Then("la tarea original no aparece en el listado overdue")
    public void laTareaOriginalNoApareceEnElListadoOverdue() {
        List<Integer> taskIds = ctx.lastResponse.jsonPath().getList("taskId", Integer.class);
        Allure.addAttachment("Validación original eliminado de overdue",
                "lastTaskId: " + ctx.lastTaskId + "\n" +
                        "taskIds en overdue: " + taskIds);
        assertThat(taskIds).doesNotContain(ctx.lastTaskId);
    }

    @Then("el smart pick incluye tareas IN_PROGRESS y PAUSED")
    public void elSmartPickIncluyeTareasINPROGRESSyPAUSED() {
        List<String> statuses = ctx.lastResponse.jsonPath().getList("suggestions.status", String.class);
        Allure.addAttachment("Smart Pick statuses", String.valueOf(statuses));
        assertThat(statuses).contains("IN_PROGRESS", "PAUSED");
    }

    @Then("el clon aparece en el contenedor semanal")
    public void elClonApareceEnElContenedorSemanal() {
        List<Integer> taskIds = ctx.lastResponse.jsonPath().getList("tasks.taskId", Integer.class);
        Allure.addAttachment("Validación clon en contenedor semanal",
                "clonedTaskId buscado: " + ctx.clonedTaskId + "\n" +
                        "taskIds en contenedor: " + taskIds);
        assertThat(taskIds)
                .as("El contenedor semanal debe incluir el clon con id=" + ctx.clonedTaskId)
                .contains(ctx.clonedTaskId);
    }

    @Then("el smart pick devuelve sugerencias en orden correcto de prioridad")
    public void elSmartPickDevuelveSugerenciasEnOrdenCorrectoDePrioridad() {
        List<String> statuses = ctx.lastResponse.jsonPath().getList("suggestions.status", String.class);
        Allure.addAttachment("Smart Pick orden de prioridad", String.valueOf(statuses));

        assertThat(statuses).isNotEmpty();
        int pausedIdx = statuses.indexOf("PAUSED");
        int inProgressIdx = statuses.indexOf("IN_PROGRESS");
        if (pausedIdx >= 0 && inProgressIdx >= 0) {
            assertThat(pausedIdx)
                    .as("PAUSED debe aparecer antes que IN_PROGRESS")
                    .isLessThan(inProgressIdx);
        }
    }

}
