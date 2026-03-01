package data.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;
import java.sql.SQLException;

import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.Vehicle;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class VehicleRepositoryTests {
    private final long fleetId;
    private final long vehicleModelId;

    public VehicleRepositoryTests(TestDataFixture testDataFixture) {
        fleetId = testDataFixture.getFleetId();
        vehicleModelId = testDataFixture.getVehicleModelId();
    }

    @Test
    public final void findById_ShouldReturnVehicle_WhenIdExists() throws SQLException {
        VehicleRepository repository = new VehicleRepository();
        String uniqueVin = UUID.randomUUID().toString().replace("-", "").substring(0, 17);
        Vehicle testVehicle = new Vehicle(
            0L, fleetId, vehicleModelId, uniqueVin, "ABC-1234", "REG-001", "USA",
            LocalDate.of(2026, 12, 31), LocalDate.of(2024, 6, 15),
            new BigDecimal("35000.00"), new BigDecimal("15000.50"), new BigDecimal("500.25"),
            new BigDecimal("65.00"), new BigDecimal("80.00"),
            "Blue", "active", true, LocalDate.of(2029, 6, 15), "Fleet downsizing", "Test vehicle notes",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testVehicle);

        Vehicle found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.vehicleId());
        Assertions.assertEquals(fleetId, found.fleetId());
        Assertions.assertEquals(vehicleModelId, found.vehicleModelId());
        Assertions.assertEquals(uniqueVin, found.vehicleIdentificationNumber());
        Assertions.assertEquals("ABC-1234", found.licensePlate());
        Assertions.assertEquals("REG-001", found.registrationNumber());
        Assertions.assertEquals("USA", found.registrationCountry());
        Assertions.assertEquals(LocalDate.of(2026, 12, 31), found.registrationExpiryDate());
        Assertions.assertEquals(LocalDate.of(2024, 6, 15), found.purchaseDate());
        Assertions.assertEquals(0, new BigDecimal("35000.00").compareTo(found.purchasePrice()));
        Assertions.assertEquals(0, new BigDecimal("15000.50").compareTo(found.currentOdometerKm()));
        Assertions.assertEquals(0, new BigDecimal("500.25").compareTo(found.currentEngineHours()));
        Assertions.assertEquals(0, new BigDecimal("65.00").compareTo(found.fuelTankCapacityLiters()));
        Assertions.assertEquals(0, new BigDecimal("80.00").compareTo(found.batteryCapacityKwh()));
        Assertions.assertEquals("Blue", found.color());
        Assertions.assertEquals("active", found.status());
        Assertions.assertTrue(found.isActive());
        Assertions.assertEquals(LocalDate.of(2029, 6, 15), found.decommissionDate());
        Assertions.assertEquals("Fleet downsizing", found.decommissionReason());
        Assertions.assertEquals("Test vehicle notes", found.notes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        VehicleRepository repository = new VehicleRepository();
        String uniqueVin = UUID.randomUUID().toString().replace("-", "").substring(0, 17);
        Vehicle testVehicle = new Vehicle(
            0L, fleetId, vehicleModelId, uniqueVin, null, null, null,
            null, null,
            null, new BigDecimal("0.00"), new BigDecimal("0.00"), null, null,
            null, "active", true, null, null, null,
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testVehicle);

        Vehicle found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.vehicleId());
        Assertions.assertEquals(fleetId, found.fleetId());
        Assertions.assertEquals(vehicleModelId, found.vehicleModelId());
        Assertions.assertEquals(uniqueVin, found.vehicleIdentificationNumber());
        Assertions.assertNull(found.licensePlate());
        Assertions.assertNull(found.registrationNumber());
        Assertions.assertNull(found.registrationCountry());
        Assertions.assertNull(found.registrationExpiryDate());
        Assertions.assertNull(found.purchaseDate());
        Assertions.assertNull(found.purchasePrice());
        Assertions.assertEquals(0, new BigDecimal("0.00").compareTo(found.currentOdometerKm()));
        Assertions.assertEquals(0, new BigDecimal("0.00").compareTo(found.currentEngineHours()));
        Assertions.assertNull(found.fuelTankCapacityLiters());
        Assertions.assertNull(found.batteryCapacityKwh());
        Assertions.assertNull(found.color());
        Assertions.assertEquals("active", found.status());
        Assertions.assertTrue(found.isActive());
        Assertions.assertNull(found.decommissionDate());
        Assertions.assertNull(found.decommissionReason());
        Assertions.assertNull(found.notes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        VehicleRepository repository = new VehicleRepository();

        Vehicle found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        VehicleRepository repository = new VehicleRepository();
        String uniqueVin = UUID.randomUUID().toString().replace("-", "").substring(0, 17);
        Vehicle testVehicle = new Vehicle(
            0L, fleetId, vehicleModelId, uniqueVin, "FA-5678", "REG-FA-002", "Canada",
            LocalDate.of(2027, 6, 30), LocalDate.of(2024, 11, 5),
            new BigDecimal("32000.00"), new BigDecimal("0.00"), new BigDecimal("0.00"), new BigDecimal("60.00"), new BigDecimal("62.50"), "Silver",
            "active", true, LocalDate.of(2029, 9, 30), "Mileage limit reached", "FindAll test vehicle",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testVehicle);

        ArrayList<Vehicle> vehicles = repository.findAll();

        Assertions.assertTrue(vehicles.size() >= 1);

        boolean found = false;
        for (Vehicle vehicle : vehicles) {
            if (vehicle.vehicleId() == insertedId) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found);
    }

    @Test
    public final void update_ShouldModifyVehicle_WhenIdExists() throws SQLException {
        VehicleRepository repository = new VehicleRepository();
        String uniqueVin = UUID.randomUUID().toString().replace("-", "").substring(0, 17);
        Vehicle testVehicle = new Vehicle(
            0L, fleetId, vehicleModelId, uniqueVin, "ABC-1234", "REG-001", "USA",
            LocalDate.of(2026, 12, 31), LocalDate.of(2024, 6, 15),
            new BigDecimal("35000.00"), new BigDecimal("15000.50"), new BigDecimal("500.25"),
            new BigDecimal("65.00"), new BigDecimal("85.00"),
            "Blue", "active", true, LocalDate.of(2029, 3, 31), "Initial retirement plan", "Test vehicle notes",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testVehicle);

        Vehicle updatedVehicle = new Vehicle(
            insertedId, fleetId, vehicleModelId, uniqueVin, "XYZ-9876", "REG-999", "Germany",
            LocalDate.of(2027, 6, 30), LocalDate.of(2023, 1, 1),
            new BigDecimal("42000.00"), new BigDecimal("25000.00"), new BigDecimal("1000.50"),
            new BigDecimal("70.00"), new BigDecimal("60.00"),
            "Red", "maintenance", false, LocalDate.of(2028, 1, 1), "End of life", "Updated notes",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedVehicle);
        Assertions.assertTrue(updateResult);

        Vehicle found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.vehicleId());
        Assertions.assertEquals(fleetId, found.fleetId());
        Assertions.assertEquals(vehicleModelId, found.vehicleModelId());
        Assertions.assertEquals(uniqueVin, found.vehicleIdentificationNumber());
        Assertions.assertEquals("XYZ-9876", found.licensePlate());
        Assertions.assertEquals("REG-999", found.registrationNumber());
        Assertions.assertEquals("Germany", found.registrationCountry());
        Assertions.assertEquals(LocalDate.of(2027, 6, 30), found.registrationExpiryDate());
        Assertions.assertEquals(LocalDate.of(2023, 1, 1), found.purchaseDate());
        Assertions.assertEquals(0, new BigDecimal("42000.00").compareTo(found.purchasePrice()));
        Assertions.assertEquals(0, new BigDecimal("25000.00").compareTo(found.currentOdometerKm()));
        Assertions.assertEquals(0, new BigDecimal("1000.50").compareTo(found.currentEngineHours()));
        Assertions.assertEquals(0, new BigDecimal("70.00").compareTo(found.fuelTankCapacityLiters()));
        Assertions.assertEquals(0, new BigDecimal("60.00").compareTo(found.batteryCapacityKwh()));
        Assertions.assertEquals("Red", found.color());
        Assertions.assertEquals("maintenance", found.status());
        Assertions.assertFalse(found.isActive());
        Assertions.assertEquals(LocalDate.of(2028, 1, 1), found.decommissionDate());
        Assertions.assertEquals("End of life", found.decommissionReason());
        Assertions.assertEquals("Updated notes", found.notes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        VehicleRepository repository = new VehicleRepository();
        String uniqueVin = UUID.randomUUID().toString().replace("-", "").substring(0, 17);
        Vehicle testVehicle = new Vehicle(
            0L, fleetId, vehicleModelId, uniqueVin, "ABC-1234", "REG-001", "USA",
            LocalDate.of(2026, 12, 31), LocalDate.of(2024, 6, 15),
            new BigDecimal("35000.00"), new BigDecimal("15000.50"), new BigDecimal("500.25"),
            new BigDecimal("65.00"), new BigDecimal("85.00"),
            "Blue", "active", true, LocalDate.of(2029, 3, 31), "Initial retirement plan", "Test vehicle notes",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testVehicle);

        Vehicle updatedVehicle = new Vehicle(
            insertedId, fleetId, vehicleModelId, uniqueVin, null, null, null,
            null, null,
            null, new BigDecimal("30000.00"), new BigDecimal("800.00"), null, null,
            null, "maintenance", false, null, null, null,
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedVehicle);
        Assertions.assertTrue(updateResult);

        Vehicle found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.vehicleId());
        Assertions.assertEquals(fleetId, found.fleetId());
        Assertions.assertEquals(vehicleModelId, found.vehicleModelId());
        Assertions.assertEquals(uniqueVin, found.vehicleIdentificationNumber());
        Assertions.assertNull(found.licensePlate());
        Assertions.assertNull(found.registrationNumber());
        Assertions.assertNull(found.registrationCountry());
        Assertions.assertNull(found.registrationExpiryDate());
        Assertions.assertNull(found.purchaseDate());
        Assertions.assertNull(found.purchasePrice());
        Assertions.assertEquals(0, new BigDecimal("30000.00").compareTo(found.currentOdometerKm()));
        Assertions.assertEquals(0, new BigDecimal("800.00").compareTo(found.currentEngineHours()));
        Assertions.assertNull(found.fuelTankCapacityLiters());
        Assertions.assertNull(found.batteryCapacityKwh());
        Assertions.assertNull(found.color());
        Assertions.assertEquals("maintenance", found.status());
        Assertions.assertFalse(found.isActive());
        Assertions.assertNull(found.decommissionDate());
        Assertions.assertNull(found.decommissionReason());
        Assertions.assertNull(found.notes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        VehicleRepository repository = new VehicleRepository();
        String uniqueVin = UUID.randomUUID().toString().replace("-", "").substring(0, 17);
        Vehicle nonExistent = new Vehicle(
            Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE, uniqueVin, "NE-0000", "REG-NE-999", "Germany",
            LocalDate.of(2028, 1, 1), LocalDate.of(2023, 5, 20),
            new BigDecimal("45000.00"), new BigDecimal("0.00"), new BigDecimal("0.00"), new BigDecimal("50.00"), new BigDecimal("55.00"), "Black",
            "active", true, LocalDate.of(2029, 8, 15), "Excess inventory", "Non-existent vehicle",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveVehicle_WhenIdExists() throws SQLException {
        VehicleRepository repository = new VehicleRepository();
        String uniqueVin = UUID.randomUUID().toString().replace("-", "").substring(0, 17);
        Vehicle testVehicle = new Vehicle(
            0L, fleetId, vehicleModelId, uniqueVin, "DEL-4321", "REG-DEL-003", "UK",
            LocalDate.of(2027, 9, 15), LocalDate.of(2025, 3, 1),
            new BigDecimal("30000.00"), new BigDecimal("0.00"), new BigDecimal("0.00"), new BigDecimal("58.00"), new BigDecimal("70.00"), "Green",
            "active", true, LocalDate.of(2029, 11, 30), "End of service", "Vehicle to be deleted",
            LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testVehicle);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        Vehicle found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        VehicleRepository repository = new VehicleRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
