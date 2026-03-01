package data.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.sql.SQLException;

import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.DriverSafetyScore;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class DriverSafetyScoreRepositoryTests {
    private final long driverId;

    public DriverSafetyScoreRepositoryTests(TestDataFixture testDataFixture) {
        driverId = testDataFixture.getDriverId();
    }

    @Test
    public final void findById_ShouldReturnDriverSafetyScore_WhenIdExists() throws SQLException {
        DriverSafetyScoreRepository repository = new DriverSafetyScoreRepository();
        DriverSafetyScore testScore = new DriverSafetyScore(
            0L, driverId, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31),
            50, new BigDecimal("1500.00"), new BigDecimal("120.50"), 5, 3, 2, 8, 45,
            new BigDecimal("85.50"), new BigDecimal("90.00"), new BigDecimal("88.00"), new BigDecimal("92.00"), new BigDecimal("78.00"), new BigDecimal("82.00"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testScore);

        DriverSafetyScore found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.safetyScoreId());
        Assertions.assertEquals(driverId, found.driverId());
        Assertions.assertEquals(LocalDate.of(2026, 1, 1), found.evaluationPeriodStart());
        Assertions.assertEquals(LocalDate.of(2026, 1, 31), found.evaluationPeriodEnd());
        Assertions.assertEquals(50, found.totalTrips());
        Assertions.assertEquals(0, new BigDecimal("1500.00").compareTo(found.totalDistanceKm()));
        Assertions.assertEquals(0, new BigDecimal("120.50").compareTo(found.totalDurationHours()));
        Assertions.assertEquals(5, found.harshAccelerationCount());
        Assertions.assertEquals(3, found.harshBrakingCount());
        Assertions.assertEquals(2, found.harshCorneringCount());
        Assertions.assertEquals(8, found.speedingCount());
        Assertions.assertEquals(45, found.idlingMinutes());
        Assertions.assertEquals(0, new BigDecimal("85.50").compareTo(found.overallScore()));
        Assertions.assertEquals(0, new BigDecimal("90.00").compareTo(found.accelerationScore()));
        Assertions.assertEquals(0, new BigDecimal("88.00").compareTo(found.brakingScore()));
        Assertions.assertEquals(0, new BigDecimal("92.00").compareTo(found.corneringScore()));
        Assertions.assertEquals(0, new BigDecimal("78.00").compareTo(found.speedingScore()));
        Assertions.assertEquals(0, new BigDecimal("82.00").compareTo(found.efficiencyScore()));
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        DriverSafetyScoreRepository repository = new DriverSafetyScoreRepository();

        DriverSafetyScore testScore = new DriverSafetyScore(
            0L, driverId, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31),
            10, new BigDecimal("500.00"), new BigDecimal("40.00"), 1, 0, 0, 2, 15,
            new BigDecimal("75.00"), null, null, null, null, null,
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testScore);

        DriverSafetyScore found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.safetyScoreId());
        Assertions.assertEquals(driverId, found.driverId());
        Assertions.assertEquals(LocalDate.of(2026, 1, 1), found.evaluationPeriodStart());
        Assertions.assertEquals(LocalDate.of(2026, 1, 31), found.evaluationPeriodEnd());
        Assertions.assertEquals(10, found.totalTrips());
        Assertions.assertEquals(0, new BigDecimal("500.00").compareTo(found.totalDistanceKm()));
        Assertions.assertEquals(0, new BigDecimal("40.00").compareTo(found.totalDurationHours()));
        Assertions.assertEquals(1, found.harshAccelerationCount());
        Assertions.assertEquals(0, found.harshBrakingCount());
        Assertions.assertEquals(0, found.harshCorneringCount());
        Assertions.assertEquals(2, found.speedingCount());
        Assertions.assertEquals(15, found.idlingMinutes());
        Assertions.assertEquals(0, new BigDecimal("75.00").compareTo(found.overallScore()));
        Assertions.assertNull(found.accelerationScore());
        Assertions.assertNull(found.brakingScore());
        Assertions.assertNull(found.corneringScore());
        Assertions.assertNull(found.speedingScore());
        Assertions.assertNull(found.efficiencyScore());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        DriverSafetyScoreRepository repository = new DriverSafetyScoreRepository();

        DriverSafetyScore found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        DriverSafetyScoreRepository repository = new DriverSafetyScoreRepository();
        DriverSafetyScore testScore = new DriverSafetyScore(
            0L, driverId, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31),
            10, new BigDecimal("500.00"), new BigDecimal("40.00"), 1, 0, 0, 2, 15,
            new BigDecimal("75.00"), new BigDecimal("78.00"), new BigDecimal("74.00"), new BigDecimal("80.00"), new BigDecimal("68.00"), new BigDecimal("72.00"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testScore);

        ArrayList<DriverSafetyScore> scores = repository.findAll();

        Assertions.assertTrue(scores.size() >= 1);

        boolean found = false;
        for (DriverSafetyScore score : scores) {
            if (score.safetyScoreId() == insertedId) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found);
    }

    @Test
    public final void update_ShouldModifyDriverSafetyScore_WhenIdExists() throws SQLException {
        DriverSafetyScoreRepository repository = new DriverSafetyScoreRepository();
        DriverSafetyScore testScore = new DriverSafetyScore(
            0L, driverId, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31),
            10, new BigDecimal("500.00"), new BigDecimal("40.00"), 1, 0, 0, 2, 15,
            new BigDecimal("75.00"), new BigDecimal("80.00"), new BigDecimal("76.00"), new BigDecimal("82.00"), new BigDecimal("70.00"), new BigDecimal("74.00"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testScore);

        DriverSafetyScore updatedScore = new DriverSafetyScore(
            insertedId, driverId, LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28),
            75, new BigDecimal("2200.00"), new BigDecimal("180.00"), 2, 1, 0, 3, 30,
            new BigDecimal("92.00"), new BigDecimal("88.00"), new BigDecimal("85.00"), new BigDecimal("90.00"), new BigDecimal("80.00"), new BigDecimal("82.00"),
            LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedScore);
        Assertions.assertTrue(updateResult);

        DriverSafetyScore found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.safetyScoreId());
        Assertions.assertEquals(driverId, found.driverId());
        Assertions.assertEquals(LocalDate.of(2026, 2, 1), found.evaluationPeriodStart());
        Assertions.assertEquals(LocalDate.of(2026, 2, 28), found.evaluationPeriodEnd());
        Assertions.assertEquals(75, found.totalTrips());
        Assertions.assertEquals(0, new BigDecimal("2200.00").compareTo(found.totalDistanceKm()));
        Assertions.assertEquals(0, new BigDecimal("180.00").compareTo(found.totalDurationHours()));
        Assertions.assertEquals(2, found.harshAccelerationCount());
        Assertions.assertEquals(1, found.harshBrakingCount());
        Assertions.assertEquals(0, found.harshCorneringCount());
        Assertions.assertEquals(3, found.speedingCount());
        Assertions.assertEquals(30, found.idlingMinutes());
        Assertions.assertEquals(0, new BigDecimal("92.00").compareTo(found.overallScore()));
        Assertions.assertEquals(0, new BigDecimal("88.00").compareTo(found.accelerationScore()));
        Assertions.assertEquals(0, new BigDecimal("85.00").compareTo(found.brakingScore()));
        Assertions.assertEquals(0, new BigDecimal("90.00").compareTo(found.corneringScore()));
        Assertions.assertEquals(0, new BigDecimal("80.00").compareTo(found.speedingScore()));
        Assertions.assertEquals(0, new BigDecimal("82.00").compareTo(found.efficiencyScore()));
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        DriverSafetyScoreRepository repository = new DriverSafetyScoreRepository();
        DriverSafetyScore testScore = new DriverSafetyScore(
            0L, driverId, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31),
            10, new BigDecimal("500.00"), new BigDecimal("40.00"), 1, 0, 0, 2, 15,
            new BigDecimal("75.00"), new BigDecimal("80.00"), new BigDecimal("76.00"), new BigDecimal("82.00"), new BigDecimal("70.00"), new BigDecimal("74.00"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testScore);

        DriverSafetyScore updatedScore = new DriverSafetyScore(
            insertedId, driverId, LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31),
            60, new BigDecimal("1800.00"), new BigDecimal("150.00"), 3, 2, 1, 4, 25,
            new BigDecimal("88.00"), null, null, null, null, null,
            LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedScore);
        Assertions.assertTrue(updateResult);

        DriverSafetyScore found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.safetyScoreId());
        Assertions.assertEquals(driverId, found.driverId());
        Assertions.assertEquals(LocalDate.of(2026, 3, 1), found.evaluationPeriodStart());
        Assertions.assertEquals(LocalDate.of(2026, 3, 31), found.evaluationPeriodEnd());
        Assertions.assertEquals(60, found.totalTrips());
        Assertions.assertEquals(0, new BigDecimal("1800.00").compareTo(found.totalDistanceKm()));
        Assertions.assertEquals(0, new BigDecimal("150.00").compareTo(found.totalDurationHours()));
        Assertions.assertEquals(3, found.harshAccelerationCount());
        Assertions.assertEquals(2, found.harshBrakingCount());
        Assertions.assertEquals(1, found.harshCorneringCount());
        Assertions.assertEquals(4, found.speedingCount());
        Assertions.assertEquals(25, found.idlingMinutes());
        Assertions.assertEquals(0, new BigDecimal("88.00").compareTo(found.overallScore()));
        Assertions.assertNull(found.accelerationScore());
        Assertions.assertNull(found.brakingScore());
        Assertions.assertNull(found.corneringScore());
        Assertions.assertNull(found.speedingScore());
        Assertions.assertNull(found.efficiencyScore());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        DriverSafetyScoreRepository repository = new DriverSafetyScoreRepository();
        DriverSafetyScore nonExistent = new DriverSafetyScore(
            Long.MAX_VALUE, Long.MAX_VALUE, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31),
            0, new BigDecimal("0.00"), new BigDecimal("0.00"), 0, 0, 0, 0, 0,
            new BigDecimal("0.00"), new BigDecimal("50.00"), new BigDecimal("50.00"), new BigDecimal("50.00"), new BigDecimal("50.00"), new BigDecimal("50.00"),
            LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveDriverSafetyScore_WhenIdExists() throws SQLException {
        DriverSafetyScoreRepository repository = new DriverSafetyScoreRepository();
        DriverSafetyScore testScore = new DriverSafetyScore(
            0L, driverId, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31),
            10, new BigDecimal("500.00"), new BigDecimal("40.00"), 1, 0, 0, 2, 15,
            new BigDecimal("75.00"), new BigDecimal("82.00"), new BigDecimal("79.00"), new BigDecimal("84.00"), new BigDecimal("71.00"), new BigDecimal("76.00"),
            LocalDateTime.MIN
        );

        long insertedId = repository.insert(testScore);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        DriverSafetyScore found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        DriverSafetyScoreRepository repository = new DriverSafetyScoreRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
