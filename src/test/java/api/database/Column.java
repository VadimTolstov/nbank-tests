package api.database;

import java.util.Locale;

/** Имена колонок в запросах к банковской базе данных. */
public enum Column {
    ID,
    USERNAME,
    PASSWORD,
    ROLE,
    NAME,
    ACCOUNT_NUMBER,
    BALANCE,
    CUSTOMER_ID;

    public String sql() {
        return name().toLowerCase(Locale.ROOT);
    }
}
