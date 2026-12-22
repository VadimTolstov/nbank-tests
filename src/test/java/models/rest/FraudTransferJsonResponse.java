package models.rest;

import java.math.BigDecimal;

/** Результат перевода с решением о проверке операции. */
public record FraudTransferJsonResponse(
    String status,
    String message,
    Long transactionId,
    Long senderAccountId,
    Long receiverAccountId,
    BigDecimal amount,
    Double fraudRiskScore,
    String fraudReason,
    Boolean requiresManualReview,
    Boolean requiresVerification
) implements BaseModel {
}
