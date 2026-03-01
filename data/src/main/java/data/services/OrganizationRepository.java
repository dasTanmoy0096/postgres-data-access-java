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
import data.models.Organization;

public final class OrganizationRepository {
    private final DataSource dataSource;

    public OrganizationRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(Organization organization) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO organizations"
                + " (organization_name, organization_code, industry_type, country_code, timezone,"
                + " contact_email, contact_phone, address_line1, address_line2, city,"
                + " state_province, postal_code, is_active)"
                + " VALUES (?, ?, ?, ?, ?,"
                + " ?, ?, ?, ?, ?,"
                + " ?, ?, ?)"
                + " RETURNING organization_id")) {

                bindParameters(preparedStatement, organization, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long organizationId = resultSet.getObject(1, Long.class);
                    return organizationId;
                }
            }
        }
    }

    public final Organization findById(long organizationId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT organization_id, organization_name, organization_code, industry_type,"
                + " country_code, timezone, contact_email, contact_phone, address_line1,"
                + " address_line2, city, state_province, postal_code, is_active,"
                + " created_at, updated_at"
                + " FROM organizations"
                + " WHERE organization_id = ?")) {

                preparedStatement.setObject(1, organizationId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    Organization organization = mapRow(resultSet);
                    return organization;
                }
            }
        }
    }

    public final ArrayList<Organization> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT organization_id, organization_name, organization_code, industry_type,"
                + " country_code, timezone, contact_email, contact_phone, address_line1,"
                + " address_line2, city, state_province, postal_code, is_active,"
                + " created_at, updated_at"
                + " FROM organizations"
                + " ORDER BY organization_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<Organization> organizations = new ArrayList<>();
                    while (resultSet.next()) {
                        Organization organization = mapRow(resultSet);
                        organizations.add(organization);
                    }
                    return organizations;
                }
            }
        }
    }

    public final boolean update(Organization organization) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE organizations"
                + " SET organization_name = ?,"
                + " organization_code = ?,"
                + " industry_type = ?,"
                + " country_code = ?,"
                + " timezone = ?,"
                + " contact_email = ?,"
                + " contact_phone = ?,"
                + " address_line1 = ?,"
                + " address_line2 = ?,"
                + " city = ?,"
                + " state_province = ?,"
                + " postal_code = ?,"
                + " is_active = ?,"
                + " updated_at = CURRENT_TIMESTAMP AT TIME ZONE 'UTC'"
                + " WHERE organization_id = ?")) {

                bindParameters(preparedStatement, organization, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long organizationId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM organizations"
                + " WHERE organization_id = ?")) {

                preparedStatement.setObject(1, organizationId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, Organization organization, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, organization.organizationName(), Types.VARCHAR);
        preparedStatement.setObject(2, organization.organizationCode(), Types.VARCHAR);
        preparedStatement.setObject(3, organization.industryType(), Types.VARCHAR);
        preparedStatement.setObject(4, organization.countryCode(), Types.CHAR);
        preparedStatement.setObject(5, organization.timezone(), Types.VARCHAR);
        preparedStatement.setObject(6, organization.contactEmail(), Types.VARCHAR);
        preparedStatement.setObject(7, organization.contactPhone(), Types.VARCHAR);
        preparedStatement.setObject(8, organization.addressLine1(), Types.VARCHAR);
        preparedStatement.setObject(9, organization.addressLine2(), Types.VARCHAR);
        preparedStatement.setObject(10, organization.city(), Types.VARCHAR);
        preparedStatement.setObject(11, organization.stateProvince(), Types.VARCHAR);
        preparedStatement.setObject(12, organization.postalCode(), Types.VARCHAR);
        preparedStatement.setObject(13, organization.isActive(), Types.BOOLEAN);
        if (includeId) {
            preparedStatement.setObject(14, organization.organizationId(), Types.BIGINT);
        }
    }

    private static final Organization mapRow(ResultSet resultSet) throws SQLException {
        Organization organization = new Organization(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, String.class),
            resultSet.getObject(3, String.class),
            resultSet.getObject(4, String.class),
            resultSet.getObject(5, String.class),
            resultSet.getObject(6, String.class),
            resultSet.getObject(7, String.class),
            resultSet.getObject(8, String.class),
            resultSet.getObject(9, String.class),
            resultSet.getObject(10, String.class),
            resultSet.getObject(11, String.class),
            resultSet.getObject(12, String.class),
            resultSet.getObject(13, String.class),
            resultSet.getObject(14, Boolean.class),
            resultSet.getObject(15, LocalDateTime.class),
            resultSet.getObject(16, LocalDateTime.class)
        );
        return organization;
    }
}
