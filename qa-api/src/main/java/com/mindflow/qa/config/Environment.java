package com.mindflow.qa.config;

import io.github.cdimascio.dotenv.Dotenv;

public class Environment {

    private static final Dotenv dotenv = Dotenv.configure()
            .filename(".env.local")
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
