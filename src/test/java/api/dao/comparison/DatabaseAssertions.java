package api.dao.comparison;

import api.dao.AccountDao;
import api.dao.UserDao;
import api.requests.skelethon.step.DataBaseSteps;
import config.Config;
import models.rest.CreateUserJsonResponse;
import models.rest.CustomerAccountJson;
import models.rest.UserRole;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/** Проверяет сохранённое состояние операций API на стенде с PostgreSQL. */
public final class DatabaseAssertions {
    private final boolean enabled;

    public DatabaseAssertions() {
        this(!Config.getInstance().apiVersion().equals("with_validation_fix"));
    }

    private DatabaseAssertions(boolean enabled) {
        this.enabled = enabled;
    }

    public void verifyUser(CreateUserJsonResponse expected) {
        if (enabled) {
            UserDao user = DataBaseSteps.getUserByUsername(expected.username());
            assertThat(user).as("Customer %s", expected.username()).isNotNull();
            assertThat(user.getId()).isEqualTo(expected.id());
            assertThat(user.getRole()).isEqualTo(expected.role().name());
            assertThat(user.getName()).isEqualTo(expected.name());
        }
    }

    public void verifyAbsence(String username) {
        if (enabled) {
            assertThat(DataBaseSteps.getUserByUsername(username)).as("Rejected username %s", username).isNull();
        }
    }

    public void verifyRole(String username, UserRole role) {
        if (enabled) {
            UserDao user = DataBaseSteps.getUserByUsername(username);
            assertThat(user).as("Login %s", username).isNotNull();
            assertThat(user.getRole()).isEqualTo(role.name());
        }
    }

    public void verifyName(long id, String expected) {
        if (enabled) {
            UserDao user = DataBaseSteps.getUserById(id);
            assertThat(user).as("Customer %s", id).isNotNull();
            assertThat(user.getName()).isEqualTo(expected);
        }
    }

    public void verifyAccount(long owner, CustomerAccountJson expected) {
        if (enabled) {
            AccountDao account = account(expected.id());
            assertThat(account.getCustomerId()).isEqualTo(owner);
            assertThat(account.getAccountNumber()).isEqualTo(expected.accountNumber());
            assertThat(account.getBalance()).isZero();
            assertThat(expected.balance()).isZero();
        }
    }

    public void verifyBalance(long id, BigDecimal expected) {
        if (enabled) {
            assertThat(BigDecimal.valueOf(account(id).getBalance()))
                .as("Balance of account %s", id)
                .isEqualByComparingTo(expected);
        }
    }

    private AccountDao account(long id) {
        AccountDao account = DataBaseSteps.getAccountById(id);
        assertThat(account).as("Account %s", id).isNotNull();
        return account;
    }
}
