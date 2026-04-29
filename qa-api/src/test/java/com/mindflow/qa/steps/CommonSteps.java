package com.mindflow.qa.steps;

import com.mindflow.qa.context.ScenarioContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.qameta.allure.Allure;

import static org.assertj.core.api.Assertions.assertThat;

public class CommonSteps {

    private final ScenarioContext ctx;

    public CommonSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Given("el usuario está autenticado")
    public void elUsuarioEstaAutenticado() {
        Allure.addAttachment("Estado de autenticacion",
                "El usuario se ha autenticado correctamente y tiene un accessToken valido.");

        assertThat(ctx.accessToken).isNotNull();
    }

    @Then("la respuesta es {int}")
    public void laRespuestaEs(int expectedStatus) {
        Allure.addAttachment("Status Code de la respuesta",
                "Esperado: " + expectedStatus + "\n" +
                        "Obtenido: " + ctx.lastResponse.getStatusCode() + "\n" +
                        "Body: " + ctx.lastResponse.getBody().asString());

        assertThat(ctx.lastResponse.getStatusCode()).isEqualTo(expectedStatus);
    }

    @Then("la respuesta contiene el campo {string} con valor {string}")
    public void laRespuestaContieneElCampoConValor(String field, String expectedValue) {
        String actual = ctx.lastResponse.jsonPath().getString(field);

        Allure.addAttachment("Validación de campo en body",
                "Campo: " + field + "\n" +
                        "Esperado: " + expectedValue + "\n" +
                        "Obtenido: " + actual);

        assertThat(actual).isEqualTo(expectedValue);
    }
}
