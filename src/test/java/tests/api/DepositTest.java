package tests.api;

import api.APIVersion;
import api.dao.comparison.DatabaseAssertions;
import api.ApiErrors;
import jupiter.annotation.Account;
import jupiter.annotation.ApiLogin;
import jupiter.annotation.Data;
import jupiter.annotation.User;
import jupiter.annotation.meta.RestTest;
import models.TestData;
import models.rest.CreateUserJsonResponse;
import models.rest.DepositJsonRequest;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import api.requests.skelethon.step.DepositStep;
import api.requests.skelethon.step.UserStep;
import utils.Repeat;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.stream.Stream;

import static api.ApiLimits.*;
import static org.assertj.core.api.Assertions.assertThat;

@APIVersion(versions = {"with_validation_fix", "with_database", "with_database_with_fix"})
@RestTest
public class DepositTest {
    private final DatabaseAssertions database = new DatabaseAssertions();

    private final static long NON_EXISTENT_ACCOUNT_ID = Long.MAX_VALUE;

    // ---------- POSITIVE:  ----------
    static Stream<BigDecimal> validDepositAmounts() {
        return Stream.of(
                DEPOSIT_MIN,
                DEPOSIT_MIN.add(MINIMUM_STEP_DEPOSIT),
                DEPOSIT_MAX.subtract(MINIMUM_STEP_DEPOSIT),
                DEPOSIT_MAX
        );
    }

    @User(randomAccounts = 1)
    @ApiLogin
    @ParameterizedTest
    @MethodSource("validDepositAmounts")
    public void depositValidBoundaryAmountChangesBalanceTest(BigDecimal amount, CreateUserJsonResponse user) {
        Long accountId = Objects.requireNonNull(user.accounts().getFirst().id());
        DepositStep.deposit(user.username(), new DepositJsonRequest(accountId, amount));

        assertThat(Objects.requireNonNull(UserStep.getAccountById(user.username(), accountId)).balance())
                .isEqualByComparingTo(amount);
        database.verifyBalance(accountId, amount);
    }

    // ---------- NEGATIVE: границы  ----------
    public static Stream<Arguments> amountInvalidData() {
        return Stream.of(
                Arguments.of(DEPOSIT_MAX.add(MINIMUM_STEP_DEPOSIT), ApiErrors.Deposit.LIMIT_5000),
                Arguments.of(DEPOSIT_MIN.subtract(MINIMUM_STEP_DEPOSIT), ApiErrors.Deposit.INVALID_AMOUNT),
                Arguments.of(MINIMUM_STEP_DEPOSIT.negate(), ApiErrors.Deposit.INVALID_AMOUNT)
        );
    }

    static Stream<Arguments> databaseAmounts() {
        return Stream.of(
            Arguments.of(DEPOSIT_MAX.add(MINIMUM_STEP_DEPOSIT), "Deposit amount exceeds the 5000 limit"),
            Arguments.of(DEPOSIT_MIN.subtract(MINIMUM_STEP_DEPOSIT), "Invalid account or amount"),
            Arguments.of(MINIMUM_STEP_DEPOSIT.negate(), "Invalid account or amount")
        );
    }

    @APIVersion
    @User(randomAccounts = 1)
    @ApiLogin
    @ParameterizedTest
    @MethodSource("amountInvalidData")
    public void depositInvalidBoundaryAmountDoesNotChangeBalanceTest(BigDecimal amount, String errorMessage, CreateUserJsonResponse user) {
        verifyRejectedDeposit(amount, errorMessage, user);
    }

    @APIVersion(versions = {"with_database", "with_database_with_fix"})
    @User(randomAccounts = 1)
    @ApiLogin
    @ParameterizedTest
    @MethodSource("databaseAmounts")
    void rejectedDepositPreservesBalance(BigDecimal amount, String message, CreateUserJsonResponse user) {
        verifyRejectedDeposit(amount, message, user);
    }

    private void verifyRejectedDeposit(BigDecimal amount, String errorMessage, CreateUserJsonResponse user) {
        Long accountId = Objects.requireNonNull(user.accounts().getFirst().id());
        DepositStep.depositExpectingError(
                user.username(),
                new DepositJsonRequest(accountId, amount),
                HttpStatus.SC_BAD_REQUEST,
                errorMessage
        );

        assertThat(Objects.requireNonNull(UserStep.getAccountById(user.username(), accountId)).balance())
                .isEqualByComparingTo(BigDecimal.ZERO);
        database.verifyBalance(accountId, BigDecimal.ZERO);
    }

    // ---------- POSITIVE: накопление ----------
    @User(randomAccounts = 1)
    @ApiLogin
    @Test
    public void depositSequentiallyAccumulatesBalanceTest(CreateUserJsonResponse user) {
        Long accountId = Objects.requireNonNull(user.accounts().getFirst().id());
        int count = 5;
        Repeat.repeat(count, () -> {
            DepositStep.deposit(user.username(), new DepositJsonRequest(accountId, DEPOSIT_MAX));
        });
        assertThat(Objects.requireNonNull(UserStep.getAccountById(user.username(), accountId)).balance())
                .isEqualByComparingTo(DEPOSIT_MAX.multiply(BigDecimal.valueOf(count)));
        database.verifyBalance(accountId, DEPOSIT_MAX.multiply(BigDecimal.valueOf(count)));
    }

    // ---------- NEGATIVE: невалидные типы / аккаунт ----------
    @User(randomAccounts = 1)
    @ApiLogin
    @Test
    public void depositToNonExistentAccountTest(CreateUserJsonResponse user) {
        DepositStep.depositExpectingError(
                user.username(),
                new DepositJsonRequest(NON_EXISTENT_ACCOUNT_ID, DEPOSIT_MAX),
                HttpStatus.SC_FORBIDDEN,
                ApiErrors.Auth.UNAUTHORIZED_ACCOUNT
        );

        assertThat(Objects.requireNonNull(UserStep.getAccountById(user.username(),
                user.accounts().getFirst().id())).balance()
        ).isEqualByComparingTo(BigDecimal.ZERO);
        database.verifyBalance(user.getAccountId(), BigDecimal.ZERO);
    }

    @Data(users = {
            @User(username = "first", accounts = @Account(balance = DEPOSIT_MAX_STR)),
            @User(username = "second", randomAccounts = 1)
    })
    @ApiLogin
    @Test
    public void depositToForeignAccountDoesNotAffectBalancesTest(TestData data) {
        CreateUserJsonResponse first = data.requireByUsername("first");
        CreateUserJsonResponse second = data.requireByUsername("second");

        DepositStep.depositExpectingError(
                first.username(),
                new DepositJsonRequest(
                        second.accounts().getFirst().id(),
                        DEPOSIT_MAX),
                HttpStatus.SC_FORBIDDEN,
                ApiErrors.Auth.UNAUTHORIZED_ACCOUNT
        );

        Assertions.assertAll(
                () -> assertThat(Objects.requireNonNull(UserStep.getAccountById(first.username(),
                        first.accounts().getFirst().id())).balance()
                ).isEqualByComparingTo(DEPOSIT_MAX),

                () -> assertThat(Objects.requireNonNull(UserStep.getAccountById(second.username(),
                        second.accounts().getFirst().id())).balance()
                ).isEqualByComparingTo(BigDecimal.ZERO)
        );
        database.verifyBalance(first.getAccountId(), DEPOSIT_MAX);
        database.verifyBalance(second.getAccountId(), BigDecimal.ZERO);
    }
}