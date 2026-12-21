package api.dao.comparison;

import api.dao.UserDao;
import models.rest.CreateUserJsonResponse;
import models.rest.UserRole;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/** Проверяет наличие и данные клиента в PostgreSQL. */
public final class UserAssert {
    private final String key;
    private final boolean enabled;
    private final Optional<UserDao> user;

    UserAssert(String key, boolean enabled, Optional<UserDao> user) {
        this.key = key;
        this.enabled = enabled;
        this.user = user;
    }

    public UserAssert doesNotExist() {
        if (enabled) {
            assertThat(user.isPresent()).as("Customer %s exists in PostgreSQL", key).isFalse();
        }
        return this;
    }

    public UserAssert hasRole(UserRole role) {
        if (enabled) {
            assertThat(customer().getRole()).as("Role of customer %s", key).isEqualTo(role.name());
        }
        return this;
    }

    public UserAssert hasName(String name) {
        if (enabled) {
            assertThat(customer().getName()).as("Name of customer %s", key).isEqualTo(name);
        }
        return this;
    }

    public UserAssert matches(CreateUserJsonResponse expected) {
        if (enabled) {
            UserDao row = customer();
            assertThat(row.getId()).as("ID of customer %s", key).isEqualTo(expected.id());
            assertThat(row.getUsername()).as("Login of customer %s", key).isEqualTo(expected.username());
            assertThat(row.getName()).as("Name of customer %s", key).isEqualTo(expected.name());
            hasRole(expected.role());
        }
        return this;
    }

    private UserDao customer() {
        return user.orElseThrow(() -> new AssertionError("Customer " + key + " is missing in PostgreSQL"));
    }
}
