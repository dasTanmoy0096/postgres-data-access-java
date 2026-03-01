package data.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.sql.SQLException;

import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.VehicleSensor;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class VehicleSensorRepositoryTests {
    private final long sensorTypeId;
    private final long vehicleId;

    public VehicleSensorRepositoryTests(TestDataFixture testDataFixture) {
        sensorTypeId = testDataFixture.getSensorTypeId();
        vehicleId = testDataFixture.getVehicleId();
    }

    @Test
    public final void findById_ShouldReturnVehicleSensor_WhenIdExists() throws SQLException {
        VehicleSensorRepository repository = new VehicleSensorRepository();

        VehicleSensor testSensor = new VehicleSensor(
            0L, vehicleId, sensorTypeId, "SN-002", "Honeywell",
            "TempSensor T3", LocalDate.of(2025, 3, 10), LocalDate.of(2025, 3, 10),
            LocalDate.of(2026, 3, 10), new BigDecimal("50.00"), true, LocalDate.of(2026, 6, 10), "Test notes",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testSensor);

        VehicleSensor found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.vehicleSensorId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(sensorTypeId, found.sensorTypeId());
        Assertions.assertEquals("SN-002", found.sensorSerialNumber());
        Assertions.assertEquals("Honeywell", found.sensorManufacturer());
        Assertions.assertEquals("TempSensor T3", found.sensorModel());
        Assertions.assertEquals(LocalDate.of(2025, 3, 10), found.installationDate());
        Assertions.assertEquals(LocalDate.of(2025, 3, 10), found.calibrationDate());
        Assertions.assertEquals(LocalDate.of(2026, 3, 10), found.nextCalibrationDate());
        Assertions.assertEquals(0, new BigDecimal("50.00").compareTo(found.samplingRateHz()));
        Assertions.assertTrue(found.isActive());
        Assertions.assertEquals(LocalDate.of(2026, 6, 10), found.deactivationDate());
        Assertions.assertEquals("Test notes", found.notes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        VehicleSensorRepository repository = new VehicleSensorRepository();
        VehicleSensor testSensor = new VehicleSensor(
            0L, vehicleId, sensorTypeId, null, null,
            null, null, null,
            null, null, true, null, null,
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testSensor);

        VehicleSensor found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.vehicleSensorId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(sensorTypeId, found.sensorTypeId());
        Assertions.assertNull(found.sensorSerialNumber());
        Assertions.assertNull(found.sensorManufacturer());
        Assertions.assertNull(found.sensorModel());
        Assertions.assertNull(found.installationDate());
        Assertions.assertNull(found.calibrationDate());
        Assertions.assertNull(found.nextCalibrationDate());
        Assertions.assertNull(found.samplingRateHz());
        Assertions.assertTrue(found.isActive());
        Assertions.assertNull(found.deactivationDate());
        Assertions.assertNull(found.notes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        VehicleSensorRepository repository = new VehicleSensorRepository();

        VehicleSensor found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        VehicleSensorRepository repository = new VehicleSensorRepository();

        VehicleSensor testSensor = new VehicleSensor(
            0L, vehicleId, sensorTypeId, "SN-FA-001", "Siemens",
            "Pressure Sensor P1", LocalDate.of(2025, 2, 1), LocalDate.of(2025, 2, 1),
            LocalDate.of(2026, 2, 1), new BigDecimal("75.00"), true, LocalDate.of(2026, 8, 1), "FindAll test sensor",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testSensor);

        ArrayList<VehicleSensor> sensors = repository.findAll();

        Assertions.assertTrue(sensors.size() >= 1);

        boolean found = false;
        for (VehicleSensor vehicleSensor : sensors) {
            if (vehicleSensor.vehicleSensorId() == insertedId) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found);
    }

    @Test
    public final void update_ShouldModifyVehicleSensor_WhenIdExists() throws SQLException {
        VehicleSensorRepository repository = new VehicleSensorRepository();

        VehicleSensor testSensor = new VehicleSensor(
            0L, vehicleId, sensorTypeId, "SN-003", "Bosch",
            "Accel V1", LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 1),
            LocalDate.of(2026, 1, 1), new BigDecimal("100.00"), true, LocalDate.of(2025, 12, 1), "Initial accelerometer notes",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testSensor);

        VehicleSensor updatedSensor = new VehicleSensor(
            insertedId, vehicleId, sensorTypeId, "SN-003-UPD", "Honeywell",
            "Accel V2", LocalDate.of(2025, 6, 1), LocalDate.of(2025, 6, 1),
            LocalDate.of(2026, 6, 1), new BigDecimal("200.00"), false, LocalDate.of(2025, 12, 31),
            "Updated notes",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedSensor);
        Assertions.assertTrue(updateResult);

        VehicleSensor found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.vehicleSensorId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(sensorTypeId, found.sensorTypeId());
        Assertions.assertEquals("SN-003-UPD", found.sensorSerialNumber());
        Assertions.assertEquals("Honeywell", found.sensorManufacturer());
        Assertions.assertEquals("Accel V2", found.sensorModel());
        Assertions.assertEquals(LocalDate.of(2025, 6, 1), found.installationDate());
        Assertions.assertEquals(LocalDate.of(2025, 6, 1), found.calibrationDate());
        Assertions.assertEquals(LocalDate.of(2026, 6, 1), found.nextCalibrationDate());
        Assertions.assertEquals(0, new BigDecimal("200.00").compareTo(found.samplingRateHz()));
        Assertions.assertFalse(found.isActive());
        Assertions.assertEquals(LocalDate.of(2025, 12, 31), found.deactivationDate());
        Assertions.assertEquals("Updated notes", found.notes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        VehicleSensorRepository repository = new VehicleSensorRepository();

        VehicleSensor testSensor = new VehicleSensor(
            0L, vehicleId, sensorTypeId, "SN-003", "Bosch",
            "Accel V1", LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 1),
            LocalDate.of(2026, 1, 1), new BigDecimal("100.00"), true, LocalDate.of(2025, 12, 1), "Initial accelerometer notes",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testSensor);

        VehicleSensor updatedSensor = new VehicleSensor(
            insertedId, vehicleId, sensorTypeId, null, null,
            null, null, null,
            null, null, false, null, null,
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedSensor);
        Assertions.assertTrue(updateResult);

        VehicleSensor found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.vehicleSensorId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(sensorTypeId, found.sensorTypeId());
        Assertions.assertNull(found.sensorSerialNumber());
        Assertions.assertNull(found.sensorManufacturer());
        Assertions.assertNull(found.sensorModel());
        Assertions.assertNull(found.installationDate());
        Assertions.assertNull(found.calibrationDate());
        Assertions.assertNull(found.nextCalibrationDate());
        Assertions.assertNull(found.samplingRateHz());
        Assertions.assertFalse(found.isActive());
        Assertions.assertNull(found.deactivationDate());
        Assertions.assertNull(found.notes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        VehicleSensorRepository repository = new VehicleSensorRepository();
        VehicleSensor nonExistent = new VehicleSensor(
            Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE, "SN-NE-001", "Generic",
            "Unknown Model", LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 1),
            LocalDate.of(2026, 1, 1), new BigDecimal("60.00"), true, LocalDate.of(2026, 1, 1), "Non-existent sensor",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveVehicleSensor_WhenIdExists() throws SQLException {
        VehicleSensorRepository repository = new VehicleSensorRepository();

        VehicleSensor testSensor = new VehicleSensor(
            0L, vehicleId, sensorTypeId, "SN-DEL-001", "Delphi",
            "Vibration Sensor V1", LocalDate.of(2025, 4, 1), LocalDate.of(2025, 4, 1),
            LocalDate.of(2026, 4, 1), new BigDecimal("80.00"), true, LocalDate.of(2026, 10, 1), "Sensor to be deleted",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testSensor);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        VehicleSensor found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        VehicleSensorRepository repository = new VehicleSensorRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
