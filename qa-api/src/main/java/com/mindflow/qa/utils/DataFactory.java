package com.mindflow.qa.utils;

import com.github.javafaker.Faker;
import com.mindflow.qa.models.request.LoginRequest;
import com.mindflow.qa.models.request.RegisterRequest;
import com.mindflow.qa.models.request.TaskRequest;

import java.time.LocalDate;
import java.util.UUID;

public class DataFactory {

    private static final Faker faker = new Faker();

    public static RegisterRequest uniqueRegisterRequest() {
        String uuid = UUID.randomUUID().toString().substring(0, 8);
        return RegisterRequest.builder()
                .username("testuser_" + uuid)
                .email("test+" + uuid + "@mindflow.dev")
                .password("Test1234!")
                .build();
    }

    public static LoginRequest loginFrom(RegisterRequest reg) {
        return LoginRequest.builder()
                .email(reg.getEmail())
                .password(reg.getPassword())
                .build();
    }

    public static TaskRequest quickInRequest() {
        return TaskRequest.builder()
                .title(faker.lorem().sentence(4))
                .build();
    }

    public static TaskRequest fullTaskRequest() {
        return TaskRequest.builder()
                .title(faker.lorem().sentence(4))
                .description(faker.lorem().sentence(10))
                .priority("MEDIUM")
                .isNonNegotiable(false)
                .estimatedMinutes(30)
                .build();
    }

    public static TaskRequest taskWithDate(LocalDate date) {
        return TaskRequest.builder()
                .title(faker.lorem().sentence(3))
                .estimatedMinutes(30)
                .targetDate(date)
                .build();
    }
}
