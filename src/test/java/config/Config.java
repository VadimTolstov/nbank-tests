package config;

import lombok.NonNull;
import org.jetbrains.annotations.NotNull;

public interface Config {
    static Config getInstance() {
        return "docker".equals(System.getProperty("test.env"))
                ? DockerConfig.instance
                : LocalConfig.instance;
    }

    @NotNull
    String nbankUrl();

    @NotNull
    String nbankUiUrl();

    @NotNull
    String selenoidUrl();

    @NotNull
    String nbankJdbcUrl();

    @NotNull
    String dbUsername();

    @NotNull
    String dbPassword();

    @NotNull
    String dbDriver();

    // Оставили для API (там слэш в конце обычно не мешает, RestAssured его нормализует)
    default @NotNull String url(@NonNull String type, @NonNull String host, @NonNull String port) {
        return String.format("%s://%s:%s/", type, host, port);
    }

    default @NotNull String apiBasePathV1() {
        return "/api/v1";
    }
}