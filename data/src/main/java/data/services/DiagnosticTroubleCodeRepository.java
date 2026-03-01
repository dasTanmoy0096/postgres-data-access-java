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
import data.models.DiagnosticTroubleCode;

public final class DiagnosticTroubleCodeRepository {
    private final DataSource dataSource;

    public DiagnosticTroubleCodeRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(DiagnosticTroubleCode diagnosticTroubleCode) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO diagnostic_trouble_codes"
                + " (vehicle_id, dtc_code, dtc_description, dtc_severity,"
                + " occurrence_timestamp, cleared_timestamp, is_active,"
                + " odometer_at_occurrence_km)"
                + " VALUES (?, ?, ?, ?,"
                + " ?, ?, ?,"
                + " ?)"
                + " RETURNING dtc_id")) {

                bindParameters(preparedStatement, diagnosticTroubleCode, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long dtcId = resultSet.getObject(1, Long.class);
                    return dtcId;
                }
            }
        }
    }

    public final DiagnosticTroubleCode findById(long dtcId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT dtc_id, vehicle_id, dtc_code, dtc_description, dtc_severity,"
                + " occurrence_timestamp, cleared_timestamp, is_active,"
                + " odometer_at_occurrence_km, created_at"
                + " FROM diagnostic_trouble_codes"
                + " WHERE dtc_id = ?")) {

                preparedStatement.setObject(1, dtcId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    DiagnosticTroubleCode diagnosticTroubleCode = mapRow(resultSet);
                    return diagnosticTroubleCode;
                }
            }
        }
    }

    public final ArrayList<DiagnosticTroubleCode> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT dtc_id, vehicle_id, dtc_code, dtc_description, dtc_severity,"
                + " occurrence_timestamp, cleared_timestamp, is_active,"
                + " odometer_at_occurrence_km, created_at"
                + " FROM diagnostic_trouble_codes"
                + " ORDER BY dtc_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<DiagnosticTroubleCode> diagnosticTroubleCodes = new ArrayList<>();
                    while (resultSet.next()) {
                        DiagnosticTroubleCode diagnosticTroubleCode = mapRow(resultSet);
                        diagnosticTroubleCodes.add(diagnosticTroubleCode);
                    }
                    return diagnosticTroubleCodes;
                }
            }
        }
    }

    public final boolean update(DiagnosticTroubleCode diagnosticTroubleCode) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE diagnostic_trouble_codes"
                + " SET vehicle_id = ?,"
                + " dtc_code = ?,"
                + " dtc_description = ?,"
                + " dtc_severity = ?,"
                + " occurrence_timestamp = ?,"
                + " cleared_timestamp = ?,"
                + " is_active = ?,"
                + " odometer_at_occurrence_km = ?"
                + " WHERE dtc_id = ?")) {

                bindParameters(preparedStatement, diagnosticTroubleCode, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long dtcId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM diagnostic_trouble_codes"
                + " WHERE dtc_id = ?")) {

                preparedStatement.setObject(1, dtcId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, DiagnosticTroubleCode diagnosticTroubleCode, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, diagnosticTroubleCode.vehicleId(), Types.BIGINT);
        preparedStatement.setObject(2, diagnosticTroubleCode.dtcCode(), Types.VARCHAR);
        preparedStatement.setObject(3, diagnosticTroubleCode.dtcDescription(), Types.VARCHAR);
        preparedStatement.setObject(4, diagnosticTroubleCode.dtcSeverity(), Types.VARCHAR);
        preparedStatement.setObject(5, diagnosticTroubleCode.occurrenceTimestamp(), Types.TIMESTAMP);
        preparedStatement.setObject(6, diagnosticTroubleCode.clearedTimestamp(), Types.TIMESTAMP);
        preparedStatement.setObject(7, diagnosticTroubleCode.isActive(), Types.BOOLEAN);
        preparedStatement.setObject(8, diagnosticTroubleCode.odometerAtOccurrenceKm(), Types.NUMERIC);
        if (includeId) {
            preparedStatement.setObject(9, diagnosticTroubleCode.dtcId(), Types.BIGINT);
        }
    }

    private static final DiagnosticTroubleCode mapRow(ResultSet resultSet) throws SQLException {
        DiagnosticTroubleCode diagnosticTroubleCode = new DiagnosticTroubleCode(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, String.class),
            resultSet.getObject(4, String.class),
            resultSet.getObject(5, String.class),
            resultSet.getObject(6, LocalDateTime.class),
            resultSet.getObject(7, LocalDateTime.class),
            resultSet.getObject(8, Boolean.class),
            resultSet.getObject(9, BigDecimal.class),
            resultSet.getObject(10, LocalDateTime.class)
        );
        return diagnosticTroubleCode;
    }
}
