package data.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;
import java.sql.SQLException;

import data.TestStaticUtilities;
import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.VehicleModel;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class VehicleModelRepositoryTests {
    private final long vehicleMakeId;

    public VehicleModelRepositoryTests(TestDataFixture testDataFixture) {
        vehicleMakeId = testDataFixture.getVehicleMakeId();
    }

    @Test
    public final void findById_ShouldReturnVehicleModel_WhenIdExists() throws SQLException {
        VehicleModelRepository repository = new VehicleModelRepository();
        String uniqueModelName = "TestModel_" + UUID.randomUUID().toString();
        VehicleModel testModel = new VehicleModel(
            0L, vehicleMakeId, uniqueModelName, 2024, "SUV",
            "Diesel", new BigDecimal("3.00"), "Manual", "AWD", 7,
            new BigDecimal("1.20"), new BigDecimal("2500.00"), LocalDateTime.MIN
        );

        long insertedId = repository.insert(testModel);

        try {
            VehicleModel found = repository.findById(insertedId);

            Assertions.assertNotNull(found);
            Assertions.assertEquals(insertedId, found.vehicleModelId());
            Assertions.assertEquals(vehicleMakeId, found.vehicleMakeId());
            Assertions.assertEquals(uniqueModelName, found.modelName());
            Assertions.assertEquals(2024, found.modelYear());
            Assertions.assertEquals("SUV", found.vehicleType());
            Assertions.assertEquals("Diesel", found.fuelType());
            Assertions.assertEquals(0, new BigDecimal("3.00").compareTo(found.engineCapacityLiters()));
            Assertions.assertEquals("Manual", found.transmissionType());
            Assertions.assertEquals("AWD", found.drivetrain());
            TestStaticUtilities.assertEquals(7, found.seatingCapacity());
            Assertions.assertEquals(0, new BigDecimal("1.20").compareTo(found.cargoCapacityCubicMeters()));
            Assertions.assertEquals(0, new BigDecimal("2500.00").compareTo(found.grossVehicleWeightKg()));
            Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        } finally {
            repository.deleteById(insertedId);
        }
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        VehicleModelRepository repository = new VehicleModelRepository();
        String uniqueModelName = "TestModel_" + UUID.randomUUID().toString();
        VehicleModel testModel = new VehicleModel(
            0L, vehicleMakeId, uniqueModelName, 2025, "Sedan",
            null, null, null, null, null,
            null, null, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testModel);

        try {
            VehicleModel found = repository.findById(insertedId);

            Assertions.assertNotNull(found);
            Assertions.assertEquals(insertedId, found.vehicleModelId());
            Assertions.assertEquals(vehicleMakeId, found.vehicleMakeId());
            Assertions.assertEquals(uniqueModelName, found.modelName());
            Assertions.assertEquals(2025, found.modelYear());
            Assertions.assertEquals("Sedan", found.vehicleType());
            Assertions.assertNull(found.fuelType());
            Assertions.assertNull(found.engineCapacityLiters());
            Assertions.assertNull(found.transmissionType());
            Assertions.assertNull(found.drivetrain());
            Assertions.assertNull(found.seatingCapacity());
            Assertions.assertNull(found.cargoCapacityCubicMeters());
            Assertions.assertNull(found.grossVehicleWeightKg());
            Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        } finally {
            repository.deleteById(insertedId);
        }
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        VehicleModelRepository repository = new VehicleModelRepository();

        VehicleModel found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        VehicleModelRepository repository = new VehicleModelRepository();
        String uniqueModelName = "TestModel_" + UUID.randomUUID().toString();
        VehicleModel testModel = new VehicleModel(
            0L, vehicleMakeId, uniqueModelName, 2025, "Truck",
            "Diesel", new BigDecimal("3.50"), "Automatic", "RWD", 3,
            new BigDecimal("2.00"), new BigDecimal("3500.00"), LocalDateTime.MIN
        );

        long insertedId = repository.insert(testModel);

        try {
            ArrayList<VehicleModel> vehicleModels = repository.findAll();

            Assertions.assertTrue(vehicleModels.size() >= 1);

            boolean found = false;
            for (VehicleModel vehicleModel : vehicleModels) {
                if (vehicleModel.vehicleModelId() == insertedId) {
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
    public final void update_ShouldModifyVehicleModel_WhenIdExists() throws SQLException {
        VehicleModelRepository repository = new VehicleModelRepository();
        String uniqueModelName = "TestModel_" + UUID.randomUUID().toString();
        VehicleModel testModel = new VehicleModel(
            0L, vehicleMakeId, uniqueModelName, 2025, "Sedan",
            "Gasoline", new BigDecimal("2.00"), "Automatic", "FWD", 5,
            new BigDecimal("0.50"), new BigDecimal("1500.00"), LocalDateTime.MIN
        );

        long insertedId = repository.insert(testModel);

        try {
            String updatedModelName = "Updated_" + UUID.randomUUID().toString();
            VehicleModel updatedModel = new VehicleModel(
                insertedId, vehicleMakeId, updatedModelName, 2026, "SUV",
                "Electric", new BigDecimal("2.50"), "CVT", "AWD", 7,
                new BigDecimal("1.50"), new BigDecimal("2200.00"), LocalDateTime.MIN
            );

            boolean updateResult = repository.update(updatedModel);
            Assertions.assertTrue(updateResult);

            VehicleModel found = repository.findById(insertedId);

            Assertions.assertNotNull(found);
            Assertions.assertEquals(updatedModelName, found.modelName());
            Assertions.assertEquals(2026, found.modelYear());
            Assertions.assertEquals("SUV", found.vehicleType());
            Assertions.assertEquals("Electric", found.fuelType());
            Assertions.assertEquals(0, new BigDecimal("2.50").compareTo(found.engineCapacityLiters()));
            Assertions.assertEquals("CVT", found.transmissionType());
            Assertions.assertEquals("AWD", found.drivetrain());
            TestStaticUtilities.assertEquals(7, found.seatingCapacity());
            Assertions.assertEquals(0, new BigDecimal("1.50").compareTo(found.cargoCapacityCubicMeters()));
            Assertions.assertEquals(0, new BigDecimal("2200.00").compareTo(found.grossVehicleWeightKg()));
            Assertions.assertEquals(insertedId, found.vehicleModelId());
            Assertions.assertEquals(vehicleMakeId, found.vehicleMakeId());
            Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        } finally {
            repository.deleteById(insertedId);
        }
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        VehicleModelRepository repository = new VehicleModelRepository();
        String uniqueModelName = "TestModel_" + UUID.randomUUID().toString();
        VehicleModel testModel = new VehicleModel(
            0L, vehicleMakeId, uniqueModelName, 2025, "Sedan",
            "Gasoline", new BigDecimal("2.00"), "Automatic", "FWD", 5,
            new BigDecimal("0.50"), new BigDecimal("1500.00"), LocalDateTime.MIN
        );

        long insertedId = repository.insert(testModel);

        try {
            String updatedModelName = "Updated_" + UUID.randomUUID().toString();
            VehicleModel updatedModel = new VehicleModel(
                insertedId, vehicleMakeId, updatedModelName, 2026, "SUV",
                null, null, null, null, null,
                null, null, LocalDateTime.MIN
            );

            boolean updateResult = repository.update(updatedModel);
            Assertions.assertTrue(updateResult);

            VehicleModel found = repository.findById(insertedId);

            Assertions.assertNotNull(found);
            Assertions.assertEquals(updatedModelName, found.modelName());
            Assertions.assertEquals(2026, found.modelYear());
            Assertions.assertEquals("SUV", found.vehicleType());
            Assertions.assertNull(found.fuelType());
            Assertions.assertNull(found.engineCapacityLiters());
            Assertions.assertNull(found.transmissionType());
            Assertions.assertNull(found.drivetrain());
            Assertions.assertNull(found.seatingCapacity());
            Assertions.assertNull(found.cargoCapacityCubicMeters());
            Assertions.assertNull(found.grossVehicleWeightKg());
            Assertions.assertEquals(insertedId, found.vehicleModelId());
            Assertions.assertEquals(vehicleMakeId, found.vehicleMakeId());
            Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        } finally {
            repository.deleteById(insertedId);
        }
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        VehicleModelRepository repository = new VehicleModelRepository();
        String uniqueModelName = "TestModel_" + UUID.randomUUID().toString();
        VehicleModel nonExistent = new VehicleModel(
            Long.MAX_VALUE, Long.MAX_VALUE, uniqueModelName, 2025, "Sedan",
            "Gasoline", new BigDecimal("2.00"), "Manual", "FWD", 5,
            new BigDecimal("0.50"), new BigDecimal("1500.00"), LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveVehicleModel_WhenIdExists() throws SQLException {
        VehicleModelRepository repository = new VehicleModelRepository();
        String uniqueModelName = "TestModel_" + UUID.randomUUID().toString();
        VehicleModel testModel = new VehicleModel(
            0L, vehicleMakeId, uniqueModelName, 2025, "Van",
            "Gasoline", new BigDecimal("2.50"), "Automatic", "FWD", 8,
            new BigDecimal("3.00"), new BigDecimal("2800.00"), LocalDateTime.MIN
        );

        long insertedId = repository.insert(testModel);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        VehicleModel found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        VehicleModelRepository repository = new VehicleModelRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
