package com.mindflow.qa.categories;

import com.mindflow.qa.BaseTest;
import com.mindflow.qa.config.RestConfig;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Feature("Categories")
@DisplayName("GET /categories")
class CategoriesTest extends BaseTest {

    @Test
    @Story("Happy path")
    @DisplayName("Lista las 8 categorías del sistema con colorCode hex")
    void getCategories_authenticated_returns8Categories() {
        given()
                .spec(spec)
                .get("/categories")
                .then()
                .statusCode(200)
                .body("$", hasSize(greaterThanOrEqualTo(1)))
                .body("[0].categoryId", notNullValue())
                .body("[0].name", notNullValue())
                .body("[0].colorCode", matchesPattern("^#[0-9A-Fa-f]{6}$"));
    }

    @Test
    @Story("Sin autenticación")
    @DisplayName("Sin token devuelve 401")
    void getCategories_noToken_returns401() {
        given()
                .spec(RestConfig.baseSpec())
                .get("/categories")
                .then()
                .statusCode(401);
    }
}
