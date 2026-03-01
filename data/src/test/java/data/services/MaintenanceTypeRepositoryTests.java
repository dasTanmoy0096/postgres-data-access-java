package data.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;
import java.sql.SQLException;

import data.TestStaticUtilities;
import data.models.MaintenanceType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class MaintenanceTypeRepositoryTests {
    public MaintenanceTypeRepositoryTests() {
    }

    @Test
    public final void findById_ShouldReturnMaintenanceType_WhenIdExists() throws SQLException {
        MaintenanceTypeRepository repository = new MaintenanceTypeRepository();
        String uniqueName = "TestMaint_" + UUID.randomUUID().toString();
        MaintenanceType testMaintenanceType = new MaintenanceType(
            0L, uniqueName, "Corrective", 20000, 12, new BigDecimal("500.50"),
            "Test corrective maintenance", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testMaintenanceType);

        try {
            MaintenanceType found = repository.findById(insertedId);

            Assertions.assertNotNull(found);
            Assertions.assertEquals(insertedId, found.maintenanceTypeId());
            Assertions.assertEquals(uniqueName, found.maintenanceTypeName());
            Assertions.assertEquals("Corrective", found.maintenanceCategory());
            TestStaticUtilities.assertEquals(20000, found.typicalIntervalKm());
            TestStaticUtilities.assertEquals(12, found.typicalIntervalMonths());
            Assertions.assertEquals(0, new BigDecimal("500.50").compareTo(found.typicalCostEstimate()));
            Assertions.assertEquals("Test corrective maintenance", found.description());
            Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        } finally {
            repository.deleteById(insertedId);
        }
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        MaintenanceTypeRepository repository = new MaintenanceTypeRepository();
        String uniqueName = "TestMaint_" + UUID.randomUUID().toString();
        MaintenanceType testMaintenanceType = new MaintenanceType(
            0L, uniqueName, "Preventive", null, null, null,
            null, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testMaintenanceType);

        try {
            MaintenanceType found = repository.findById(insertedId);

            Assertions.assertNotNull(found);
            Assertions.assertEquals(insertedId, found.maintenanceTypeId());
            Assertions.assertEquals(uniqueName, found.maintenanceTypeName());
            Assertions.assertEquals("Preventive", found.maintenanceCategory());
            Assertions.assertNull(found.typicalIntervalKm());
            Assertions.assertNull(found.typicalIntervalMonths());
            Assertions.assertNull(found.typicalCostEstimate());
            Assertions.assertNull(found.description());
            Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        } finally {
            repository.deleteById(insertedId);
        }
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        MaintenanceTypeRepository repository = new MaintenanceTypeRepository();

        MaintenanceType found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        MaintenanceTypeRepository repository = new MaintenanceTypeRepository();
        String uniqueName = "TestMaint_" + UUID.randomUUID().toString();
        MaintenanceType testMaintenanceType = new MaintenanceType(
            0L, uniqueName, "Inspection", 15000, 18, new BigDecimal("300.00"),
            "FindAll maintenance type", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testMaintenanceType);

        try {
            ArrayList<MaintenanceType> maintenanceTypes = repository.findAll();

            Assertions.assertTrue(maintenanceTypes.size() >= 1);

            boolean found = false;
            for (MaintenanceType maintenanceType : maintenanceTypes) {
                if (maintenanceType.maintenanceTypeId() == insertedId) {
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
    public final void update_ShouldModifyMaintenanceType_WhenIdExists() throws SQLException {
        MaintenanceTypeRepository repository = new MaintenanceTypeRepository();
        String uniqueName = "TestMaint_" + UUID.randomUUID().toString();
        MaintenanceType testMaintenanceType = new MaintenanceType(
            0L, uniqueName, "Preventive", 10000, 6, new BigDecimal("250.00"),
            "Original description", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testMaintenanceType);

        try {
            String updatedName = "Updated_" + UUID.randomUUID().toString();
            MaintenanceType updatedMaintenanceType = new MaintenanceType(
                insertedId, updatedName, "Corrective", 30000, 24, new BigDecimal("1500.75"),
                "Updated description", LocalDateTime.MIN
            );

            boolean updateResult = repository.update(updatedMaintenanceType);
            Assertions.assertTrue(updateResult);

            MaintenanceType found = repository.findById(insertedId);

            Assertions.assertNotNull(found);
            Assertions.assertEquals(insertedId, found.maintenanceTypeId());
            Assertions.assertEquals(updatedName, found.maintenanceTypeName());
            Assertions.assertEquals("Corrective", found.maintenanceCategory());
            TestStaticUtilities.assertEquals(30000, found.typicalIntervalKm());
            TestStaticUtilities.assertEquals(24, found.typicalIntervalMonths());
            Assertions.assertEquals(0, new BigDecimal("1500.75").compareTo(found.typicalCostEstimate()));
            Assertions.assertEquals("Updated description", found.description());
            Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        } finally {
            repository.deleteById(insertedId);
        }
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        MaintenanceTypeRepository repository = new MaintenanceTypeRepository();
        String uniqueName = "TestMaint_" + UUID.randomUUID().toString();
        MaintenanceType testMaintenanceType = new MaintenanceType(
            0L, uniqueName, "Preventive", 10000, 6, new BigDecimal("250.00"),
            "Original description", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testMaintenanceType);

        try {
            String updatedName = "Updated_" + UUID.randomUUID().toString();
            MaintenanceType updatedMaintenanceType = new MaintenanceType(
                insertedId, updatedName, "Corrective", null, null, null,
                null, LocalDateTime.MIN
            );

            boolean updateResult = repository.update(updatedMaintenanceType);
            Assertions.assertTrue(updateResult);

            MaintenanceType found = repository.findById(insertedId);

            Assertions.assertNotNull(found);
            Assertions.assertEquals(insertedId, found.maintenanceTypeId());
            Assertions.assertEquals(updatedName, found.maintenanceTypeName());
            Assertions.assertEquals("Corrective", found.maintenanceCategory());
            Assertions.assertNull(found.typicalIntervalKm());
            Assertions.assertNull(found.typicalIntervalMonths());
            Assertions.assertNull(found.typicalCostEstimate());
            Assertions.assertNull(found.description());
            Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        } finally {
            repository.deleteById(insertedId);
        }
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        MaintenanceTypeRepository repository = new MaintenanceTypeRepository();
        String uniqueName = "TestMaint_" + UUID.randomUUID().toString();
        MaintenanceType nonExistent = new MaintenanceType(
            Long.MAX_VALUE, uniqueName, "Preventive", 5000, 6, new BigDecimal("100.00"),
            "Non-existent maintenance type", LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveMaintenanceType_WhenIdExists() throws SQLException {
        MaintenanceTypeRepository repository = new MaintenanceTypeRepository();
        String uniqueName = "TestMaint_" + UUID.randomUUID().toString();
        MaintenanceType testMaintenanceType = new MaintenanceType(
            0L, uniqueName, "Preventive", 5000, 3, new BigDecimal("100.00"),
            "Delete test", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testMaintenanceType);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        MaintenanceType found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        MaintenanceTypeRepository repository = new MaintenanceTypeRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
