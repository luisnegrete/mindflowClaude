package com.mindflow.qa.steps;

import com.mindflow.qa.config.RestConfig;
import com.mindflow.qa.context.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.qameta.allure.Allure;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

public class CategoriesSteps {

    private final ScenarioContext ctx;

    public CategoriesSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("lista las categorías del sistema")
    public void listaLasCategorias() {
        ctx.lastResponse = given()
                .spec(ctx.spec)
                .get("/categories")
                .then().extract().response();

        List<Object> categories = ctx.lastResponse.jsonPath().getList("$");
        Allure.addAttachment("Categorias obtenidas",
                "Total: " + categories.size() + "\n" +
                        "Response Body: " + ctx.lastResponse.getBody().asString());
    }

    @When("lista las categorías sin token")
    public void listaLasCategoriasSinToken() {
        ctx.lastResponse = given()
                .spec(RestConfig.baseSpec())
                .get("/categories")
                .then().extract().response();

        Allure.addAttachment("Solicitud GET /categories sin token",
                "Status Code: " + ctx.lastResponse.getStatusCode());
    }

    @Then("hay al menos una categoría con colorCode hexadecimal")
    public void hayAlMenosUnaCategoriaConColorCode() {
        assertThat(ctx.lastResponse.jsonPath().getList("$")).isNotEmpty();
        String colorCode = ctx.lastResponse.jsonPath().getString("[0].colorCode");

        Allure.addAttachment("Verificando colorCode de categoria",
                "ColorCode obtenido: " + colorCode + "\n" +
                        "Patron esperado: ^#[0-9A-Fa-f]{6}$");

        assertThat(colorCode).matches("^#[0-9A-Fa-f]{6}$");
    }
}
