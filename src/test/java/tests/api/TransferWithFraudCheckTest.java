package tests.api;

import api.APIVersion;
import api.requests.skelethon.step.TransferStep;
import jupiter.annotation.Account;
import jupiter.annotation.ApiLogin;
import jupiter.annotation.Data;
import jupiter.annotation.FraudCheckMock;
import jupiter.annotation.User;
import jupiter.annotation.meta.RestTest;
import jupiter.extension.FraudCheckWireMockExtension;
import models.TestData;
import models.comparison.ModelAssertions;
import models.comparison.TransferAssert;
import models.rest.FraudCheckJsonResponse;
import models.rest.FraudDecision;
import models.rest.FraudFallback;
import models.rest.TransferJson;
import models.rest.TransferStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.math.BigDecimal;

import static api.ApiLimits.DEPOSIT_MAX;
import static api.ApiLimits.DEPOSIT_MAX_STR;
import static api.ApiLimits.FRAUD_TRANSFER_AMOUNT;
import static jupiter.annotation.FraudCheckMock.Failure.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

@APIVersion(versions = "with_fraud_check_with_transfer_fix")
@RestTest
@ExtendWith(FraudCheckWireMockExtension.class)
@Execution(ExecutionMode.SAME_THREAD)
public  class TransferWithFraudCheckTest {
    @Test
    @Data(users = {@User(accounts = @Account(balance = DEPOSIT_MAX_STR)), @User(randomAccounts = 1)})
    @ApiLogin
    @FraudCheckMock
    void approvedTransferChangesBothBalances(TestData data, FraudCheckJsonResponse fraud) {
        var sender = data.usersJson().getFirst();
        var receiver = data.usersJson().getLast();
        var request = TransferJson.between(sender, receiver, FRAUD_TRANSFER_AMOUNT);
        var response = TransferStep.transferWithFraudCheck(sender.username(), request);
        assertAll(
            () -> ModelAssertions.assertThatModels(request, response).match(),
            () -> ModelAssertions.assertThatModels(fraud, response).match(),
            () -> assertThat(response.message()).isEqualTo("Transfer approved and processed immediately"),
            () -> new TransferAssert(data, request, response)
                .hasOutcome(TransferStatus.APPROVED, DEPOSIT_MAX.subtract(FRAUD_TRANSFER_AMOUNT), FRAUD_TRANSFER_AMOUNT)
        );
    }

    @Test
    @Data(users = {@User(accounts = @Account(balance = DEPOSIT_MAX_STR)), @User(randomAccounts = 1)})
    @ApiLogin
    @FraudCheckMock(decision = FraudDecision.BLOCKED)
    void blockedTransferPreservesBalances(TestData data, FraudCheckJsonResponse fraud) {
        var sender = data.usersJson().getFirst();
        var receiver = data.usersJson().getLast();
        var request = TransferJson.between(sender, receiver, FRAUD_TRANSFER_AMOUNT);
        var response = TransferStep.transferWithFraudCheck(sender.username(), request);
        assertAll(
            () -> ModelAssertions.assertThatModels(request, response).match(),
            () -> ModelAssertions.assertThatModels(fraud, response).match(),
            () -> new TransferAssert(data, request, response)
                .hasOutcome(TransferStatus.BLOCKED, DEPOSIT_MAX, BigDecimal.ZERO)
        );
    }

    @Test
    @Data(users = {@User(accounts = @Account(balance = DEPOSIT_MAX_STR)), @User(randomAccounts = 1)})
    @ApiLogin
    @FraudCheckMock(decision = FraudDecision.REVIEW_REQUIRED)
    void reviewDecisionHoldsTransfer(TestData data, FraudCheckJsonResponse fraud) {
        var sender = data.usersJson().getFirst();
        var receiver = data.usersJson().getLast();
        var request = TransferJson.between(sender, receiver, FRAUD_TRANSFER_AMOUNT);
        var response = TransferStep.transferWithFraudCheck(sender.username(), request);
        assertAll(
            () -> ModelAssertions.assertThatModels(request, response).match(),
            () -> ModelAssertions.assertThatModels(fraud, response).match(),
            () -> new TransferAssert(data, request, response)
                .hasOutcome(TransferStatus.MANUAL_REVIEW_REQUIRED, DEPOSIT_MAX, BigDecimal.ZERO)
        );
    }

    @Test
    @Data(users = {@User(accounts = @Account(balance = DEPOSIT_MAX_STR)), @User(randomAccounts = 1)})
    @ApiLogin
    @FraudCheckMock(requiresManualReview = true)
    void manualReviewFlagHoldsTransfer(TestData data, FraudCheckJsonResponse fraud) {
        var sender = data.usersJson().getFirst();
        var receiver = data.usersJson().getLast();
        var request = TransferJson.between(sender, receiver, FRAUD_TRANSFER_AMOUNT);
        var response = TransferStep.transferWithFraudCheck(sender.username(), request);
        assertAll(
            () -> ModelAssertions.assertThatModels(request, response).match(),
            () -> ModelAssertions.assertThatModels(fraud, response).match(),
            () -> new TransferAssert(data, request, response)
                .hasOutcome(TransferStatus.MANUAL_REVIEW_REQUIRED, DEPOSIT_MAX, BigDecimal.ZERO)
        );
    }

    @Test
    @Data(users = {@User(accounts = @Account(balance = DEPOSIT_MAX_STR)), @User(randomAccounts = 1)})
    @ApiLogin
    @FraudCheckMock(decision = FraudDecision.VERIFICATION_REQUIRED)
    void verificationDecisionHoldsTransfer(TestData data, FraudCheckJsonResponse fraud) {
        var sender = data.usersJson().getFirst();
        var receiver = data.usersJson().getLast();
        var request = TransferJson.between(sender, receiver, FRAUD_TRANSFER_AMOUNT);
        var response = TransferStep.transferWithFraudCheck(sender.username(), request);
        assertAll(
            () -> ModelAssertions.assertThatModels(request, response).match(),
            () -> ModelAssertions.assertThatModels(fraud, response).match(),
            () -> new TransferAssert(data, request, response)
                .hasOutcome(TransferStatus.VERIFICATION_REQUIRED, DEPOSIT_MAX, BigDecimal.ZERO)
        );
    }

    @Test
    @Data(users = {@User(accounts = @Account(balance = DEPOSIT_MAX_STR)), @User(randomAccounts = 1)})
    @ApiLogin
    @FraudCheckMock(additionalVerificationRequired = true)
    void verificationFlagHoldsTransfer(TestData data, FraudCheckJsonResponse fraud) {
        var sender = data.usersJson().getFirst();
        var receiver = data.usersJson().getLast();
        var request = TransferJson.between(sender, receiver, FRAUD_TRANSFER_AMOUNT);
        var response = TransferStep.transferWithFraudCheck(sender.username(), request);
        assertAll(
            () -> ModelAssertions.assertThatModels(request, response).match(),
            () -> ModelAssertions.assertThatModels(fraud, response).match(),
            () -> new TransferAssert(data, request, response)
                .hasOutcome(TransferStatus.VERIFICATION_REQUIRED, DEPOSIT_MAX, BigDecimal.ZERO)
        );
    }

    @Test
    @Data(users = {@User(accounts = @Account(balance = DEPOSIT_MAX_STR)), @User(randomAccounts = 1)})
    @ApiLogin
    @FraudCheckMock(failure = TIMEOUT)
    void timeoutRequiresManualReview(TestData data) {
        var sender = data.usersJson().getFirst();
        var receiver = data.usersJson().getLast();
        var request = TransferJson.between(sender, receiver, FRAUD_TRANSFER_AMOUNT);
        var response = TransferStep.transferWithFraudCheck(sender.username(), request);
        assertAll(
            () -> ModelAssertions.assertThatModels(request, response).match(),
            () -> ModelAssertions.assertThatModels(FraudFallback.DEFAULT, response).match(),
            () -> assertThat(response.fraudReason()).isNotBlank(),
            () -> new TransferAssert(data, request, response)
                .hasOutcome(TransferStatus.MANUAL_REVIEW_REQUIRED, DEPOSIT_MAX, BigDecimal.ZERO)
        );
    }

    @Test
    @Data(users = {@User(accounts = @Account(balance = DEPOSIT_MAX_STR)), @User(randomAccounts = 1)})
    @ApiLogin
    @FraudCheckMock(failure = CONNECTION_RESET)
    void connectionResetRequiresManualReview(TestData data) {
        var sender = data.usersJson().getFirst();
        var receiver = data.usersJson().getLast();
        var request = TransferJson.between(sender, receiver, FRAUD_TRANSFER_AMOUNT);
        var response = TransferStep.transferWithFraudCheck(sender.username(), request);
        assertAll(
            () -> ModelAssertions.assertThatModels(request, response).match(),
            () -> ModelAssertions.assertThatModels(FraudFallback.DEFAULT, response).match(),
            () -> assertThat(response.fraudReason()).isNotBlank(),
            () -> new TransferAssert(data, request, response)
                .hasOutcome(TransferStatus.MANUAL_REVIEW_REQUIRED, DEPOSIT_MAX, BigDecimal.ZERO)
        );
    }

    @Test
    @Data(users = {@User(accounts = @Account(balance = DEPOSIT_MAX_STR)), @User(randomAccounts = 1)})
    @ApiLogin
    @FraudCheckMock(failure = HTTP_ERROR)
    void serviceErrorRequiresManualReview(TestData data) {
        var sender = data.usersJson().getFirst();
        var receiver = data.usersJson().getLast();
        var request = TransferJson.between(sender, receiver, FRAUD_TRANSFER_AMOUNT);
        var response = TransferStep.transferWithFraudCheck(sender.username(), request);
        assertAll(
            () -> ModelAssertions.assertThatModels(request, response).match(),
            () -> ModelAssertions.assertThatModels(FraudFallback.DEFAULT, response).match(),
            () -> assertThat(response.fraudReason()).isNotBlank(),
            () -> new TransferAssert(data, request, response)
                .hasOutcome(TransferStatus.MANUAL_REVIEW_REQUIRED, DEPOSIT_MAX, BigDecimal.ZERO)
        );
    }
}
