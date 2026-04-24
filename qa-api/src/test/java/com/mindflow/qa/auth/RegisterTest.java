package com.mindflow.qa.auth;

import com.mindflow.qa.config.RestConfig;
import com.mindflow.qa.models.request.RegisterRequest;
import com.mindflow.qa.utils.DataFactory;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Feature("Auth")
@DisplayName("POST /auth/register")
class RegisterTest {

    @Test
    @Story("Happy path")
    @DisplayName("Registro exitoso con datos válidos devuelve 201 y tokens")
    void register_validData_returns201WithTokens() {
        RegisterRequest req = DataFactory.uniqueRegisterRequest();

        given()
                .spec(RestConfig.baseSpec())
                .body(req)
                .post("/auth/register")
                .then()
                .statusCode(201)
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue())
                .body("tokenType", equalTo("Bearer"))
                .body("email", equalTo(req.getEmail()))
                .body("username", equalTo(req.getUsername()));
    }

    @Test
    @Story("Error — email duplicado")
    @DisplayName("Registro con email ya registrado devuelve 409")
    void register_duplicateEmail_returns409() {
        RegisterRequest req = DataFactory.uniqueRegisterRequest();
        given().spec(RestConfig.baseSpec()).body(req).post("/auth/register");

        given()
                .spec(RestConfig.baseSpec())
                .body(req)
                .post("/auth/register")
                .then()
                .statusCode(409);
    }

    @Test
    @Story("Validación — email inválido")
    @DisplayName("Registro con email mal formado devuelve 400")
    void register_invalidEmail_returns400() {
        RegisterRequest req = RegisterRequest.builder()
                .username("testuser")
                .email("not-an-email")
                .password("Test1234!")
                .build();

        given()
                .spec(RestConfig.baseSpec())
                .body(req)
                .post("/auth/register")
                .then()
                .statusCode(400);
    }

    @Test
    @Story("Validación — contraseña corta")
    @DisplayName("Registro con contraseña menor a 8 caracteres devuelve 400")
    void register_shortPassword_returns400() {
        RegisterRequest req = RegisterRequest.builder()
                .username("testuser")
                .email("valid+" + System.currentTimeMillis() + "@mindflow.dev")
                .password("abc")
                .build();

        given()
                .spec(RestConfig.baseSpec())
                .body(req)
                .post("/auth/register")
                .then()
                .statusCode(400);
    }
}
