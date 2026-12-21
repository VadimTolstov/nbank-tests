package api.database;

import java.util.Locale;

/** Имена таблиц в запросах к банковской базе данных. */
public enum Table {
    CUSTOMERS,
    ACCOUNTS;

    public String sql() {
        return name().toLowerCase(Locale.ROOT);
    }
}
