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
import data.models.UserSession;

public final class UserSessionRepository {
    private final DataSource dataSource;

    public UserSessionRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(UserSession userSession) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO user_sessions"
                + " (user_id, session_token, login_timestamp, logout_timestamp,"
                + " ip_address, user_agent, is_active)"
                + " VALUES (?, ?, ?, ?,"
                + " ?, ?, ?)"
                + " RETURNING session_id")) {

                bindParameters(preparedStatement, userSession, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long sessionId = resultSet.getObject(1, Long.class);
                    return sessionId;
                }
            }
        }
    }

    public final UserSession findById(long sessionId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT session_id, user_id, session_token, login_timestamp,"
                + " logout_timestamp, ip_address, user_agent, is_active, created_at"
                + " FROM user_sessions"
                + " WHERE session_id = ?")) {

                preparedStatement.setObject(1, sessionId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    UserSession userSession = mapRow(resultSet);
                    return userSession;
                }
            }
        }
    }

    public final ArrayList<UserSession> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT session_id, user_id, session_token, login_timestamp,"
                + " logout_timestamp, ip_address, user_agent, is_active, created_at"
                + " FROM user_sessions"
                + " ORDER BY session_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<UserSession> userSessions = new ArrayList<>();
                    while (resultSet.next()) {
                        UserSession userSession = mapRow(resultSet);
                        userSessions.add(userSession);
                    }
                    return userSessions;
                }
            }
        }
    }

    public final boolean update(UserSession userSession) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE user_sessions"
                + " SET user_id = ?,"
                + " session_token = ?,"
                + " login_timestamp = ?,"
                + " logout_timestamp = ?,"
                + " ip_address = ?,"
                + " user_agent = ?,"
                + " is_active = ?"
                + " WHERE session_id = ?")) {

                bindParameters(preparedStatement, userSession, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long sessionId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM user_sessions"
                + " WHERE session_id = ?")) {

                preparedStatement.setObject(1, sessionId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, UserSession userSession, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, userSession.userId(), Types.BIGINT);
        preparedStatement.setObject(2, userSession.sessionToken(), Types.VARCHAR);
        preparedStatement.setObject(3, userSession.loginTimestamp(), Types.TIMESTAMP);
        preparedStatement.setObject(4, userSession.logoutTimestamp(), Types.TIMESTAMP);
        preparedStatement.setObject(5, userSession.ipAddress(), Types.VARCHAR);
        preparedStatement.setObject(6, userSession.userAgent(), Types.VARCHAR);
        preparedStatement.setObject(7, userSession.isActive(), Types.BOOLEAN);
        if (includeId) {
            preparedStatement.setObject(8, userSession.sessionId(), Types.BIGINT);
        }
    }

    private static final UserSession mapRow(ResultSet resultSet) throws SQLException {
        UserSession userSession = new UserSession(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, String.class),
            resultSet.getObject(4, LocalDateTime.class),
            resultSet.getObject(5, LocalDateTime.class),
            resultSet.getObject(6, String.class),
            resultSet.getObject(7, String.class),
            resultSet.getObject(8, Boolean.class),
            resultSet.getObject(9, LocalDateTime.class)
        );
        return userSession;
    }
}
