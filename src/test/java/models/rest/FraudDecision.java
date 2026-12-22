package models.rest;

/** Решения фрод-сервиса по операции. */
public enum FraudDecision {
    APPROVED,
    BLOCKED,
    REVIEW_REQUIRED,
    VERIFICATION_REQUIRED
}
