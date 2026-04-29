package com.mindflow.qa.hooks;

import com.mindflow.qa.config.RestConfig;
import com.mindflow.qa.context.ScenarioContext;
import com.mindflow.qa.helpers.AuthHelper;
import com.mindflow.qa.helpers.DbFixtureHelper;
import com.mindflow.qa.models.request.RegisterRequest;
import com.mindflow.qa.models.response.AuthResponse;
import com.mindflow.qa.utils.DataFactory;
import io.cucumber.java.Before;

public class TestHooks {

    private final ScenarioContext ctx;

    public TestHooks(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Before("@logged")
    public void setUp() {
        RegisterRequest reg = DataFactory.uniqueRegisterRequest();
        AuthResponse auth = AuthHelper.registerAndLogin(reg);
        ctx.accessToken = auth.getAccessToken();
        ctx.refreshToken = auth.getRefreshToken();
        ctx.spec = RestConfig.authenticatedSpec(ctx.accessToken);
        ctx.currentUser = reg;
        ctx.userId = DbFixtureHelper.getUserIdByEmail(reg.getEmail());

        // Agrega al reporte de Allure los datos del usuario registrado
        io.qameta.allure.Allure.addAttachment("Usuario registrado",
                "Email: " + reg.getEmail() + "\n" +
                        "Username: " + reg.getUsername() + "\n" +
                        "Password: " + reg.getPassword() + "\n" +
                        "Access Token: " + ctx.accessToken + "\n" +
                        "Refresh Token: " + ctx.refreshToken);
    }
}
