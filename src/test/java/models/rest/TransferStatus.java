package models.rest;

/** Статусы перевода после проверки на фрод. */
public enum TransferStatus {
    APPROVED,
    BLOCKED,
    MANUAL_REVIEW_REQUIRED,
    VERIFICATION_REQUIRED
}
