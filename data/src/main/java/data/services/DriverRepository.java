package data.services;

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
import data.models.Driver;

public final class DriverRepository {
    private final DataSource dataSource;

    public DriverRepository() {
        dataSource = StaticUtilities.getDataSource();
    }

    public final long insert(Driver driver) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO drivers"
                + " (organization_id, driver_code, first_name, last_name, date_of_birth,"
                + " license_number, license_class, license_issuing_country, license_expiry_date,"
                + " contact_phone, contact_email, address_line1, address_line2, city,"
                + " state_province, postal_code, hire_date, termination_date, is_active,"
                + " notes)"
                + " VALUES (?, ?, ?, ?, ?,"
                + " ?, ?, ?, ?,"
                + " ?, ?, ?, ?, ?,"
                + " ?, ?, ?, ?, ?,"
                + " ?)"
                + " RETURNING driver_id")) {

                bindParameters(preparedStatement, driver, false);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    resultSet.next();
                    long driverId = resultSet.getObject(1, Long.class);
                    return driverId;
                }
            }
        }
    }

    public final Driver findById(long driverId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT driver_id, organization_id, driver_code, first_name, last_name,"
                + " date_of_birth, license_number, license_class, license_issuing_country,"
                + " license_expiry_date, contact_phone, contact_email, address_line1,"
                + " address_line2, city, state_province, postal_code, hire_date,"
                + " termination_date, is_active, notes, created_at, updated_at"
                + " FROM drivers"
                + " WHERE driver_id = ?")) {

                preparedStatement.setObject(1, driverId, Types.BIGINT);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    boolean hasRow = resultSet.next();
                    if (!hasRow) {
                        return null;
                    }

                    Driver driver = mapRow(resultSet);
                    return driver;
                }
            }
        }
    }

    public final ArrayList<Driver> findAll() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT driver_id, organization_id, driver_code, first_name, last_name,"
                + " date_of_birth, license_number, license_class, license_issuing_country,"
                + " license_expiry_date, contact_phone, contact_email, address_line1,"
                + " address_line2, city, state_province, postal_code, hire_date,"
                + " termination_date, is_active, notes, created_at, updated_at"
                + " FROM drivers"
                + " ORDER BY driver_id")) {

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    ArrayList<Driver> drivers = new ArrayList<>();
                    while (resultSet.next()) {
                        Driver driver = mapRow(resultSet);
                        drivers.add(driver);
                    }
                    return drivers;
                }
            }
        }
    }

    public final boolean update(Driver driver) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "UPDATE drivers"
                + " SET organization_id = ?,"
                + " driver_code = ?,"
                + " first_name = ?,"
                + " last_name = ?,"
                + " date_of_birth = ?,"
                + " license_number = ?,"
                + " license_class = ?,"
                + " license_issuing_country = ?,"
                + " license_expiry_date = ?,"
                + " contact_phone = ?,"
                + " contact_email = ?,"
                + " address_line1 = ?,"
                + " address_line2 = ?,"
                + " city = ?,"
                + " state_province = ?,"
                + " postal_code = ?,"
                + " hire_date = ?,"
                + " termination_date = ?,"
                + " is_active = ?,"
                + " notes = ?,"
                + " updated_at = CURRENT_TIMESTAMP AT TIME ZONE 'UTC'"
                + " WHERE driver_id = ?")) {

                bindParameters(preparedStatement, driver, true);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    public final boolean deleteById(long driverId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(
                "DELETE FROM drivers"
                + " WHERE driver_id = ?")) {

                preparedStatement.setObject(1, driverId, Types.BIGINT);

                int rowsAffected = preparedStatement.executeUpdate();
                return rowsAffected > 0;
            }
        }
    }

    private static final void bindParameters(PreparedStatement preparedStatement, Driver driver, boolean includeId) throws SQLException {
        preparedStatement.setObject(1, driver.organizationId(), Types.BIGINT);
        preparedStatement.setObject(2, driver.driverCode(), Types.VARCHAR);
        preparedStatement.setObject(3, driver.firstName(), Types.VARCHAR);
        preparedStatement.setObject(4, driver.lastName(), Types.VARCHAR);
        preparedStatement.setObject(5, driver.dateOfBirth(), Types.DATE);
        preparedStatement.setObject(6, driver.licenseNumber(), Types.VARCHAR);
        preparedStatement.setObject(7, driver.licenseClass(), Types.VARCHAR);
        preparedStatement.setObject(8, driver.licenseIssuingCountry(), Types.VARCHAR);
        preparedStatement.setObject(9, driver.licenseExpiryDate(), Types.DATE);
        preparedStatement.setObject(10, driver.contactPhone(), Types.VARCHAR);
        preparedStatement.setObject(11, driver.contactEmail(), Types.VARCHAR);
        preparedStatement.setObject(12, driver.addressLine1(), Types.VARCHAR);
        preparedStatement.setObject(13, driver.addressLine2(), Types.VARCHAR);
        preparedStatement.setObject(14, driver.city(), Types.VARCHAR);
        preparedStatement.setObject(15, driver.stateProvince(), Types.VARCHAR);
        preparedStatement.setObject(16, driver.postalCode(), Types.VARCHAR);
        preparedStatement.setObject(17, driver.hireDate(), Types.DATE);
        preparedStatement.setObject(18, driver.terminationDate(), Types.DATE);
        preparedStatement.setObject(19, driver.isActive(), Types.BOOLEAN);
        preparedStatement.setObject(20, driver.notes(), Types.VARCHAR);
        if (includeId) {
            preparedStatement.setObject(21, driver.driverId(), Types.BIGINT);
        }
    }

    private static final Driver mapRow(ResultSet resultSet) throws SQLException {
        Driver driver = new Driver(
            resultSet.getObject(1, Long.class),
            resultSet.getObject(2, Long.class),
            resultSet.getObject(3, String.class),
            resultSet.getObject(4, String.class),
            resultSet.getObject(5, String.class),
            resultSet.getObject(6, LocalDate.class),
            resultSet.getObject(7, String.class),
            resultSet.getObject(8, String.class),
            resultSet.getObject(9, String.class),
            resultSet.getObject(10, LocalDate.class),
            resultSet.getObject(11, String.class),
            resultSet.getObject(12, String.class),
            resultSet.getObject(13, String.class),
            resultSet.getObject(14, String.class),
            resultSet.getObject(15, String.class),
            resultSet.getObject(16, String.class),
            resultSet.getObject(17, String.class),
            resultSet.getObject(18, LocalDate.class),
            resultSet.getObject(19, LocalDate.class),
            resultSet.getObject(20, Boolean.class),
            resultSet.getObject(21, String.class),
            resultSet.getObject(22, LocalDateTime.class),
            resultSet.getObject(23, LocalDateTime.class)
        );
        return driver;
    }
}
