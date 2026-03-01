package data.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;
import java.sql.SQLException;

import data.models.SensorType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class SensorTypeRepositoryTests {
    public SensorTypeRepositoryTests() {
    }

    @Test
    public final void findById_ShouldReturnSensorType_WhenIdExists() throws SQLException {
        SensorTypeRepository repository = new SensorTypeRepository();
        String uniqueName = "TestSensor_" + UUID.randomUUID().toString();
        SensorType testSensorType = new SensorType(
            0L, uniqueName, "Mechanical", "rpm", "INTEGER",
            new BigDecimal("0.0"), new BigDecimal("10000.0"), "Test RPM sensor", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testSensorType);

        try {
            SensorType found = repository.findById(insertedId);

            Assertions.assertNotNull(found);
            Assertions.assertEquals(insertedId, found.sensorTypeId());
            Assertions.assertEquals(uniqueName, found.sensorTypeName());
            Assertions.assertEquals("Mechanical", found.sensorCategory());
            Assertions.assertEquals("rpm", found.measurementUnit());
            Assertions.assertEquals("INTEGER", found.dataType());
            Assertions.assertEquals(0, new BigDecimal("0.0").compareTo(found.minValue()));
            Assertions.assertEquals(0, new BigDecimal("10000.0").compareTo(found.maxValue()));
            Assertions.assertEquals("Test RPM sensor", found.description());
            Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        } finally {
            repository.deleteById(insertedId);
        }
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        SensorTypeRepository repository = new SensorTypeRepository();
        String uniqueName = "TestSensor_" + UUID.randomUUID().toString();
        SensorType testSensorType = new SensorType(
            0L, uniqueName, "Environmental", null, "FLOAT",
            null, null, null, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testSensorType);

        try {
            SensorType found = repository.findById(insertedId);

            Assertions.assertNotNull(found);
            Assertions.assertEquals(insertedId, found.sensorTypeId());
            Assertions.assertEquals(uniqueName, found.sensorTypeName());
            Assertions.assertEquals("Environmental", found.sensorCategory());
            Assertions.assertNull(found.measurementUnit());
            Assertions.assertEquals("FLOAT", found.dataType());
            Assertions.assertNull(found.minValue());
            Assertions.assertNull(found.maxValue());
            Assertions.assertNull(found.description());
            Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        } finally {
            repository.deleteById(insertedId);
        }
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        SensorTypeRepository repository = new SensorTypeRepository();

        SensorType found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        SensorTypeRepository repository = new SensorTypeRepository();
        String uniqueName = "TestSensor_" + UUID.randomUUID().toString();
        SensorType testSensorType = new SensorType(
            0L, uniqueName, "Electrical", "celsius", "BOOLEAN",
            new BigDecimal("-50.00"), new BigDecimal("200.00"), "FindAll sensor type", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testSensorType);

        try {
            ArrayList<SensorType> sensorTypes = repository.findAll();

            Assertions.assertTrue(sensorTypes.size() >= 1);

            boolean found = false;
            for (SensorType sensorType : sensorTypes) {
                if (sensorType.sensorTypeId() == insertedId) {
                    found = true;
                    break;
                }
            }
            Assertions.assertTrue(found);
        } finally {
            repository.deleteById(insertedId);
        }
    }

    @Test
    public final void update_ShouldModifySensorType_WhenIdExists() throws SQLException {
        SensorTypeRepository repository = new SensorTypeRepository();
        String uniqueName = "TestSensor_" + UUID.randomUUID().toString();
        SensorType testSensorType = new SensorType(
            0L, uniqueName, "Environmental", "celsius", "FLOAT",
            new BigDecimal("-40.0"), new BigDecimal("85.0"), "Original description", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testSensorType);

        try {
            String updatedName = "Updated_" + UUID.randomUUID().toString();
            SensorType updatedSensorType = new SensorType(
                insertedId, updatedName, "Mechanical", "bar", "DECIMAL",
                new BigDecimal("0.0"), new BigDecimal("250.0"), "Updated pressure sensor", LocalDateTime.MIN
            );

            boolean updateResult = repository.update(updatedSensorType);
            Assertions.assertTrue(updateResult);

            SensorType found = repository.findById(insertedId);

            Assertions.assertNotNull(found);
            Assertions.assertEquals(insertedId, found.sensorTypeId());
            Assertions.assertEquals(updatedName, found.sensorTypeName());
            Assertions.assertEquals("Mechanical", found.sensorCategory());
            Assertions.assertEquals("bar", found.measurementUnit());
            Assertions.assertEquals("DECIMAL", found.dataType());
            Assertions.assertEquals(0, new BigDecimal("0.0").compareTo(found.minValue()));
            Assertions.assertEquals(0, new BigDecimal("250.0").compareTo(found.maxValue()));
            Assertions.assertEquals("Updated pressure sensor", found.description());
            Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        } finally {
            repository.deleteById(insertedId);
        }
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        SensorTypeRepository repository = new SensorTypeRepository();
        String uniqueName = "TestSensor_" + UUID.randomUUID().toString();
        SensorType testSensorType = new SensorType(
            0L, uniqueName, "Environmental", "celsius", "FLOAT",
            new BigDecimal("-40.0"), new BigDecimal("85.0"), "Original description", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testSensorType);

        try {
            String updatedName = "Updated_" + UUID.randomUUID().toString();
            SensorType updatedSensorType = new SensorType(
                insertedId, updatedName, "Mechanical", null, "DECIMAL",
                null, null, null, LocalDateTime.MIN
            );

            boolean updateResult = repository.update(updatedSensorType);
            Assertions.assertTrue(updateResult);

            SensorType found = repository.findById(insertedId);

            Assertions.assertNotNull(found);
            Assertions.assertEquals(insertedId, found.sensorTypeId());
            Assertions.assertEquals(updatedName, found.sensorTypeName());
            Assertions.assertEquals("Mechanical", found.sensorCategory());
            Assertions.assertNull(found.measurementUnit());
            Assertions.assertEquals("DECIMAL", found.dataType());
            Assertions.assertNull(found.minValue());
            Assertions.assertNull(found.maxValue());
            Assertions.assertNull(found.description());
            Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        } finally {
            repository.deleteById(insertedId);
        }
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        SensorTypeRepository repository = new SensorTypeRepository();
        String uniqueName = "TestSensor_" + UUID.randomUUID().toString();
        SensorType nonExistent = new SensorType(
            Long.MAX_VALUE, uniqueName, "Environmental", "meters", "FLOAT",
            new BigDecimal("0.00"), new BigDecimal("10000.00"), "Non-existent sensor type", LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveSensorType_WhenIdExists() throws SQLException {
        SensorTypeRepository repository = new SensorTypeRepository();
        String uniqueName = "TestSensor_" + UUID.randomUUID().toString();
        SensorType testSensorType = new SensorType(
            0L, uniqueName, "GPS", "degrees", "FLOAT",
            new BigDecimal("-180.0"), new BigDecimal("180.0"), "Test GPS sensor", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testSensorType);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        SensorType found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        SensorTypeRepository repository = new SensorTypeRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
