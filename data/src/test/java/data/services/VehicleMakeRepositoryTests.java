package data.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;
import java.sql.SQLException;

import data.models.VehicleMake;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class VehicleMakeRepositoryTests {
    public VehicleMakeRepositoryTests() {
    }

    @Test
    public final void findById_ShouldReturnVehicleMake_WhenIdExists() throws SQLException {
        VehicleMakeRepository repository = new VehicleMakeRepository();
        String uniqueName = "TestMake_" + UUID.randomUUID().toString();
        VehicleMake testVehicleMake = new VehicleMake(
            0L, uniqueName, "Germany", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testVehicleMake);

        try {
            VehicleMake found = repository.findById(insertedId);

            Assertions.assertNotNull(found);
            Assertions.assertEquals(insertedId, found.vehicleMakeId());
            Assertions.assertEquals(uniqueName, found.makeName());
            Assertions.assertEquals("Germany", found.countryOfOrigin());
            Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        } finally {
            repository.deleteById(insertedId);
        }
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        VehicleMakeRepository repository = new VehicleMakeRepository();
        String uniqueName = "TestMake_" + UUID.randomUUID().toString();
        VehicleMake testVehicleMake = new VehicleMake(
            0L, uniqueName, null, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testVehicleMake);

        try {
            VehicleMake found = repository.findById(insertedId);

            Assertions.assertNotNull(found);
            Assertions.assertEquals(insertedId, found.vehicleMakeId());
            Assertions.assertEquals(uniqueName, found.makeName());
            Assertions.assertNull(found.countryOfOrigin());
            Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        } finally {
            repository.deleteById(insertedId);
        }
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        VehicleMakeRepository repository = new VehicleMakeRepository();

        VehicleMake found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        VehicleMakeRepository repository = new VehicleMakeRepository();
        String uniqueName = "TestMake_" + UUID.randomUUID().toString();
        VehicleMake testVehicleMake = new VehicleMake(
            0L, uniqueName, "USA", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testVehicleMake);

        try {
            ArrayList<VehicleMake> vehicleMakes = repository.findAll();

            Assertions.assertTrue(vehicleMakes.size() >= 1);

            boolean found = false;
            for (VehicleMake vehicleMake : vehicleMakes) {
                if (vehicleMake.vehicleMakeId() == insertedId) {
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
    public final void update_ShouldModifyVehicleMake_WhenIdExists() throws SQLException {
        VehicleMakeRepository repository = new VehicleMakeRepository();
        String uniqueName = "TestMake_" + UUID.randomUUID().toString();
        VehicleMake testVehicleMake = new VehicleMake(
            0L, uniqueName, "Japan", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testVehicleMake);

        try {
            String updatedName = "Updated_" + UUID.randomUUID().toString();
            VehicleMake updatedVehicleMake = new VehicleMake(
                insertedId, updatedName, "South Korea", LocalDateTime.MIN
            );

            boolean updateResult = repository.update(updatedVehicleMake);
            Assertions.assertTrue(updateResult);

            VehicleMake found = repository.findById(insertedId);

            Assertions.assertNotNull(found);
            Assertions.assertEquals(updatedName, found.makeName());
            Assertions.assertEquals("South Korea", found.countryOfOrigin());
            Assertions.assertEquals(insertedId, found.vehicleMakeId());
            Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        } finally {
            repository.deleteById(insertedId);
        }
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        VehicleMakeRepository repository = new VehicleMakeRepository();
        String uniqueName = "TestMake_" + UUID.randomUUID().toString();
        VehicleMake testVehicleMake = new VehicleMake(
            0L, uniqueName, "Japan", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testVehicleMake);

        try {
            String updatedName = "Updated_" + UUID.randomUUID().toString();
            VehicleMake updatedVehicleMake = new VehicleMake(
                insertedId, updatedName, null, LocalDateTime.MIN
            );

            boolean updateResult = repository.update(updatedVehicleMake);
            Assertions.assertTrue(updateResult);

            VehicleMake found = repository.findById(insertedId);

            Assertions.assertNotNull(found);
            Assertions.assertEquals(updatedName, found.makeName());
            Assertions.assertNull(found.countryOfOrigin());
            Assertions.assertEquals(insertedId, found.vehicleMakeId());
            Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        } finally {
            repository.deleteById(insertedId);
        }
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        VehicleMakeRepository repository = new VehicleMakeRepository();
        String uniqueName = "TestMake_" + UUID.randomUUID().toString();
        VehicleMake nonExistent = new VehicleMake(
            Long.MAX_VALUE, uniqueName, "Germany", LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveVehicleMake_WhenIdExists() throws SQLException {
        VehicleMakeRepository repository = new VehicleMakeRepository();
        String uniqueName = "TestMake_" + UUID.randomUUID().toString();
        VehicleMake testVehicleMake = new VehicleMake(
            0L, uniqueName, "USA", LocalDateTime.MIN
        );

        long insertedId = repository.insert(testVehicleMake);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        VehicleMake found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        VehicleMakeRepository repository = new VehicleMakeRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
