package com.mindflow.qa.context;

import com.mindflow.qa.models.request.RegisterRequest;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

public class ScenarioContext {
    public String accessToken;
    public String refreshToken;
    public RequestSpecification spec;
    public RequestSpecification secondSpec;
    public Response lastResponse;
    public RegisterRequest currentUser;
    public Integer userId;
    public Integer lastTaskId;
    public Integer secondTaskId;
    public Integer clonedTaskId;
    public String currentWeekStart;
}
