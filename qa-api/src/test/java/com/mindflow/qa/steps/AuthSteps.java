package com.mindflow.qa.steps;

import com.mindflow.qa.config.RestConfig;
import com.mindflow.qa.context.ScenarioContext;
import com.mindflow.qa.models.request.LoginRequest;
import com.mindflow.qa.models.request.RegisterRequest;
import com.mindflow.qa.utils.DataFactory;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.qameta.allure.Allure;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

public class AuthSteps {

    private final ScenarioContext ctx;

    public AuthSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("un nuevo usuario realiza el registro")
    public void unNuevoUsuarioRealizaElRegistro() {
        RegisterRequest req = DataFactory.uniqueRegisterRequest();

        // Agrega al reporte de Allure los datos del usuario que se va a registrar
        Allure.addAttachment("Datos del usuario a registrar",
                "Email: " + req.getEmail() + "\n" +
                        "Username: " + req.getUsername() + "\n" +
                        "Password: " + req.getPassword());

        ctx.lastResponse = given()
                .spec(RestConfig.baseSpec())
                .body(req)
                .post("/auth/register")
                .then().extract().response();
    }

    @When("se intenta registrar con el mismo email del usuario actual")
    public void seIntentaRegistrarConElMismoEmail() {
        // Generamos un nuevo registro pero con el mismo email del usuario actual para
        // probar la validación de email duplicado
        RegisterRequest reg = DataFactory.uniqueRegisterRequest();
        // Reutilizamos el email del usuario actual pero con un username diferente
        reg.setEmail(ctx.currentUser.getEmail());
        // Agrega al reporte de Allure los datos del usuario que se quiere registrar con
        // email duplicado
        Allure.addAttachment("Usuario que se quiere registrar con email duplicado",
                "Email: " + reg.getEmail() + "\n" +
                        "Username: " + reg.getUsername() + "\n" +
                        "Password: " + reg.getPassword());

        ctx.lastResponse = given()
                .spec(RestConfig.baseSpec())
                .body(reg)
                .post("/auth/register")
                .then().extract().response();
    }

    @When("se intenta registrar con el mismo username del usuario actual")
    public void seIntentaRegistrarConElMismoUsername() {
        // Generamos un nuevo registro pero con el mismo username del usuario actual
        // para
        // probar la validación de username duplicado
        RegisterRequest reg = DataFactory.uniqueRegisterRequest();
        // Reutilizamos el email del usuario actual pero con un username diferente
        reg.setUsername(ctx.currentUser.getUsername());
        // Agrega al reporte de Allure los datos del usuario que se quiere registrar con
        // username duplicado
        Allure.addAttachment("Usuario que se quiere registrar con username duplicado",
                "Email: " + reg.getEmail() + "\n" +
                        "Username: " + reg.getUsername() + "\n" +
                        "Password: " + reg.getPassword());

        ctx.lastResponse = given()
                .spec(RestConfig.baseSpec())
                .body(ctx.currentUser)
                .post("/auth/register")
                .then().extract().response();
    }

    @When("se intenta registrar con email {string}")
    public void seIntentaRegistrarConEmail(String email) {
        RegisterRequest req = RegisterRequest.builder()
                .username("testuser")
                .email(email)
                .password("Test1234!")
                .build();

        // Agrega al reporte de Allure los datos del usuario que se quiere registrar con
        // email inválido
        Allure.addAttachment("Usuario que se quiere registrar con email inválido",
                "Email: " + req.getEmail() + "\n" +
                        "Username: " + req.getUsername() + "\n" +
                        "Password: " + req.getPassword() + "\n" +
                        "email: " + req.getEmail());

        ctx.lastResponse = given()
                .spec(RestConfig.baseSpec())
                .body(req)
                .post("/auth/register")
                .then().extract().response();
    }

    @When("se intenta registrar con contraseña {string}")
    public void seIntentaRegistrarConContrasena(String password) {
        RegisterRequest req = RegisterRequest.builder()
                .username("testuser")
                .email("valid+" + System.currentTimeMillis() + "@mindflow.dev")
                .password(password)
                .build();

        // Agrega al reporte de Allure los datos del usuario que se quiere registrar con
        // contraseña inválida
        Allure.addAttachment("Usuario que se quiere registrar con contraseña inválida",
                "Email: " + req.getEmail() + "\n" +
                        "Username: " + req.getUsername() + "\n" +
                        "Password: " + req.getPassword() + "\n" +
                        "email: " + req.getEmail());

        ctx.lastResponse = given()
                .spec(RestConfig.baseSpec())
                .body(req)
                .post("/auth/register")
                .then().extract().response();
    }

    @When("el usuario hace login con sus credenciales")
    public void elUsuarioHaceLoginConSusCredenciales() {
        // Agrega al reporte de Allure los datos del usuario que intenta hacer login
        Allure.addAttachment("Usuario que intenta hacer login",
                "Email: " + ctx.currentUser.getEmail() + "\n" +
                        "Username: " + ctx.currentUser.getUsername() + "\n" +
                        "Password: " + ctx.currentUser.getPassword());

        ctx.lastResponse = given()
                .spec(RestConfig.baseSpec())
                .body(DataFactory.loginFrom(ctx.currentUser))
                .post("/auth/login")
                .then().extract().response();
    }

    @When("el usuario hace login con contraseña incorrecta")
    public void elUsuarioHaceLoginConContrasenaIncorrecta() {
        // Agrega al reporte de Allure los datos del usuario que intenta hacer login
        Allure.addAttachment("Usuario que intenta hacer login",
                "Email: " + ctx.currentUser.getEmail() + "\n" +
                        "Username: " + ctx.currentUser.getUsername() + "\n" +
                        "Password: " + "WrongPassword!");

        ctx.lastResponse = given()
                .spec(RestConfig.baseSpec())
                .body(LoginRequest.builder()
                        .email(ctx.currentUser.getEmail())
                        .password("WrongPassword!")
                        .build())
                .post("/auth/login")
                .then().extract().response();
    }

    @When("se intenta hacer login con email {string}")
    public void seIntentaHacerLoginConEmail(String email) {
        // Agrega al reporte de Allure los datos del usuario que intenta hacer login con
        // email inexistente
        Allure.addAttachment("Usuario que intenta hacer login con email inexistente",
                "Email: " + email + "\n" +
                        "Password: " + "Test1234!");

        ctx.lastResponse = given()
                .spec(RestConfig.baseSpec())
                .body(LoginRequest.builder()
                        .email(email)
                        .password("Test1234!")
                        .build())
                .post("/auth/login")
                .then().extract().response();
    }

    @When("el usuario usa el refreshToken para obtener nuevos tokens")
    public void elUsuarioUsaElRefreshToken() {
        // Agrega al reporte de Allure el refreshToken que se va a usar para obtener
        // nuevos tokens
        Allure.addAttachment("Refresh Token usado para obtener nuevos tokens",
                "Refresh Token: " + ctx.refreshToken);

        ctx.lastResponse = given()
                .spec(RestConfig.baseSpec())
                .body(Map.of("refreshToken", ctx.refreshToken))
                .post("/auth/refresh")
                .then().extract().response();
    }

    @When("el usuario hace una petición a un endpoint protegido con un accessToken expirado")
    public void elUsuarioTieneUnAccessTokenExpirado() {
        // Agrega al reporte de Allure el accessToken que se va a usar para obtener
        // nuevos tokens
        Allure.addAttachment("Access Token invalido ",
                "Access Token: " + "ey_InvalidOrExpiredToken");

        ctx.lastResponse = given()
                .spec(RestConfig.baseSpec())
                .body(Map.of("accessToken", "ey_InvalidOrExpiredToken"))
                .post("/tasks") // Intentamos acceder a un endpoint protegido usando el refreshToken en lugar
                                // del accessToken para simular un token expirado
                .then().extract().response();
    }

    @When("el usuario hace una petición a un endpoint protegido sin token")
    public void elUsuarioHaceUnaPeticionSinToken() {
        ctx.lastResponse = given()
                .spec(RestConfig.baseSpec())
                .post("/tasks") // Intentamos acceder a un endpoint protegido sin token para simular una
                                // petición sin token
                .then().extract().response();
    }

    @Then("la respuesta contiene accessToken y refreshToken")
    public void laRespuestaContieneTokens() {
        // Agregamos la respuesta del endpoint al reporte de Allure para tener un
        // registro de los tokens obtenidos
        Allure.addAttachment("Respuesta obtenida con tokens",
                "Access Token: " + ctx.lastResponse.jsonPath().getString("accessToken") + "\n" +
                        "Refresh Token: " + ctx.lastResponse.jsonPath().getString("refreshToken"));

        assertThat(ctx.lastResponse.jsonPath().getString("accessToken")).isNotNull();
        assertThat(ctx.lastResponse.jsonPath().getString("refreshToken")).isNotNull();
    }

    @Then("la respuesta contiene un nuevo accessToken")
    public void laRespuestaContieneNuevoAccessToken() {
        // Agregamos la respuesta del endpoint al reporte de Allure para tener un
        // registro de los tokens obtenidos
        Allure.addAttachment("Respuesta obtenida con nuevo accessToken",
                "Access Token: " + ctx.lastResponse.jsonPath().getString("accessToken"));

        assertThat(ctx.lastResponse.jsonPath().getString("accessToken")).isNotNull();
    }
}
