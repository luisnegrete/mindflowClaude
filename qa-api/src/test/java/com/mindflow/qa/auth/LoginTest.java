package com.mindflow.qa.auth;

import com.mindflow.qa.config.RestConfig;
import com.mindflow.qa.helpers.AuthHelper;
import com.mindflow.qa.models.request.LoginRequest;
import com.mindflow.qa.models.request.RegisterRequest;
import com.mindflow.qa.models.response.AuthResponse;
import com.mindflow.qa.utils.DataFactory;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Feature("Auth")
@DisplayName("POST /auth/login y /auth/refresh")
class LoginTest {

    private RegisterRequest registeredUser;

    @BeforeEach
    void setUp() {
        registeredUser = DataFactory.uniqueRegisterRequest();
        AuthHelper.register(registeredUser);
    }

    @Test
    @Story("Happy path")
    @DisplayName("Login con credenciales correctas devuelve 200 y tokens")
    void login_validCredentials_returns200WithTokens() {
        given()
                .spec(RestConfig.baseSpec())
                .body(DataFactory.loginFrom(registeredUser))
                .post("/auth/login")
                .then()
                .statusCode(200)
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue())
                .body("tokenType", equalTo("Bearer"))
                .body("email", equalTo(registeredUser.getEmail()));
    }

    @Test
    @Story("Error — contraseña incorrecta")
    @DisplayName("Login con contraseña incorrecta devuelve 401")
    void login_wrongPassword_returns401() {
        given()
                .spec(RestConfig.baseSpec())
                .body(LoginRequest.builder()
                        .email(registeredUser.getEmail())
                        .password("WrongPassword!")
                        .build())
                .post("/auth/login")
                .then()
                .statusCode(401);
    }

    @Test
    @Story("Error — email inexistente")
    @DisplayName("Login con email no registrado devuelve 401")
    void login_unknownEmail_returns401() {
        given()
                .spec(RestConfig.baseSpec())
                .body(LoginRequest.builder()
                        .email("nobody@mindflow.dev")
                        .password("Test1234!")
                        .build())
                .post("/auth/login")
                .then()
                .statusCode(401);
    }

    @Test
    @Story("Happy path — refresh")
    @DisplayName("Refresh con refreshToken válido devuelve nuevos tokens")
    void refresh_validToken_returnsNewTokens() {
        AuthResponse auth = AuthHelper.login(DataFactory.loginFrom(registeredUser));

        given()
                .spec(RestConfig.baseSpec())
                .body(LoginRequest.builder().build())
                .header("Authorization", "Bearer " + auth.getRefreshToken())
                .post("/auth/refresh")
                .then()
                .statusCode(200)
                .body("accessToken", notNullValue());
    }
}
