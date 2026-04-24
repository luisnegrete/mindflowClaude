package com.mindflow.qa.config;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public class RestConfig {

    public static RequestSpecification baseSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(Environment.baseUrl())
                .setBasePath("/api/v1")
                .setContentType(ContentType.JSON)
                .addFilter(new RequestLoggingFilter())
                .addFilter(new ResponseLoggingFilter())
                .build();
    }

    public static RequestSpecification authenticatedSpec(String accessToken) {
        return new RequestSpecBuilder()
                .addRequestSpecification(baseSpec())
                .addHeader("Authorization", "Bearer " + accessToken)
                .build();
    }
}
