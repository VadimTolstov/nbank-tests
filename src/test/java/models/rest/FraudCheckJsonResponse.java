package models.rest;

/** Решение внешнего сервиса о риске операции. */
public record FraudCheckJsonResponse(
    String status,
    FraudDecision decision,
    double riskScore,
    String reason,
    boolean requiresManualReview,
    boolean additionalVerificationRequired
) implements BaseModel {
}
