package config;

import lombok.NonNull;
import org.jetbrains.annotations.NotNull;

public interface Config {
    static Config getInstance() {
        return "docker".equals(System.getProperty("test.env"))
                ? DockerConfig.instance
                : LocalConfig.instance;
    }

    default String apiVersion() {
        String version = System.getProperty("api.version", "with_database_with_fix");
        return switch (version) {
            case "with_validation_fix", "with_database", "with_database_with_fix",
                "with_fraud_check_with_transfer_fix" -> version;
            default -> throw new IllegalArgumentException("Unsupported api.version " + version);
        };
    }

    default int fraudDelayMillis() {
        return Integer.parseInt(System.getProperty("fraud.delayMillis", "31000"));
    }

    default int fraudTransferTimeoutMillis() {
        return Integer.parseInt(System.getProperty("fraud.transferTimeoutMillis", "40000"));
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
