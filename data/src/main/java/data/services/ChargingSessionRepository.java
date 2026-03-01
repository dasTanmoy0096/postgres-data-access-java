package data.services;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;

import javax.sql.DataSource;

import data.StaticUtilities;
import data.models.ChargingSession;

public final class ChargingSessionRepository {
    private final DataSource dataSource;

    public ChargingSessionRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(ChargingSession chargingSession) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO charging_sessions"
                + " (vehicle_id, driver_id, session_start_timestamp, session_end_timestamp,"
                + " charging_station_name, charging_station_location, latitude, longitude,"
                + " charger_type, start_charge_percent, end_charge_percent,"
                + " energy_delivered_kwh, charging_rate_kw, cost_per_kwh, total_cost,"
                + " session_duration_minutes, payment_method, receipt_number, notes)"
                + " VALUES (?, ?, ?, ?,"
                + " ?, ?, ?, ?,"
                + " ?, ?, ?,"
                + " ?, ?, ?, ?,"
                + " ?, ?, ?, ?)"
                + " RETURNING charging_session_id")) {

                bindParameters(preparedStatement, chargingSession, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long chargingSessionId = resultSet.getObject(1, Long.class);
                    return chargingSessionId;
                }
            }
        }
    }

    public final ChargingSession findById(long chargingSessionId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT charging_session_id, vehicle_id, driver_id,"
                + " session_start_timestamp, session_end_timestamp,"
                + " charging_station_name, charging_station_location, latitude, longitude,"
                + " charger_type, start_charge_percent, end_charge_percent,"
                + " energy_delivered_kwh, charging_rate_kw, cost_per_kwh, total_cost,"
                + " session_duration_minutes, payment_method, receipt_number, notes, created_at"
                + " FROM charging_sessions"
                + " WHERE charging_session_id = ?")) {

                preparedStatement.setObject(1, chargingSessionId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    ChargingSession chargingSession = mapRow(resultSet);
                    return chargingSession;
                }
            }
        }
    }

    public final ArrayList<ChargingSession> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT charging_session_id, vehicle_id, driver_id,"
                + " session_start_timestamp, session_end_timestamp,"
                + " charging_station_name, charging_station_location, latitude, longitude,"
                + " charger_type, start_charge_percent, end_charge_percent,"
                + " energy_delivered_kwh, charging_rate_kw, cost_per_kwh, total_cost,"
                + " session_duration_minutes, payment_method, receipt_number, notes, created_at"
                + " FROM charging_sessions"
                + " ORDER BY charging_session_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<ChargingSession> chargingSessions = new ArrayList<>();
                    while (resultSet.next()) {
                        ChargingSession chargingSession = mapRow(resultSet);
                        chargingSessions.add(chargingSession);
                    }
                    return chargingSessions;
                }
            }
        }
    }

    public final boolean update(ChargingSession chargingSession) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE charging_sessions"
                + " SET vehicle_id = ?,"
                + " driver_id = ?,"
                + " session_start_timestamp = ?,"
                + " session_end_timestamp = ?,"
                + " charging_station_name = ?,"
                + " charging_station_location = ?,"
                + " latitude = ?,"
                + " longitude = ?,"
                + " charger_type = ?,"
                + " start_charge_percent = ?,"
                + " end_charge_percent = ?,"
                + " energy_delivered_kwh = ?,"
                + " charging_rate_kw = ?,"
                + " cost_per_kwh = ?,"
                + " total_cost = ?,"
                + " session_duration_minutes = ?,"
                + " payment_method = ?,"
                + " receipt_number = ?,"
                + " notes = ?"
                + " WHERE charging_session_id = ?")) {

                bindParameters(preparedStatement, chargingSession, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long chargingSessionId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM charging_sessions"
                + " WHERE charging_session_id = ?")) {

                preparedStatement.setObject(1, chargingSessionId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, ChargingSession chargingSession, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, chargingSession.vehicleId(), Types.BIGINT);
        preparedStatement.setObject(2, chargingSession.driverId(), Types.BIGINT);
        preparedStatement.setObject(3, chargingSession.sessionStartTimestamp(), Types.TIMESTAMP);
        preparedStatement.setObject(4, chargingSession.sessionEndTimestamp(), Types.TIMESTAMP);
        preparedStatement.setObject(5, chargingSession.chargingStationName(), Types.VARCHAR);
        preparedStatement.setObject(6, chargingSession.chargingStationLocation(), Types.VARCHAR);
        preparedStatement.setObject(7, chargingSession.latitude(), Types.NUMERIC);
        preparedStatement.setObject(8, chargingSession.longitude(), Types.NUMERIC);
        preparedStatement.setObject(9, chargingSession.chargerType(), Types.VARCHAR);
        preparedStatement.setObject(10, chargingSession.startChargePercent(), Types.NUMERIC);
        preparedStatement.setObject(11, chargingSession.endChargePercent(), Types.NUMERIC);
        preparedStatement.setObject(12, chargingSession.energyDeliveredKwh(), Types.NUMERIC);
        preparedStatement.setObject(13, chargingSession.chargingRateKw(), Types.NUMERIC);
        preparedStatement.setObject(14, chargingSession.costPerKwh(), Types.NUMERIC);
        preparedStatement.setObject(15, chargingSession.totalCost(), Types.NUMERIC);
        preparedStatement.setObject(16, chargingSession.sessionDurationMinutes(), Types.INTEGER);
        preparedStatement.setObject(17, chargingSession.paymentMethod(), Types.VARCHAR);
        preparedStatement.setObject(18, chargingSession.receiptNumber(), Types.VARCHAR);
        preparedStatement.setObject(19, chargingSession.notes(), Types.VARCHAR);
        if (includeId) {
            preparedStatement.setObject(20, chargingSession.chargingSessionId(), Types.BIGINT);
        }
    }

    private static final ChargingSession mapRow(ResultSet resultSet) throws SQLException {
        ChargingSession chargingSession = new ChargingSession(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, Long.class),
            resultSet.getObject(4, LocalDateTime.class),
            resultSet.getObject(5, LocalDateTime.class),
            resultSet.getObject(6, String.class),
            resultSet.getObject(7, String.class),
            resultSet.getObject(8, BigDecimal.class),
            resultSet.getObject(9, BigDecimal.class),
            resultSet.getObject(10, String.class),
            resultSet.getObject(11, BigDecimal.class),
            resultSet.getObject(12, BigDecimal.class),
            resultSet.getObject(13, BigDecimal.class),
            resultSet.getObject(14, BigDecimal.class),
            resultSet.getObject(15, BigDecimal.class),
            resultSet.getObject(16, BigDecimal.class),
            resultSet.getObject(17, Integer.class),
            resultSet.getObject(18, String.class),
            resultSet.getObject(19, String.class),
            resultSet.getObject(20, String.class),
            resultSet.getObject(21, LocalDateTime.class)
        );
        return chargingSession;
    }
}
