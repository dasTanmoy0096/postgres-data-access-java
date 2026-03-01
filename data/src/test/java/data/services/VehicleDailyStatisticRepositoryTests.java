package data.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.sql.SQLException;

import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.VehicleDailyStatistic;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class VehicleDailyStatisticRepositoryTests {
    private final long vehicleId;

    public VehicleDailyStatisticRepositoryTests(TestDataFixture testDataFixture) {
        vehicleId = testDataFixture.getVehicleId();
    }

    @Test
    public final void findById_ShouldReturnVehicleDailyStatistic_WhenIdExists() throws SQLException {
        VehicleDailyStatisticRepository repository = new VehicleDailyStatisticRepository();

        LocalDate statDate = LocalDate.of(2025, 1, 2);
        VehicleDailyStatistic testStat = new VehicleDailyStatistic(
            0L, vehicleId, statDate,
            10, new BigDecimal("250.00"), 360, 45,
            new BigDecimal("30.00"), new BigDecimal("12.50"), new BigDecimal("41.67"), new BigDecimal("110.00"), new BigDecimal("8.33"),
            new BigDecimal("6.00"), 3, 0, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testStat);

        VehicleDailyStatistic found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.statisticId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(statDate, found.statisticDate());
        Assertions.assertEquals(10, found.totalTrips());
        Assertions.assertEquals(0, new BigDecimal("250.00").compareTo(found.totalDistanceKm()));
        Assertions.assertEquals(360, found.totalDurationMinutes());
        Assertions.assertEquals(45, found.totalIdleTimeMinutes());
        Assertions.assertEquals(0, new BigDecimal("30.00").compareTo(found.totalFuelConsumedLiters()));
        Assertions.assertEquals(0, new BigDecimal("12.50").compareTo(found.totalEnergyConsumedKwh()));
        Assertions.assertEquals(0, new BigDecimal("41.67").compareTo(found.averageSpeedKmh()));
        Assertions.assertEquals(0, new BigDecimal("110.00").compareTo(found.maxSpeedKmh()));
        Assertions.assertEquals(0, new BigDecimal("8.33").compareTo(found.averageFuelEconomyKmpl()));
        Assertions.assertEquals(0, new BigDecimal("6.00").compareTo(found.engineRuntimeHours()));
        Assertions.assertEquals(3, found.alertCount());
        Assertions.assertEquals(0, found.dtcCount());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        VehicleDailyStatisticRepository repository = new VehicleDailyStatisticRepository();
        VehicleDailyStatistic testStat = new VehicleDailyStatistic(
            0L, vehicleId, LocalDate.of(2025, 6, 15),
            7, new BigDecimal("185.00"), 240, 35,
            null, null, null, null, null,
            null, 3, 1, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testStat);

        VehicleDailyStatistic found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.statisticId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(LocalDate.of(2025, 6, 15), found.statisticDate());
        Assertions.assertEquals(7, found.totalTrips());
        Assertions.assertEquals(0, new BigDecimal("185.00").compareTo(found.totalDistanceKm()));
        Assertions.assertEquals(240, found.totalDurationMinutes());
        Assertions.assertEquals(35, found.totalIdleTimeMinutes());
        Assertions.assertNull(found.totalFuelConsumedLiters());
        Assertions.assertNull(found.totalEnergyConsumedKwh());
        Assertions.assertNull(found.averageSpeedKmh());
        Assertions.assertNull(found.maxSpeedKmh());
        Assertions.assertNull(found.averageFuelEconomyKmpl());
        Assertions.assertNull(found.engineRuntimeHours());
        Assertions.assertEquals(3, found.alertCount());
        Assertions.assertEquals(1, found.dtcCount());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        VehicleDailyStatisticRepository repository = new VehicleDailyStatisticRepository();

        VehicleDailyStatistic found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        VehicleDailyStatisticRepository repository = new VehicleDailyStatisticRepository();

        VehicleDailyStatistic testStat = new VehicleDailyStatistic(
            0L, vehicleId, LocalDate.of(2025, 1, 3),
            1, new BigDecimal("10.00"), 30, 5,
            new BigDecimal("2.00"), new BigDecimal("1.00"), new BigDecimal("20.00"), new BigDecimal("35.00"), new BigDecimal("5.00"),
            new BigDecimal("0.80"), 0, 0, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testStat);

        ArrayList<VehicleDailyStatistic> stats = repository.findAll();

        Assertions.assertTrue(stats.size() >= 1);

        boolean found = false;
        for (VehicleDailyStatistic vehicleDailyStatistic : stats) {
            if (vehicleDailyStatistic.statisticId() == insertedId) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found);
    }

    @Test
    public final void update_ShouldModifyVehicleDailyStatistic_WhenIdExists() throws SQLException {
        VehicleDailyStatisticRepository repository = new VehicleDailyStatisticRepository();

        LocalDate statDate = LocalDate.of(2025, 1, 4);
        VehicleDailyStatistic testStat = new VehicleDailyStatistic(
            0L, vehicleId, statDate,
            5, new BigDecimal("100.00"), 120, 20,
            new BigDecimal("10.00"), new BigDecimal("4.00"), new BigDecimal("50.00"), new BigDecimal("80.00"), new BigDecimal("10.00"),
            new BigDecimal("2.00"), 1, 0, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testStat);

        VehicleDailyStatistic updatedStat = new VehicleDailyStatistic(
            insertedId, vehicleId, statDate,
            12, new BigDecimal("300.00"), 400, 60,
            new BigDecimal("25.00"), new BigDecimal("5.00"), new BigDecimal("45.00"), new BigDecimal("120.00"), new BigDecimal("12.00"),
            new BigDecimal("6.67"), 5, 2, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedStat);
        Assertions.assertTrue(updateResult);

        VehicleDailyStatistic found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.statisticId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(statDate, found.statisticDate());
        Assertions.assertEquals(12, found.totalTrips());
        Assertions.assertEquals(0, new BigDecimal("300.00").compareTo(found.totalDistanceKm()));
        Assertions.assertEquals(400, found.totalDurationMinutes());
        Assertions.assertEquals(60, found.totalIdleTimeMinutes());
        Assertions.assertEquals(0, new BigDecimal("25.00").compareTo(found.totalFuelConsumedLiters()));
        Assertions.assertEquals(0, new BigDecimal("5.00").compareTo(found.totalEnergyConsumedKwh()));
        Assertions.assertEquals(0, new BigDecimal("45.00").compareTo(found.averageSpeedKmh()));
        Assertions.assertEquals(0, new BigDecimal("120.00").compareTo(found.maxSpeedKmh()));
        Assertions.assertEquals(0, new BigDecimal("12.00").compareTo(found.averageFuelEconomyKmpl()));
        Assertions.assertEquals(0, new BigDecimal("6.67").compareTo(found.engineRuntimeHours()));
        Assertions.assertEquals(5, found.alertCount());
        Assertions.assertEquals(2, found.dtcCount());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        VehicleDailyStatisticRepository repository = new VehicleDailyStatisticRepository();

        LocalDate statDate = LocalDate.of(2025, 1, 6);
        VehicleDailyStatistic testStat = new VehicleDailyStatistic(
            0L, vehicleId, statDate,
            5, new BigDecimal("100.00"), 120, 20,
            new BigDecimal("10.00"), new BigDecimal("4.00"), new BigDecimal("50.00"), new BigDecimal("80.00"), new BigDecimal("10.00"),
            new BigDecimal("2.00"), 1, 0, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testStat);

        VehicleDailyStatistic updatedStat = new VehicleDailyStatistic(
            insertedId, vehicleId, statDate,
            15, new BigDecimal("350.00"), 500, 75,
            null, null, null, null, null,
            null, 8, 3, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedStat);
        Assertions.assertTrue(updateResult);

        VehicleDailyStatistic found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.statisticId());
        Assertions.assertEquals(vehicleId, found.vehicleId());
        Assertions.assertEquals(statDate, found.statisticDate());
        Assertions.assertEquals(15, found.totalTrips());
        Assertions.assertEquals(0, new BigDecimal("350.00").compareTo(found.totalDistanceKm()));
        Assertions.assertEquals(500, found.totalDurationMinutes());
        Assertions.assertEquals(75, found.totalIdleTimeMinutes());
        Assertions.assertNull(found.totalFuelConsumedLiters());
        Assertions.assertNull(found.totalEnergyConsumedKwh());
        Assertions.assertNull(found.averageSpeedKmh());
        Assertions.assertNull(found.maxSpeedKmh());
        Assertions.assertNull(found.averageFuelEconomyKmpl());
        Assertions.assertNull(found.engineRuntimeHours());
        Assertions.assertEquals(8, found.alertCount());
        Assertions.assertEquals(3, found.dtcCount());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        VehicleDailyStatisticRepository repository = new VehicleDailyStatisticRepository();
        VehicleDailyStatistic nonExistent = new VehicleDailyStatistic(
            Long.MAX_VALUE, Long.MAX_VALUE, LocalDate.now(),
            0, new BigDecimal("0.00"), 0, 0,
            new BigDecimal("0.00"), new BigDecimal("0.00"), new BigDecimal("0.00"), new BigDecimal("0.00"), new BigDecimal("0.00"),
            new BigDecimal("0.00"), 0, 0, LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveVehicleDailyStatistic_WhenIdExists() throws SQLException {
        VehicleDailyStatisticRepository repository = new VehicleDailyStatisticRepository();

        VehicleDailyStatistic testStat = new VehicleDailyStatistic(
            0L, vehicleId, LocalDate.of(2025, 1, 5),
            1, new BigDecimal("10.00"), 30, 5,
            new BigDecimal("3.00"), new BigDecimal("1.50"), new BigDecimal("25.00"), new BigDecimal("40.00"), new BigDecimal("6.00"),
            new BigDecimal("1.20"), 0, 0, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testStat);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        VehicleDailyStatistic found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        VehicleDailyStatisticRepository repository = new VehicleDailyStatisticRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
