package data.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.sql.SQLException;

import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.FleetDailyStatistic;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class FleetDailyStatisticRepositoryTests {
    private final long fleetId;

    public FleetDailyStatisticRepositoryTests(TestDataFixture testDataFixture) {
        fleetId = testDataFixture.getFleetId();
    }

    @Test
    public final void findById_ShouldReturnFleetDailyStatistic_WhenIdExists() throws SQLException {
        FleetDailyStatisticRepository repository = new FleetDailyStatisticRepository();
        FleetDailyStatistic testStat = new FleetDailyStatistic(
            0L, fleetId, LocalDate.of(2025, 1, 2),
            10, 25, new BigDecimal("1500.00"), new BigDecimal("120.50"), new BigDecimal("500.00"), new BigDecimal("45.00"), new BigDecimal("75.50"), new BigDecimal("8.50"), new BigDecimal("2500.00"), new BigDecimal("3000.00"),
            3, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testStat);

        FleetDailyStatistic found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.statisticId());
        Assertions.assertEquals(fleetId, found.fleetId());
        Assertions.assertEquals(LocalDate.of(2025, 1, 2), found.statisticDate());
        Assertions.assertEquals(10, found.activeVehicleCount());
        Assertions.assertEquals(25, found.totalTrips());
        Assertions.assertEquals(0, new BigDecimal("1500.00").compareTo(found.totalDistanceKm()));
        Assertions.assertEquals(0, new BigDecimal("120.50").compareTo(found.totalDurationHours()));
        Assertions.assertEquals(0, new BigDecimal("500.00").compareTo(found.totalFuelConsumedLiters()));
        Assertions.assertEquals(0, new BigDecimal("45.00").compareTo(found.totalEnergyConsumedKwh()));
        Assertions.assertEquals(0, new BigDecimal("75.50").compareTo(found.averageFleetUtilizationPercent()));
        Assertions.assertEquals(0, new BigDecimal("8.50").compareTo(found.averageFuelEconomyKmpl()));
        Assertions.assertEquals(0, new BigDecimal("2500.00").compareTo(found.totalMaintenanceCost()));
        Assertions.assertEquals(0, new BigDecimal("3000.00").compareTo(found.totalFuelCost()));
        Assertions.assertEquals(3, found.totalAlertCount());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        FleetDailyStatisticRepository repository = new FleetDailyStatisticRepository();
        FleetDailyStatistic testStat = new FleetDailyStatistic(
            0L, fleetId, LocalDate.of(2025, 6, 15),
            8, 20, new BigDecimal("1200.00"), new BigDecimal("95.00"), null, null, null, null, null, null,
            4, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testStat);

        FleetDailyStatistic found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.statisticId());
        Assertions.assertEquals(fleetId, found.fleetId());
        Assertions.assertEquals(LocalDate.of(2025, 6, 15), found.statisticDate());
        Assertions.assertEquals(8, found.activeVehicleCount());
        Assertions.assertEquals(20, found.totalTrips());
        Assertions.assertEquals(0, new BigDecimal("1200.00").compareTo(found.totalDistanceKm()));
        Assertions.assertEquals(0, new BigDecimal("95.00").compareTo(found.totalDurationHours()));
        Assertions.assertNull(found.totalFuelConsumedLiters());
        Assertions.assertNull(found.totalEnergyConsumedKwh());
        Assertions.assertNull(found.averageFleetUtilizationPercent());
        Assertions.assertNull(found.averageFuelEconomyKmpl());
        Assertions.assertNull(found.totalMaintenanceCost());
        Assertions.assertNull(found.totalFuelCost());
        Assertions.assertEquals(4, found.totalAlertCount());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        FleetDailyStatisticRepository repository = new FleetDailyStatisticRepository();

        FleetDailyStatistic found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        FleetDailyStatisticRepository repository = new FleetDailyStatisticRepository();
        FleetDailyStatistic testStat = new FleetDailyStatistic(
            0L, fleetId, LocalDate.of(2025, 1, 3),
            5, 10, new BigDecimal("800.00"), new BigDecimal("60.00"), new BigDecimal("280.00"), new BigDecimal("20.00"), new BigDecimal("60.00"), new BigDecimal("7.00"), new BigDecimal("1200.00"), new BigDecimal("1800.00"),
            1, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testStat);

        ArrayList<FleetDailyStatistic> stats = repository.findAll();

        Assertions.assertTrue(stats.size() >= 1);

        boolean found = false;
        for (FleetDailyStatistic stat : stats) {
            if (stat.statisticId() == insertedId) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found);
    }

    @Test
    public final void update_ShouldModifyFleetDailyStatistic_WhenIdExists() throws SQLException {
        FleetDailyStatisticRepository repository = new FleetDailyStatisticRepository();
        FleetDailyStatistic testStat = new FleetDailyStatistic(
            0L, fleetId, LocalDate.of(2025, 1, 4),
            5, 10, new BigDecimal("800.00"), new BigDecimal("60.00"), new BigDecimal("300.00"), new BigDecimal("25.00"), new BigDecimal("65.00"), new BigDecimal("7.50"), new BigDecimal("1500.00"), new BigDecimal("2000.00"),
            1, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testStat);

        FleetDailyStatistic updatedStat = new FleetDailyStatistic(
            insertedId, fleetId, LocalDate.of(2025, 1, 14),
            15, 40, new BigDecimal("2500.00"), new BigDecimal("200.00"), new BigDecimal("800.00"), new BigDecimal("50.00"), new BigDecimal("82.00"), new BigDecimal("9.20"), new BigDecimal("3500.00"), new BigDecimal("4000.00"),
            5, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedStat);
        Assertions.assertTrue(updateResult);

        FleetDailyStatistic found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(LocalDate.of(2025, 1, 14), found.statisticDate());
        Assertions.assertEquals(15, found.activeVehicleCount());
        Assertions.assertEquals(40, found.totalTrips());
        Assertions.assertEquals(0, new BigDecimal("2500.00").compareTo(found.totalDistanceKm()));
        Assertions.assertEquals(0, new BigDecimal("200.00").compareTo(found.totalDurationHours()));
        Assertions.assertEquals(0, new BigDecimal("800.00").compareTo(found.totalFuelConsumedLiters()));
        Assertions.assertEquals(0, new BigDecimal("50.00").compareTo(found.totalEnergyConsumedKwh()));
        Assertions.assertEquals(0, new BigDecimal("82.00").compareTo(found.averageFleetUtilizationPercent()));
        Assertions.assertEquals(0, new BigDecimal("9.20").compareTo(found.averageFuelEconomyKmpl()));
        Assertions.assertEquals(0, new BigDecimal("3500.00").compareTo(found.totalMaintenanceCost()));
        Assertions.assertEquals(0, new BigDecimal("4000.00").compareTo(found.totalFuelCost()));
        Assertions.assertEquals(5, found.totalAlertCount());
        Assertions.assertEquals(insertedId, found.statisticId());
        Assertions.assertEquals(fleetId, found.fleetId());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        FleetDailyStatisticRepository repository = new FleetDailyStatisticRepository();

        FleetDailyStatistic testStat = new FleetDailyStatistic(
            0L, fleetId, LocalDate.of(2025, 1, 6),
            5, 10, new BigDecimal("800.00"), new BigDecimal("60.00"), new BigDecimal("300.00"), new BigDecimal("25.00"), new BigDecimal("65.00"), new BigDecimal("7.50"), new BigDecimal("1500.00"), new BigDecimal("2000.00"),
            1, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testStat);

        FleetDailyStatistic updatedStat = new FleetDailyStatistic(
            insertedId, fleetId, LocalDate.of(2025, 1, 16),
            20, 50, new BigDecimal("3000.00"), new BigDecimal("250.00"), null, null, null, null, null, null,
            7, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedStat);
        Assertions.assertTrue(updateResult);

        FleetDailyStatistic found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(LocalDate.of(2025, 1, 16), found.statisticDate());
        Assertions.assertEquals(20, found.activeVehicleCount());
        Assertions.assertEquals(50, found.totalTrips());
        Assertions.assertEquals(0, new BigDecimal("3000.00").compareTo(found.totalDistanceKm()));
        Assertions.assertEquals(0, new BigDecimal("250.00").compareTo(found.totalDurationHours()));
        Assertions.assertNull(found.totalFuelConsumedLiters());
        Assertions.assertNull(found.totalEnergyConsumedKwh());
        Assertions.assertNull(found.averageFleetUtilizationPercent());
        Assertions.assertNull(found.averageFuelEconomyKmpl());
        Assertions.assertNull(found.totalMaintenanceCost());
        Assertions.assertNull(found.totalFuelCost());
        Assertions.assertEquals(7, found.totalAlertCount());
        Assertions.assertEquals(insertedId, found.statisticId());
        Assertions.assertEquals(fleetId, found.fleetId());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        FleetDailyStatisticRepository repository = new FleetDailyStatisticRepository();
        FleetDailyStatistic nonExistent = new FleetDailyStatistic(
            Long.MAX_VALUE, Long.MAX_VALUE, LocalDate.of(2026, 1, 1),
            0, 0, new BigDecimal("0.00"), new BigDecimal("0.00"), new BigDecimal("0.00"), new BigDecimal("0.00"), new BigDecimal("0.00"), new BigDecimal("0.00"), new BigDecimal("0.00"), new BigDecimal("0.00"),
            0, LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveFleetDailyStatistic_WhenIdExists() throws SQLException {
        FleetDailyStatisticRepository repository = new FleetDailyStatisticRepository();
        FleetDailyStatistic testStat = new FleetDailyStatistic(
            0L, fleetId, LocalDate.of(2025, 1, 5),
            5, 10, new BigDecimal("800.00"), new BigDecimal("60.00"), new BigDecimal("350.00"), new BigDecimal("30.00"), new BigDecimal("70.00"), new BigDecimal("8.00"), new BigDecimal("1800.00"), new BigDecimal("2200.00"),
            1, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testStat);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        FleetDailyStatistic found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        FleetDailyStatisticRepository repository = new FleetDailyStatisticRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
