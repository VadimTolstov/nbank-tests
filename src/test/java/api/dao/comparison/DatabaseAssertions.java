package api.dao.comparison;

import api.dao.AccountDao;
import api.dao.UserDao;
import api.requests.skelethon.step.DataBaseSteps;
import config.Config;

import java.util.Optional;
import java.util.function.Supplier;

/** Создаёт проверки по снимку записи, если версия API поддерживает PostgreSQL. */
public final class DatabaseAssertions {
    private DatabaseAssertions() {
    }

    public static AccountAssert assertThatAccount(long id) {
        boolean enabled = enabled();
        Optional<AccountDao> account = enabled
            ? Optional.ofNullable(DataBaseSteps.getAccountById(id))
            : Optional.empty();
        if (enabled && account.isEmpty()) {
            throw new AssertionError("Account " + id + " is missing in PostgreSQL");
        }
        return new AccountAssert(account);
    }

    public static UserAssert assertThatUser(String username) {
        return user(username, () -> DataBaseSteps.getUserByUsername(username));
    }

    public static UserAssert assertThatUser(long id) {
        return user("id=" + id, () -> DataBaseSteps.getUserById(id));
    }

    private static UserAssert user(String key, Supplier<UserDao> query) {
        boolean enabled = enabled();
        return new UserAssert(key, enabled, enabled ? Optional.ofNullable(query.get()) : Optional.empty());
    }

    private static boolean enabled() {
        return !Config.getInstance().apiVersion().equals("with_validation_fix");
    }
}
