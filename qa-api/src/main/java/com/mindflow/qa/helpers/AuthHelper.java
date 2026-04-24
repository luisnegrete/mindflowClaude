package com.mindflow.qa.helpers;

import com.mindflow.qa.config.RestConfig;
import com.mindflow.qa.models.request.LoginRequest;
import com.mindflow.qa.models.request.RegisterRequest;
import com.mindflow.qa.models.response.AuthResponse;

import static io.restassured.RestAssured.given;

public class AuthHelper {

    public static void register(RegisterRequest request) {
        given()
                .spec(RestConfig.baseSpec())
                .body(request)
                .post("/auth/register")
                .then()
                .statusCode(201);
    }

    public static AuthResponse login(LoginRequest request) {
        return given()
                .spec(RestConfig.baseSpec())
                .body(request)
                .post("/auth/login")
                .then()
                .statusCode(200)
                .extract()
                .as(AuthResponse.class);
    }

    public static AuthResponse registerAndLogin(RegisterRequest reg) {
        register(reg);
        return login(LoginRequest.builder()
                .email(reg.getEmail())
                .password(reg.getPassword())
                .build());
    }
}
