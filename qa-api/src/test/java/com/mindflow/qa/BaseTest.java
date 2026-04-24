package com.mindflow.qa;

import com.mindflow.qa.config.RestConfig;
import com.mindflow.qa.helpers.AuthHelper;
import com.mindflow.qa.models.request.RegisterRequest;
import com.mindflow.qa.models.response.AuthResponse;
import com.mindflow.qa.utils.DataFactory;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeEach;

public abstract class BaseTest {

    protected String accessToken;
    protected String refreshToken;
    protected RequestSpecification spec;

    @BeforeEach
    void setUp() {
        RegisterRequest reg = DataFactory.uniqueRegisterRequest();
        AuthResponse auth = AuthHelper.registerAndLogin(reg);
        accessToken = auth.getAccessToken();
        refreshToken = auth.getRefreshToken();
        spec = RestConfig.authenticatedSpec(accessToken);
    }
}
