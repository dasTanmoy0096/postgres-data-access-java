package data.services;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

import javax.sql.DataSource;

import data.StaticUtilities;
import data.models.DriverSafetyScore;

public final class DriverSafetyScoreRepository {
    private final DataSource dataSource;

    public DriverSafetyScoreRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(DriverSafetyScore driverSafetyScore) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO driver_safety_scores"
                + " (driver_id, evaluation_period_start, evaluation_period_end, total_trips,"
                + " total_distance_km, total_duration_hours, harsh_acceleration_count,"
                + " harsh_braking_count, harsh_cornering_count, speeding_count, idling_minutes,"
                + " overall_score, acceleration_score, braking_score, cornering_score,"
                + " speeding_score, efficiency_score)"
                + " VALUES (?, ?, ?, ?,"
                + " ?, ?, ?,"
                + " ?, ?, ?, ?,"
                + " ?, ?, ?, ?,"
                + " ?, ?)"
                + " RETURNING safety_score_id")) {

                bindParameters(preparedStatement, driverSafetyScore, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long safetyScoreId = resultSet.getObject(1, Long.class);
                    return safetyScoreId;
                }
            }
        }
    }

    public final DriverSafetyScore findById(long safetyScoreId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT safety_score_id, driver_id, evaluation_period_start, evaluation_period_end,"
                + " total_trips, total_distance_km, total_duration_hours, harsh_acceleration_count,"
                + " harsh_braking_count, harsh_cornering_count, speeding_count, idling_minutes,"
                + " overall_score, acceleration_score, braking_score, cornering_score,"
                + " speeding_score, efficiency_score, created_at"
                + " FROM driver_safety_scores"
                + " WHERE safety_score_id = ?")) {

                preparedStatement.setObject(1, safetyScoreId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    DriverSafetyScore driverSafetyScore = mapRow(resultSet);
                    return driverSafetyScore;
                }
            }
        }
    }

    public final ArrayList<DriverSafetyScore> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT safety_score_id, driver_id, evaluation_period_start, evaluation_period_end,"
                + " total_trips, total_distance_km, total_duration_hours, harsh_acceleration_count,"
                + " harsh_braking_count, harsh_cornering_count, speeding_count, idling_minutes,"
                + " overall_score, acceleration_score, braking_score, cornering_score,"
                + " speeding_score, efficiency_score, created_at"
                + " FROM driver_safety_scores"
                + " ORDER BY safety_score_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<DriverSafetyScore> driverSafetyScores = new ArrayList<>();
                    while (resultSet.next()) {
                        DriverSafetyScore driverSafetyScore = mapRow(resultSet);
                        driverSafetyScores.add(driverSafetyScore);
                    }
                    return driverSafetyScores;
                }
            }
        }
    }

    public final boolean update(DriverSafetyScore driverSafetyScore) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE driver_safety_scores"
                + " SET driver_id = ?,"
                + " evaluation_period_start = ?,"
                + " evaluation_period_end = ?,"
                + " total_trips = ?,"
                + " total_distance_km = ?,"
                + " total_duration_hours = ?,"
                + " harsh_acceleration_count = ?,"
                + " harsh_braking_count = ?,"
                + " harsh_cornering_count = ?,"
                + " speeding_count = ?,"
                + " idling_minutes = ?,"
                + " overall_score = ?,"
                + " acceleration_score = ?,"
                + " braking_score = ?,"
                + " cornering_score = ?,"
                + " speeding_score = ?,"
                + " efficiency_score = ?"
                + " WHERE safety_score_id = ?")) {

                bindParameters(preparedStatement, driverSafetyScore, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long safetyScoreId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM driver_safety_scores"
                + " WHERE safety_score_id = ?")) {

                preparedStatement.setObject(1, safetyScoreId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, DriverSafetyScore driverSafetyScore, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, driverSafetyScore.driverId(), Types.BIGINT);
        preparedStatement.setObject(2, driverSafetyScore.evaluationPeriodStart(), Types.DATE);
        preparedStatement.setObject(3, driverSafetyScore.evaluationPeriodEnd(), Types.DATE);
        preparedStatement.setObject(4, driverSafetyScore.totalTrips(), Types.INTEGER);
        preparedStatement.setObject(5, driverSafetyScore.totalDistanceKm(), Types.NUMERIC);
        preparedStatement.setObject(6, driverSafetyScore.totalDurationHours(), Types.NUMERIC);
        preparedStatement.setObject(7, driverSafetyScore.harshAccelerationCount(), Types.INTEGER);
        preparedStatement.setObject(8, driverSafetyScore.harshBrakingCount(), Types.INTEGER);
        preparedStatement.setObject(9, driverSafetyScore.harshCorneringCount(), Types.INTEGER);
        preparedStatement.setObject(10, driverSafetyScore.speedingCount(), Types.INTEGER);
        preparedStatement.setObject(11, driverSafetyScore.idlingMinutes(), Types.INTEGER);
        preparedStatement.setObject(12, driverSafetyScore.overallScore(), Types.NUMERIC);
        preparedStatement.setObject(13, driverSafetyScore.accelerationScore(), Types.NUMERIC);
        preparedStatement.setObject(14, driverSafetyScore.brakingScore(), Types.NUMERIC);
        preparedStatement.setObject(15, driverSafetyScore.corneringScore(), Types.NUMERIC);
        preparedStatement.setObject(16, driverSafetyScore.speedingScore(), Types.NUMERIC);
        preparedStatement.setObject(17, driverSafetyScore.efficiencyScore(), Types.NUMERIC);
        if (includeId) {
            preparedStatement.setObject(18, driverSafetyScore.safetyScoreId(), Types.BIGINT);
        }
    }

    private static final DriverSafetyScore mapRow(ResultSet resultSet) throws SQLException {
        DriverSafetyScore driverSafetyScore = new DriverSafetyScore(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, LocalDate.class),
            resultSet.getObject(4, LocalDate.class),
            resultSet.getObject(5, Integer.class),
            resultSet.getObject(6, BigDecimal.class),
            resultSet.getObject(7, BigDecimal.class),
            resultSet.getObject(8, Integer.class),
            resultSet.getObject(9, Integer.class),
            resultSet.getObject(10, Integer.class),
            resultSet.getObject(11, Integer.class),
            resultSet.getObject(12, Integer.class),
            resultSet.getObject(13, BigDecimal.class),
            resultSet.getObject(14, BigDecimal.class),
            resultSet.getObject(15, BigDecimal.class),
            resultSet.getObject(16, BigDecimal.class),
            resultSet.getObject(17, BigDecimal.class),
            resultSet.getObject(18, BigDecimal.class),
            resultSet.getObject(19, LocalDateTime.class)
        );
        return driverSafetyScore;
    }
}
