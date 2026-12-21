package api.dao.comparison;

import api.dao.AccountDao;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/** Проверяет владельца, номер и баланс одного сохранённого счёта. */
public final class AccountAssert {
    private final Optional<AccountDao> account;

    AccountAssert(Optional<AccountDao> account) {
        this.account = account;
    }

    public AccountAssert belongsTo(long owner) {
        account.ifPresent(row -> assertThat(row.getCustomerId())
            .as("Owner of account %s", row.getId())
            .isEqualTo(owner)
        );
        return this;
    }

    public AccountAssert hasNumber(String number) {
        account.ifPresent(row -> assertThat(row.getAccountNumber())
            .as("Number of account %s", row.getId())
            .isEqualTo(number)
        );
        return this;
    }

    public AccountAssert hasBalance(BigDecimal balance) {
        account.ifPresent(row -> assertThat(BigDecimal.valueOf(row.getBalance()))
            .as("Balance of account %s", row.getId())
            .isEqualByComparingTo(balance)
        );
        return this;
    }
}
