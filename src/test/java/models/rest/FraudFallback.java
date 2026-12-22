package models.rest;

/** Ожидаемые параметры ручной проверки при сбое фрод-сервиса. */
public record FraudFallback(double fraudRiskScore, boolean requiresManualReview, boolean requiresVerification) {
    public static final FraudFallback DEFAULT = new FraudFallback(0.5, true, false);
}
