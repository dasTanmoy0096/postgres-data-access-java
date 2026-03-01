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
import data.models.AuditLog;

public final class AuditLogRepository {
    private final DataSource dataSource;

    public AuditLogRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(AuditLog auditLog) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO audit_logs"
                + " (user_id, action_type, action_timestamp, entity_type, entity_id,"
                + " action_description, old_values, new_values, ip_address, user_agent,"
                + " status, error_message)"
                + " VALUES (?, ?, ?, ?, ?,"
                + " ?, ?, ?, ?, ?,"
                + " ?, ?)"
                + " RETURNING audit_log_id")) {

                bindParameters(preparedStatement, auditLog, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long auditLogId = resultSet.getObject(1, Long.class);
                    return auditLogId;
                }
            }
        }
    }

    public final AuditLog findById(long auditLogId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT audit_log_id, user_id, action_type, action_timestamp,"
                + " entity_type, entity_id, action_description, old_values,"
                + " new_values, ip_address, user_agent, status,"
                + " error_message, created_at"
                + " FROM audit_logs"
                + " WHERE audit_log_id = ?")) {

                preparedStatement.setObject(1, auditLogId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    AuditLog auditLog = mapRow(resultSet);
                    return auditLog;
                }
            }
        }
    }

    public final ArrayList<AuditLog> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT audit_log_id, user_id, action_type, action_timestamp,"
                + " entity_type, entity_id, action_description, old_values,"
                + " new_values, ip_address, user_agent, status,"
                + " error_message, created_at"
                + " FROM audit_logs"
                + " ORDER BY audit_log_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<AuditLog> auditLogs = new ArrayList<>();
                    while (resultSet.next()) {
                        AuditLog auditLog = mapRow(resultSet);
                        auditLogs.add(auditLog);
                    }
                    return auditLogs;
                }
            }
        }
    }

    public final boolean update(AuditLog auditLog) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE audit_logs"
                + " SET user_id = ?,"
                + " action_type = ?,"
                + " action_timestamp = ?,"
                + " entity_type = ?,"
                + " entity_id = ?,"
                + " action_description = ?,"
                + " old_values = ?,"
                + " new_values = ?,"
                + " ip_address = ?,"
                + " user_agent = ?,"
                + " status = ?,"
                + " error_message = ?"
                + " WHERE audit_log_id = ?")) {

                bindParameters(preparedStatement, auditLog, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long auditLogId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM audit_logs"
                + " WHERE audit_log_id = ?")) {

                preparedStatement.setObject(1, auditLogId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, AuditLog auditLog, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, auditLog.userId(), Types.BIGINT);
        preparedStatement.setObject(2, auditLog.actionType(), Types.VARCHAR);
        preparedStatement.setObject(3, auditLog.actionTimestamp(), Types.TIMESTAMP);
        preparedStatement.setObject(4, auditLog.entityType(), Types.VARCHAR);
        preparedStatement.setObject(5, auditLog.entityId(), Types.BIGINT);
        preparedStatement.setObject(6, auditLog.actionDescription(), Types.VARCHAR);
        preparedStatement.setObject(7, auditLog.oldValues(), Types.VARCHAR);
        preparedStatement.setObject(8, auditLog.newValues(), Types.VARCHAR);
        preparedStatement.setObject(9, auditLog.ipAddress(), Types.VARCHAR);
        preparedStatement.setObject(10, auditLog.userAgent(), Types.VARCHAR);
        preparedStatement.setObject(11, auditLog.status(), Types.VARCHAR);
        preparedStatement.setObject(12, auditLog.errorMessage(), Types.VARCHAR);
        if (includeId) {
            preparedStatement.setObject(13, auditLog.auditLogId(), Types.BIGINT);
        }
    }

    private static final AuditLog mapRow(ResultSet resultSet) throws SQLException {
        AuditLog auditLog = new AuditLog(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, String.class),
            resultSet.getObject(4, LocalDateTime.class),
            resultSet.getObject(5, String.class),
            resultSet.getObject(6, Long.class),
            resultSet.getObject(7, String.class),
            resultSet.getObject(8, String.class),
            resultSet.getObject(9, String.class),
            resultSet.getObject(10, String.class),
            resultSet.getObject(11, String.class),
            resultSet.getObject(12, String.class),
            resultSet.getObject(13, String.class),
            resultSet.getObject(14, LocalDateTime.class)
        );
        return auditLog;
    }
}
