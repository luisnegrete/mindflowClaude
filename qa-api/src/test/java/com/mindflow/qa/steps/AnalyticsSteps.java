package com.mindflow.qa.steps;

import com.mindflow.qa.context.ScenarioContext;
import com.mindflow.qa.helpers.TaskHelper;
import com.mindflow.qa.models.request.StopFocusRequest;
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

public class AnalyticsSteps {

    private final ScenarioContext ctx;

    public AnalyticsSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    // ── Givens ─────────────────────────────────────────────────────────────────

    @Given("existe al menos un task_log reciente")
    public void existeAlMenosUnTaskLogReciente() {
        // task_log se genera al detener una sesión de enfoque (POST /focus/stop)
        var task = TaskHelper.createPendingTask(ctx.spec);
        ctx.lastTaskId = task.getTaskId();
        given().spec(ctx.spec).body(Map.of("taskId", ctx.lastTaskId)).post("/focus/start");
        given().spec(ctx.spec)
                .body(StopFocusRequest.builder().cognitiveLoad(3).happinessScore(4).build())
                .post("/focus/stop");
        Allure.addAttachment("Fixture — task_log creado",
                "TaskId: " + ctx.lastTaskId + " | cognitiveLoad=3 | happinessScore=4");
    }

    @Given("existen tareas planificadas en la semana {string}")
    public void existenTareasPlanificadasEnLaSemana(String weekStart) {
        LocalDate date = LocalDate.parse(weekStart);
        var raw = TaskHelper.createRawTask(ctx.spec, DataFactory.taskWithDate(date));
        ctx.lastTaskId = raw.getTaskId();
        Allure.addAttachment("Fixture — tarea planificada",
                "TaskId: " + ctx.lastTaskId + " | targetDate: " + date);
    }

    // ── Whens ──────────────────────────────────────────────────────────────────

    @When("consulta el resumen de productividad")
    public void consultaElResumenDeProductividad() {
        ctx.lastResponse = given()
                .spec(ctx.spec)
                .get("/analytics/summary")
                .then().extract().response();
        Allure.addAttachment("GET /analytics/summary",
                "Status: " + ctx.lastResponse.getStatusCode() + "\n" +
                        ctx.lastResponse.getBody().asPrettyString());
    }

    @When("consulta el weekly con fecha {string}")
    public void consultaElWeeklyConFecha(String date) {
        ctx.lastResponse = given()
                .spec(ctx.spec)
                .queryParam("date", date)
                .get("/analytics/weekly")
                .then().extract().response();
        Allure.addAttachment("GET /analytics/weekly?date=" + date,
                "Status: " + ctx.lastResponse.getStatusCode() + "\n" +
                        ctx.lastResponse.getBody().asPrettyString());
    }

    @When("consulta el flow index")
    public void consultaElFlowIndex() {
        ctx.lastResponse = given()
                .spec(ctx.spec)
                .get("/analytics/flow-index")
                .then().extract().response();
        Allure.addAttachment("GET /analytics/flow-index",
                "Status: " + ctx.lastResponse.getStatusCode() + "\n" +
                        ctx.lastResponse.getBody().asPrettyString());
    }

    @When("consulta las categorías de analytics")
    public void consultaLasCategoriasDeAnalytics() {
        ctx.lastResponse = given()
                .spec(ctx.spec)
                .get("/analytics/categories")
                .then().extract().response();
        Allure.addAttachment("GET /analytics/categories",
                "Status: " + ctx.lastResponse.getStatusCode() + "\n" +
                        ctx.lastResponse.getBody().asPrettyString());
    }

    @When("consulta las sesiones de analytics")
    public void consultaLasSesionesDeAnalytics() {
        ctx.lastResponse = given()
                .spec(ctx.spec)
                .get("/analytics/sessions")
                .then().extract().response();
        Allure.addAttachment("GET /analytics/sessions",
                "Status: " + ctx.lastResponse.getStatusCode() + "\n" +
                        ctx.lastResponse.getBody().asPrettyString());
    }

    // ── Thens ──────────────────────────────────────────────────────────────────

    @Then("el resumen de productividad contiene todos los campos requeridos")
    public void elResumenDeProductividadContieneTodosLosCampos() {
        var jp = ctx.lastResponse.jsonPath();
        assertThat((Object) jp.get("totalTasksCreated")).as("totalTasksCreated presente").isNotNull();
        assertThat((Object) jp.get("totalTasksCompleted")).as("totalTasksCompleted presente").isNotNull();
        assertThat((Object) jp.get("completionRate")).as("completionRate presente").isNotNull();
        assertThat((Object) jp.get("totalFocusMinutes")).as("totalFocusMinutes presente").isNotNull();
        assertThat((Object) jp.get("currentStreak")).as("currentStreak presente").isNotNull();
        assertThat((Object) jp.get("currentLevel")).as("currentLevel presente").isNotNull();
        assertThat((Object) jp.get("experiencePoints")).as("experiencePoints presente").isNotNull();
        assertThat(jp.getInt("currentLevel")).as("currentLevel ≥ 1").isGreaterThanOrEqualTo(1);
        Allure.addAttachment("Campos del summary validados",
                "totalTasksCreated=" + jp.get("totalTasksCreated") +
                " | completionRate=" + jp.get("completionRate") +
                " | currentLevel=" + jp.get("currentLevel"));
    }

    @Then("el resumen de productividad tiene ceros con currentLevel 1")
    public void elResumenDeProductividadTieneCerosConCurrentLevel1() {
        var jp = ctx.lastResponse.jsonPath();
        assertThat(jp.getInt("totalTasksCreated")).as("totalTasksCreated = 0").isZero();
        assertThat(jp.getInt("totalTasksCompleted")).as("totalTasksCompleted = 0").isZero();
        assertThat(jp.getDouble("completionRate")).as("completionRate = 0.0").isZero();
        assertThat(jp.getInt("totalFocusMinutes")).as("totalFocusMinutes = 0").isZero();
        assertThat(jp.getInt("currentStreak")).as("currentStreak = 0").isZero();
        assertThat(jp.getInt("currentLevel")).as("currentLevel = 1").isEqualTo(1);
        assertThat(jp.getInt("experiencePoints")).as("experiencePoints = 0").isZero();
        Allure.addAttachment("Estado inicial validado", "Todos los contadores en 0, currentLevel=1");
    }

    @Then("el weekly contiene los campos de estructura requeridos")
    public void elWeeklyContieneLosCamposDeEstructuraRequeridos() {
        var jp = ctx.lastResponse.jsonPath();
        assertThat((Object) jp.get("weekStart")).as("weekStart presente").isNotNull();
        assertThat((Object) jp.get("planned")).as("planned presente").isNotNull();
        assertThat((Object) jp.get("completed")).as("completed presente").isNotNull();
        assertThat((Object) jp.get("totalPlannedMinutes")).as("totalPlannedMinutes presente").isNotNull();
        assertThat((Object) jp.get("totalFocusMinutes")).as("totalFocusMinutes presente").isNotNull();
        assertThat(jp.getInt("planned")).as("planned ≥ 0").isGreaterThanOrEqualTo(0);
        assertThat(jp.getInt("completed")).as("completed ≥ 0").isGreaterThanOrEqualTo(0);
        Allure.addAttachment("Weekly estructura validada",
                "weekStart=" + jp.get("weekStart") +
                " | planned=" + jp.get("planned") +
                " | completed=" + jp.get("completed"));
    }

    @Then("el flow index contiene los campos requeridos")
    public void elFlowIndexContieneLosCamposRequeridos() {
        var jp = ctx.lastResponse.jsonPath();
        assertThat((Object) jp.get("flowIndex")).as("flowIndex presente").isNotNull();
        assertThat((Object) jp.get("avgFocusMinutes")).as("avgFocusMinutes presente").isNotNull();
        assertThat((Object) jp.get("avgHappinessScore")).as("avgHappinessScore presente").isNotNull();
        assertThat((Object) jp.get("totalSessionsAnalyzed")).as("totalSessionsAnalyzed presente").isNotNull();
        assertThat(jp.getDouble("flowIndex")).as("flowIndex ≥ 0.0").isGreaterThanOrEqualTo(0.0);
        assertThat(jp.getInt("totalSessionsAnalyzed")).as("totalSessionsAnalyzed ≥ 0").isGreaterThanOrEqualTo(0);
        Allure.addAttachment("Flow Index validado",
                "flowIndex=" + jp.get("flowIndex") +
                " | totalSessionsAnalyzed=" + jp.get("totalSessionsAnalyzed"));
    }

    @Then("el listado de categorías incluye el bucket {string}")
    public void elListadoDeCategoriasIncluyeElBucket(String expectedName) {
        List<Map<String, Object>> categories = ctx.lastResponse.jsonPath().getList("$");
        Allure.addAttachment("Categorías recibidas",
                "Total buckets: " + (categories != null ? categories.size() : 0) +
                "\n" + categories);
        assertThat(categories)
                .as("El listado de categorías debe incluir el bucket \"" + expectedName + "\"")
                .anyMatch(c -> expectedName.equals(c.get("name")));
    }

    @Then("el listado de sesiones contiene los campos requeridos")
    public void elListadoDeSesionesContieneLosCamposRequeridos() {
        List<Map<String, Object>> sessions = ctx.lastResponse.jsonPath().getList("$");
        Allure.addAttachment("Sesiones recibidas",
                "Total sesiones: " + (sessions != null ? sessions.size() : 0));
        assertThat(sessions).as("La lista de sesiones no debe ser null").isNotNull();
        if (sessions != null && !sessions.isEmpty()) {
            sessions.forEach(s -> {
                assertThat((Object) s.get("focusMinutes")).as("focusMinutes presente").isNotNull();
                assertThat((Object) s.get("cognitiveLoad")).as("cognitiveLoad presente").isNotNull();
                assertThat((Object) s.get("happinessScore")).as("happinessScore presente").isNotNull();
                int cLoad  = ((Number) s.get("cognitiveLoad")).intValue();
                int hScore = ((Number) s.get("happinessScore")).intValue();
                assertThat(cLoad).as("cognitiveLoad ∈ [1,5]").isBetween(1, 5);
                assertThat(hScore).as("happinessScore ∈ [1,5]").isBetween(1, 5);
            });
        }
    }
}
