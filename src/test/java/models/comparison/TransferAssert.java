package models.comparison;

import api.requests.skelethon.step.UserStep;
import models.TestData;
import models.rest.FraudTransferJsonResponse;
import models.rest.TransferJson;
import models.rest.TransferStatus;

import java.math.BigDecimal;
import java.util.Objects;

import static api.dao.comparison.DatabaseAssertions.assertThatAccount;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

/** Проверяет результат операции и остатки на обоих счетах через API и PostgreSQL. */
public record TransferAssert(TestData data, TransferJson request, FraudTransferJsonResponse response) {
    public void hasOutcome(TransferStatus status, BigDecimal remaining, BigDecimal credited) {
        var sender = data.usersJson().getFirst();
        var receiver = data.usersJson().getLast();
        Long source = request.senderAccountId();
        Long target = request.receiverAccountId();
        assertAll(
            () -> assertThat(response.status()).isEqualTo(status.name()),
            () -> assertThat(response.transactionId()).isPositive(),
            () -> assertThat(Objects.requireNonNull(UserStep.getAccountById(sender.username(), source)).balance())
                .isEqualByComparingTo(remaining),
            () -> assertThat(Objects.requireNonNull(UserStep.getAccountById(receiver.username(), target)).balance())
                .isEqualByComparingTo(credited),
            () -> assertThatAccount(source).hasBalance(remaining),
            () -> assertThatAccount(target).hasBalance(credited)
        );
    }
}
