package api.requests.skelethon.step;

import api.database.Column;
import api.database.Condition;
import api.database.DBRequest;
import api.database.Table;
import api.dao.UserDao;
import api.dao.AccountDao;
import allure.StepLogger;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class DataBaseSteps {
    protected static final config.Config CFG = config.Config.getInstance();

    public static UserDao getUserByUsername(String username) {
        return row(Table.CUSTOMERS, Column.USERNAME, username, UserDao.class);
    }

    public static UserDao getUserById(Long id) {
        return row(Table.CUSTOMERS, Column.ID, id, UserDao.class);
    }

    public static UserDao getUserByRole(String role) {
        return row(Table.CUSTOMERS, Column.ROLE, role, UserDao.class);
    }

    public static AccountDao getAccountByAccountNumber(String accountNumber) {
        return row(Table.ACCOUNTS, Column.ACCOUNT_NUMBER, accountNumber, AccountDao.class);
    }

    public static AccountDao getAccountById(Long id) {
        return row(Table.ACCOUNTS, Column.ID, id, AccountDao.class);
    }

    public static AccountDao getAccountByCustomerId(Long customerId) {
        return row(Table.ACCOUNTS, Column.CUSTOMER_ID, customerId, AccountDao.class);
    }

    private static <T> T row(Table table, Column column, Object value, Class<T> type) {
        return StepLogger.log("Read " + table.sql() + " by " + column.sql(), () ->
            DBRequest.builder()
                .requestType(DBRequest.RequestType.SELECT)
                .table(table.sql())
                .where(Condition.equalTo(column.sql(), value))
                .extractAs(type)
        );
    }

    public static void updateAccountBalance(Long accountId, Double newBalance) {
        StepLogger.log("Update account balance in database for account ID: " + accountId + " to: " + newBalance, () -> {
            try (Connection connection = DriverManager.getConnection(
                    CFG.nbankJdbcUrl(),
                    CFG.dbUsername(),
                    CFG.dbPassword())) {

                String sql = "UPDATE %s SET %s = ? WHERE %s = ?".formatted(
                    Table.ACCOUNTS.sql(), Column.BALANCE.sql(), Column.ID.sql()
                );
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setDouble(1, newBalance);
                    statement.setLong(2, accountId);
                    int rowsAffected = statement.executeUpdate();

                    if (rowsAffected == 0) {
                        throw new RuntimeException("No account found with ID: " + accountId);
                    }

                    return rowsAffected;
                }
            } catch (SQLException e) {
                throw new RuntimeException("Failed to update account balance", e);
            }
        });
    }
}