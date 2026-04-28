package com.mindflow.qa.config;

import io.github.cdimascio.dotenv.Dotenv;

public class Environment {

    // Orden de precedencia: vars de entorno del sistema → .env.qa → .env.local
    private static final String envFile = System.getenv("QA_ENV_FILE") != null
            ? System.getenv("QA_ENV_FILE")
            : ".env.local";

    private static final Dotenv dotenv = Dotenv.configure()
            .filename(envFile)
            .ignoreIfMissing()
            .load();

    public static String get(String key) {
        String value = System.getenv(key);
        if (value != null) return value;
        return dotenv.get(key);
    }

    public static String baseUrl() {
        return get("BASE_URL");
    }
}
