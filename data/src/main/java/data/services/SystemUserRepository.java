package data.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;

import javax.sql.DataSource;

import data.StaticUtilities;
import data.models.SystemUser;

public final class SystemUserRepository {
    private final DataSource dataSource;

    public SystemUserRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(SystemUser systemUser) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO system_users"
                + " (organization_id, username, email, password_hash, first_name,"
                + " last_name, role, contact_phone, is_active, last_login_timestamp,"
                + " failed_login_attempts, account_locked_until, password_last_changed)"
                + " VALUES (?, ?, ?, ?, ?,"
                + " ?, ?, ?, ?, ?,"
                + " ?, ?, ?)"
                + " RETURNING user_id")) {

                bindParameters(preparedStatement, systemUser, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long userId = resultSet.getObject(1, Long.class);
                    return userId;
                }
            }
        }
    }

    public final SystemUser findById(long userId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT user_id, organization_id, username, email, password_hash,"
                + " first_name, last_name, role, contact_phone, is_active,"
                + " last_login_timestamp, failed_login_attempts, account_locked_until,"
                + " password_last_changed, created_at, updated_at"
                + " FROM system_users"
                + " WHERE user_id = ?")) {

                preparedStatement.setObject(1, userId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    SystemUser systemUser = mapRow(resultSet);
                    return systemUser;
                }
            }
        }
    }

    public final ArrayList<SystemUser> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT user_id, organization_id, username, email, password_hash,"
                + " first_name, last_name, role, contact_phone, is_active,"
                + " last_login_timestamp, failed_login_attempts, account_locked_until,"
                + " password_last_changed, created_at, updated_at"
                + " FROM system_users"
                + " ORDER BY user_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<SystemUser> systemUsers = new ArrayList<>();
                    while (resultSet.next()) {
                        SystemUser systemUser = mapRow(resultSet);
                        systemUsers.add(systemUser);
                    }
                    return systemUsers;
                }
            }
        }
    }

    public final boolean update(SystemUser systemUser) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE system_users"
                + " SET organization_id = ?,"
                + " username = ?,"
                + " email = ?,"
                + " password_hash = ?,"
                + " first_name = ?,"
                + " last_name = ?,"
                + " role = ?,"
                + " contact_phone = ?,"
                + " is_active = ?,"
                + " last_login_timestamp = ?,"
                + " failed_login_attempts = ?,"
                + " account_locked_until = ?,"
                + " password_last_changed = ?,"
                + " updated_at = CURRENT_TIMESTAMP AT TIME ZONE 'UTC'"
                + " WHERE user_id = ?")) {

                bindParameters(preparedStatement, systemUser, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long userId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM system_users"
                + " WHERE user_id = ?")) {

                preparedStatement.setObject(1, userId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, SystemUser systemUser, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, systemUser.organizationId(), Types.BIGINT);
        preparedStatement.setObject(2, systemUser.username(), Types.VARCHAR);
        preparedStatement.setObject(3, systemUser.email(), Types.VARCHAR);
        preparedStatement.setObject(4, systemUser.passwordHash(), Types.VARCHAR);
        preparedStatement.setObject(5, systemUser.firstName(), Types.VARCHAR);
        preparedStatement.setObject(6, systemUser.lastName(), Types.VARCHAR);
        preparedStatement.setObject(7, systemUser.role(), Types.VARCHAR);
        preparedStatement.setObject(8, systemUser.contactPhone(), Types.VARCHAR);
        preparedStatement.setObject(9, systemUser.isActive(), Types.BOOLEAN);
        preparedStatement.setObject(10, systemUser.lastLoginTimestamp(), Types.TIMESTAMP);
        preparedStatement.setObject(11, systemUser.failedLoginAttempts(), Types.INTEGER);
        preparedStatement.setObject(12, systemUser.accountLockedUntil(), Types.TIMESTAMP);
        preparedStatement.setObject(13, systemUser.passwordLastChanged(), Types.TIMESTAMP);
        if (includeId) {
            preparedStatement.setObject(14, systemUser.userId(), Types.BIGINT);
        }
    }

    private static final SystemUser mapRow(ResultSet resultSet) throws SQLException {
        SystemUser systemUser = new SystemUser(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, String.class),
            resultSet.getObject(4, String.class),
            resultSet.getObject(5, String.class),
            resultSet.getObject(6, String.class),
            resultSet.getObject(7, String.class),
            resultSet.getObject(8, String.class),
            resultSet.getObject(9, String.class),
            resultSet.getObject(10, Boolean.class),
            resultSet.getObject(11, LocalDateTime.class),
            resultSet.getObject(12, Integer.class),
            resultSet.getObject(13, LocalDateTime.class),
            resultSet.getObject(14, LocalDateTime.class),
            resultSet.getObject(15, LocalDateTime.class),
            resultSet.getObject(16, LocalDateTime.class)
        );
        return systemUser;
    }
}
