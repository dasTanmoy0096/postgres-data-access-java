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
import data.models.AlertRule;

public final class AlertRuleRepository {
    private final DataSource dataSource;

    public AlertRuleRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(AlertRule alertRule) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO alert_rules"
                + " (organization_id, rule_name, rule_type, rule_category, rule_condition,"
                + " threshold_value, severity_level, description, is_active)"
                + " VALUES (?, ?, ?, ?, ?,"
                + " ?, ?, ?, ?)"
                + " RETURNING alert_rule_id")) {

                bindParameters(preparedStatement, alertRule, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long alertRuleId = resultSet.getObject(1, Long.class);
                    return alertRuleId;
                }
            }
        }
    }

    public final AlertRule findById(long alertRuleId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT alert_rule_id, organization_id, rule_name, rule_type, rule_category,"
                + " rule_condition, threshold_value, severity_level, description, is_active,"
                + " created_at, updated_at"
                + " FROM alert_rules"
                + " WHERE alert_rule_id = ?")) {

                preparedStatement.setObject(1, alertRuleId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    AlertRule alertRule = mapRow(resultSet);
                    return alertRule;
                }
            }
        }
    }

    public final ArrayList<AlertRule> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT alert_rule_id, organization_id, rule_name, rule_type, rule_category,"
                + " rule_condition, threshold_value, severity_level, description, is_active,"
                + " created_at, updated_at"
                + " FROM alert_rules"
                + " ORDER BY alert_rule_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<AlertRule> alertRules = new ArrayList<>();
                    while (resultSet.next()) {
                        AlertRule alertRule = mapRow(resultSet);
                        alertRules.add(alertRule);
                    }
                    return alertRules;
                }
            }
        }
    }

    public final boolean update(AlertRule alertRule) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE alert_rules"
                + " SET organization_id = ?,"
                + " rule_name = ?,"
                + " rule_type = ?,"
                + " rule_category = ?,"
                + " rule_condition = ?,"
                + " threshold_value = ?,"
                + " severity_level = ?,"
                + " description = ?,"
                + " is_active = ?,"
                + " updated_at = CURRENT_TIMESTAMP AT TIME ZONE 'UTC'"
                + " WHERE alert_rule_id = ?")) {

                bindParameters(preparedStatement, alertRule, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long alertRuleId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM alert_rules"
                + " WHERE alert_rule_id = ?")) {

                preparedStatement.setObject(1, alertRuleId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, AlertRule alertRule, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, alertRule.organizationId(), Types.BIGINT);
        preparedStatement.setObject(2, alertRule.ruleName(), Types.VARCHAR);
        preparedStatement.setObject(3, alertRule.ruleType(), Types.VARCHAR);
        preparedStatement.setObject(4, alertRule.ruleCategory(), Types.VARCHAR);
        preparedStatement.setObject(5, alertRule.ruleCondition(), Types.VARCHAR);
        preparedStatement.setObject(6, alertRule.thresholdValue(), Types.NUMERIC);
        preparedStatement.setObject(7, alertRule.severityLevel(), Types.VARCHAR);
        preparedStatement.setObject(8, alertRule.description(), Types.VARCHAR);
        preparedStatement.setObject(9, alertRule.isActive(), Types.BOOLEAN);
        if (includeId) {
            preparedStatement.setObject(10, alertRule.alertRuleId(), Types.BIGINT);
        }
    }

    private static final AlertRule mapRow(ResultSet resultSet) throws SQLException {
        AlertRule alertRule = new AlertRule(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, String.class),
            resultSet.getObject(4, String.class),
            resultSet.getObject(5, String.class),
            resultSet.getObject(6, String.class),
            resultSet.getObject(7, BigDecimal.class),
            resultSet.getObject(8, String.class),
            resultSet.getObject(9, String.class),
            resultSet.getObject(10, Boolean.class),
            resultSet.getObject(11, LocalDateTime.class),
            resultSet.getObject(12, LocalDateTime.class)
        );
        return alertRule;
    }
}
