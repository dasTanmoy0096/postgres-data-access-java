package data.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.sql.SQLException;

import data.TestStaticUtilities;
import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.FuelTransaction;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class FuelTransactionRepositoryTests {
    private final long driverId;
    private final long vehicleId;

    public FuelTransactionRepositoryTests(TestDataFixture testDataFixture) {
        driverId = testDataFixture.getDriverId();
        vehicleId = testDataFixture.getVehicleId();
    }

    @Test
    public final void findById_ShouldReturnFuelTransaction_WhenIdExists() throws SQLException {
        FuelTransactionRepository repository = new FuelTransactionRepository();

        LocalDateTime transactionTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        FuelTransaction testTransaction = new FuelTransaction(
            0L, vehicleId, driverId, transactionTimestamp,
            "Diesel", new BigDecimal("60.00"), new BigDecimal("1.85"), new BigDecimal("111.00"),
            new BigDecimal("35000.00"), true, "Shell Station", "123 Main St",
            new BigDecimal("40.71278000"), new BigDecimal("-74.00594000"), "credit_card", "RCP-001", "Regular fill",
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testTransaction);

        FuelTransaction found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.fuelTransactionId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        TestStaticUtilities.assertEquals(driverId, found.driverId());
        Assertions.assertEquals(transactionTimestamp, found.transactionTimestamp());
        Assertions.assertEquals("Diesel", found.fuelType());
        Assertions.assertEquals(0, new BigDecimal("60.00").compareTo(found.quantityLiters()));
        Assertions.assertEquals(0, new BigDecimal("1.85").compareTo(found.pricePerLiter()));
        Assertions.assertEquals(0, new BigDecimal("111.00").compareTo(found.totalCost()));
        Assertions.assertEquals(0, new BigDecimal("35000.00").compareTo(found.odometerKm()));
        Assertions.assertTrue(found.isFullTank());
        Assertions.assertEquals("Shell Station", found.fuelStationName());
        Assertions.assertEquals("123 Main St", found.fuelStationLocation());
        Assertions.assertEquals(0, new BigDecimal("40.71278000").compareTo(found.latitude()));
        Assertions.assertEquals(0, new BigDecimal("-74.00594000").compareTo(found.longitude()));
        Assertions.assertEquals("credit_card", found.paymentMethod());
        Assertions.assertEquals("RCP-001", found.receiptNumber());
        Assertions.assertEquals("Regular fill", found.notes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        FuelTransactionRepository repository = new FuelTransactionRepository();

        FuelTransaction testTransaction = new FuelTransaction(
            0L, vehicleId, null, LocalDateTime.now(),
            "Gasoline", new BigDecimal("10.00"), null, null,
            null, false, null, null,
            null, null, null, null, null,
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testTransaction);

        FuelTransaction found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.fuelTransactionId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertNull(found.driverId());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.transactionTimestamp());
        Assertions.assertEquals("Gasoline", found.fuelType());
        Assertions.assertEquals(0, new BigDecimal("10.00").compareTo(found.quantityLiters()));
        Assertions.assertNull(found.pricePerLiter());
        Assertions.assertNull(found.totalCost());
        Assertions.assertNull(found.odometerKm());
        Assertions.assertFalse(found.isFullTank());
        Assertions.assertNull(found.fuelStationName());
        Assertions.assertNull(found.fuelStationLocation());
        Assertions.assertNull(found.latitude());
        Assertions.assertNull(found.longitude());
        Assertions.assertNull(found.paymentMethod());
        Assertions.assertNull(found.receiptNumber());
        Assertions.assertNull(found.notes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        FuelTransactionRepository repository = new FuelTransactionRepository();

        FuelTransaction found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        FuelTransactionRepository repository = new FuelTransactionRepository();

        FuelTransaction testTransaction = new FuelTransaction(
            0L, vehicleId, driverId, LocalDateTime.now(),
            "Gasoline", new BigDecimal("30.00"), new BigDecimal("1.70"), new BigDecimal("51.00"),
            new BigDecimal("32000.00"), false, "Chevron Station", "200 Gas Ln",
            new BigDecimal("34.05220000"), new BigDecimal("-118.24360000"), "debit_card", "RCP-ALL-001", "Partial fill",
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testTransaction);

        ArrayList<FuelTransaction> transactions = repository.findAll();

        Assertions.assertTrue(transactions.size() >= 1);

        boolean found = false;
        for (FuelTransaction transaction : transactions) {
            if (transaction.fuelTransactionId() == insertedId) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found);
    }

    @Test
    public final void update_ShouldModifyFuelTransaction_WhenIdExists() throws SQLException {
        FuelTransactionRepository repository = new FuelTransactionRepository();

        FuelTransaction testTransaction = new FuelTransaction(
            0L, vehicleId, driverId, LocalDateTime.now(),
            "Gasoline", new BigDecimal("40.00"), new BigDecimal("1.50"), new BigDecimal("60.00"),
            new BigDecimal("30000.00"), false, "Quick Stop", "300 Fuel Rd",
            new BigDecimal("39.95230000"), new BigDecimal("-75.16370000"), "cash", "RCP-INI-001", "Initial fill",
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testTransaction);

        LocalDateTime updatedTransactionTimestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        FuelTransaction updatedTransaction = new FuelTransaction(
            insertedId, vehicleId, driverId, updatedTransactionTimestamp,
            "Diesel", new BigDecimal("55.00"), new BigDecimal("1.90"), new BigDecimal("104.50"),
            new BigDecimal("30500.00"), true, "BP Station", "456 Oak Ave",
            new BigDecimal("34.05224000"), new BigDecimal("-118.24368000"), "debit_card", "RCP-UPD-001", "Updated fill",
            LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedTransaction);
        Assertions.assertTrue(updateResult);

        FuelTransaction found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.fuelTransactionId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        TestStaticUtilities.assertEquals(driverId, found.driverId());
        Assertions.assertEquals(updatedTransactionTimestamp, found.transactionTimestamp());
        Assertions.assertEquals("Diesel", found.fuelType());
        Assertions.assertEquals(0, new BigDecimal("55.00").compareTo(found.quantityLiters()));
        Assertions.assertEquals(0, new BigDecimal("1.90").compareTo(found.pricePerLiter()));
        Assertions.assertEquals(0, new BigDecimal("104.50").compareTo(found.totalCost()));
        Assertions.assertEquals(0, new BigDecimal("30500.00").compareTo(found.odometerKm()));
        Assertions.assertTrue(found.isFullTank());
        Assertions.assertEquals("BP Station", found.fuelStationName());
        Assertions.assertEquals("456 Oak Ave", found.fuelStationLocation());
        Assertions.assertEquals(0, new BigDecimal("34.05224000").compareTo(found.latitude()));
        Assertions.assertEquals(0, new BigDecimal("-118.24368000").compareTo(found.longitude()));
        Assertions.assertEquals("debit_card", found.paymentMethod());
        Assertions.assertEquals("RCP-UPD-001", found.receiptNumber());
        Assertions.assertEquals("Updated fill", found.notes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        FuelTransactionRepository repository = new FuelTransactionRepository();

        FuelTransaction testTransaction = new FuelTransaction(
            0L, vehicleId, driverId, LocalDateTime.now(),
            "Gasoline", new BigDecimal("40.00"), new BigDecimal("1.50"), new BigDecimal("60.00"),
            new BigDecimal("30000.00"), false, "Quick Stop", "300 Fuel Rd",
            new BigDecimal("39.95230000"), new BigDecimal("-75.16370000"), "cash", "RCP-INI-001", "Initial fill",
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testTransaction);

        FuelTransaction updatedTransaction = new FuelTransaction(
            insertedId, vehicleId, null, LocalDateTime.now(),
            "E85", new BigDecimal("25.00"), null, null,
            null, true, null, null,
            null, null, null, null, null,
            LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedTransaction);
        Assertions.assertTrue(updateResult);

        FuelTransaction found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.fuelTransactionId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertNull(found.driverId());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.transactionTimestamp());
        Assertions.assertEquals("E85", found.fuelType());
        Assertions.assertEquals(0, new BigDecimal("25.00").compareTo(found.quantityLiters()));
        Assertions.assertNull(found.pricePerLiter());
        Assertions.assertNull(found.totalCost());
        Assertions.assertNull(found.odometerKm());
        Assertions.assertTrue(found.isFullTank());
        Assertions.assertNull(found.fuelStationName());
        Assertions.assertNull(found.fuelStationLocation());
        Assertions.assertNull(found.latitude());
        Assertions.assertNull(found.longitude());
        Assertions.assertNull(found.paymentMethod());
        Assertions.assertNull(found.receiptNumber());
        Assertions.assertNull(found.notes());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        FuelTransactionRepository repository = new FuelTransactionRepository();
        FuelTransaction nonExistent = new FuelTransaction(
            Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE, LocalDateTime.now(),
            "Gasoline", new BigDecimal("10.00"), new BigDecimal("1.55"), new BigDecimal("15.50"),
            new BigDecimal("20000.00"), false, "Quick Stop", "300 Hwy Dr",
            new BigDecimal("41.87840000"), new BigDecimal("-87.62970000"), "cash", "RCP-NON-001", "Emergency fill",
            LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveFuelTransaction_WhenIdExists() throws SQLException {
        FuelTransactionRepository repository = new FuelTransactionRepository();

        FuelTransaction testTransaction = new FuelTransaction(
            0L, vehicleId, driverId, LocalDateTime.now(),
            "Gasoline", new BigDecimal("25.00"), new BigDecimal("1.60"), new BigDecimal("40.00"),
            new BigDecimal("35000.00"), false, "Mobil Station", "400 Pump St",
            new BigDecimal("29.76040000"), new BigDecimal("-95.36980000"), "fleet_card", "RCP-DEL-001", "Regular stop",
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testTransaction);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        FuelTransaction found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        FuelTransactionRepository repository = new FuelTransactionRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
