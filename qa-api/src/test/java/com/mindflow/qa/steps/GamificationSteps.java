package com.mindflow.qa.steps;

import com.mindflow.qa.context.ScenarioContext;
import com.mindflow.qa.helpers.DbFixtureHelper;
import com.mindflow.qa.helpers.TaskHelper;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.qameta.allure.Allure;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

public class GamificationSteps {

    private final ScenarioContext ctx;

    public GamificationSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    // ── Givens — API automatable ─────────────────────────────────────────────

    @Given("una tarea no negociable en status {string}")
    public void unaTareaNoNegociableEnStatus(String status) {
        // POST /tasks crea en PENDING directamente
        var response = given().spec(ctx.spec)
                .body(Map.of("title", "Tarea NN test", "isNonNegotiable", true))
                .post("/tasks")
                .then().statusCode(201).extract().response();
        ctx.lastTaskId = response.jsonPath().getInt("taskId");

        if ("IN_PROGRESS".equals(status) || "COMPLETED".equals(status)) {
            TaskHelper.transitionTo(ctx.spec, ctx.lastTaskId, "IN_PROGRESS");
        }
        if ("COMPLETED".equals(status)) {
            TaskHelper.transitionTo(ctx.spec, ctx.lastTaskId, "COMPLETED");
        }

        Allure.addAttachment("Tarea NN creada",
                "TaskId: " + ctx.lastTaskId + " | status destino: " + status);
    }

    // ── Givens — requieren preparación de BD (TODO) ──────────────────────────

    @Given("el usuario tiene racha activa del día anterior")
    public void elUsuarioTieneRachaActivaDelDiaAnterior() {
        DbFixtureHelper.setStreakActive(ctx.userId);
        Allure.addAttachment("Fixture BD — racha activa",
                "userId=" + ctx.userId + " | last_streak_date=ayer, streak_count=1");
    }

    @Given("el usuario está cerca del umbral de subida de nivel")
    public void elUsuarioEstaCercaDelUmbralDeSubidaDeNivel() {
        DbFixtureHelper.setNearLevelUp(ctx.userId);
        Allure.addAttachment("Fixture BD — cerca de nivel up",
                "userId=" + ctx.userId + " | experience_points=195 (umbral nivel 2 = 200)");
    }

    @Given("el usuario tiene racha activa rota")
    public void elUsuarioTieneRachaActivaRota() {
        DbFixtureHelper.setBrokenStreak(ctx.userId);
        Allure.addAttachment("Fixture BD — racha rota",
                "userId=" + ctx.userId + " | streak_count=2, last_streak_date=anteayer");
    }

    @Given("el usuario tiene racha de un único día rota")
    public void elUsuarioTieneRachaDeUnUnicoDiaRota() {
        DbFixtureHelper.setSingleDayBrokenStreak(ctx.userId);
        Allure.addAttachment("Fixture BD — primer día roto",
                "userId=" + ctx.userId + " | streak_count=1, last_streak_date=anteayer");
    }

    @Given("el usuario tiene XP bajo y racha activa rota")
    public void elUsuarioTieneXPBajoYRachaActivaRota() {
        DbFixtureHelper.setLowXpBrokenStreak(ctx.userId);
        Allure.addAttachment("Fixture BD — XP bajo + racha rota",
                "userId=" + ctx.userId + " | experience_points=5, streak_count=2, last_streak_date=anteayer");
    }

    @Given("el usuario está en nivel 2 con XP cerca del umbral mínimo y racha rota")
    public void elUsuarioEstaEnNivel2ConXPCercaDelUmbralMinimoYRachaRota() {
        DbFixtureHelper.setLevel2NearMinBrokenStreak(ctx.userId);
        Allure.addAttachment("Fixture BD — nivel 2 + XP bajo + racha rota",
                "userId=" + ctx.userId + " | level=2, experience_points=195, streak_count=2, last_streak_date=anteayer");
    }

    @Given("el usuario en nivel 1 con racha activa rota")
    public void elUsuarioEnNivel1ConRachaActivaRota() {
        DbFixtureHelper.setLevel1BrokenStreak(ctx.userId);
        Allure.addAttachment("Fixture BD — nivel 1 + racha rota",
                "userId=" + ctx.userId + " | level=1, streak_count=2, last_streak_date=anteayer");
    }

    @Given("el usuario tiene un evento XP_PENALTY en su historial")
    public void elUsuarioTieneUnEventoXPPenaltyEnSuHistorial() {
        DbFixtureHelper.insertXpPenaltyEvent(ctx.userId);
        Allure.addAttachment("Fixture BD — evento XP_PENALTY insertado",
                "userId=" + ctx.userId + " | event_type=XP_PENALTY, points_earned=-10");
    }

    // ── Whens ────────────────────────────────────────────────────────────────

    @When("consulta el resumen de gamificación")
    public void consultaElResumenDeGamificacion() {
        ctx.lastResponse = given()
                .spec(ctx.spec)
                .get("/gamification/summary")
                .then().extract().response();

        Allure.addAttachment("Resumen de gamificación",
                "Status: " + ctx.lastResponse.getStatusCode() + "\n" +
                        ctx.lastResponse.getBody().asPrettyString());
    }

    // ── Thens ────────────────────────────────────────────────────────────────

    @Then("el resumen tiene level 1 y experiencePoints 0 y streakCount 0")
    public void elResumenTieneEstadoInicial() {
        int level   = ctx.lastResponse.jsonPath().getInt("level");
        int xp      = ctx.lastResponse.jsonPath().getInt("experiencePoints");
        int streak  = ctx.lastResponse.jsonPath().getInt("streakCount");

        Allure.addAttachment("Validación estado inicial",
                "level=" + level + " | XP=" + xp + " | streak=" + streak);

        assertThat(level).isEqualTo(1);
        assertThat(xp).isZero();
        assertThat(streak).isZero();
    }

    @Then("el resumen contiene un evento {string} con pointsEarned {int}")
    public void elResumenContieneEventoConPoints(String eventType, int expectedPoints) {
        List<Map<String, Object>> events = ctx.lastResponse.jsonPath().getList("recentEvents");

        Allure.addAttachment("Validación evento " + eventType,
                "Buscado: eventType=" + eventType + ", pointsEarned=" + expectedPoints + "\n" +
                        "recentEvents: " + events);

        assertThat(events)
                .as("recentEvents debe contener eventType=%s con pointsEarned=%d", eventType, expectedPoints)
                .anyMatch(e -> eventType.equals(e.get("eventType"))
                        && Integer.valueOf(expectedPoints).equals(e.get("pointsEarned")));
    }

    @Then("el resumen contiene el evento {string}")
    public void elResumenContieneElEvento(String eventType) {
        List<Map<String, Object>> events = ctx.lastResponse.jsonPath().getList("recentEvents");

        Allure.addAttachment("Validación presencia evento " + eventType,
                "recentEvents: " + events);

        assertThat(events)
                .as("recentEvents debe contener al menos un evento de tipo " + eventType)
                .anyMatch(e -> eventType.equals(e.get("eventType")));
    }

    @Then("el resumen no contiene eventos {string}")
    public void elResumenNoContieneEventos(String eventType) {
        List<Map<String, Object>> events = ctx.lastResponse.jsonPath().getList("recentEvents");

        Allure.addAttachment("Validación ausencia evento " + eventType,
                "recentEvents: " + events);

        if (events != null) {
            assertThat(events).noneMatch(e -> eventType.equals(e.get("eventType")));
        }
    }

    @Then("el resumen tiene level 1")
    public void elResumenTieneLevel1() {
        int level = ctx.lastResponse.jsonPath().getInt("level");
        Allure.addAttachment("Validación level mínimo", "level obtenido: " + level);
        assertThat(level).isEqualTo(1);
    }

    @Then("el resumen tiene level mayor que 1")
    public void elResumenTieneLevelMayorQue1() {
        int level = ctx.lastResponse.jsonPath().getInt("level");
        Allure.addAttachment("Validación level up", "level obtenido: " + level);
        assertThat(level).isGreaterThan(1);
    }

    @Then("el resumen tiene streakCount {int}")
    public void elResumenTieneStreakCount(int expected) {
        int streak = ctx.lastResponse.jsonPath().getInt("streakCount");
        Allure.addAttachment("Validación streakCount", "esperado=" + expected + " | obtenido=" + streak);
        assertThat(streak).isEqualTo(expected);
    }

    @Then("el resumen tiene streakCount mayor que 1")
    public void elResumenTieneStreakCountMayorQue1() {
        int streak = ctx.lastResponse.jsonPath().getInt("streakCount");
        Allure.addAttachment("Validación streak incrementado", "streakCount: " + streak);
        assertThat(streak).isGreaterThan(1);
    }

    @Then("el resumen tiene experiencePoints mayor o igual a 0")
    public void elResumenTieneExperiencePointsMayorOIgualA0() {
        int xp = ctx.lastResponse.jsonPath().getInt("experiencePoints");
        Allure.addAttachment("Validación XP floor=0", "experiencePoints: " + xp);
        assertThat(xp).isGreaterThanOrEqualTo(0);
    }
}
