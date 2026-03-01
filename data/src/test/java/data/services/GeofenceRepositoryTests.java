package data.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.sql.SQLException;

import data.fixtures.TestDataFixture;
import data.fixtures.TestDataInjector;
import data.models.Geofence;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestDataInjector.class)
public final class GeofenceRepositoryTests {
    private final long organizationId;

    public GeofenceRepositoryTests(TestDataFixture testDataFixture) {
        organizationId = testDataFixture.getOrganizationId();
    }

    @Test
    public final void findById_ShouldReturnGeofence_WhenIdExists() throws SQLException {
        GeofenceRepository repository = new GeofenceRepository();
        Geofence testGeofence = new Geofence(
            0L, organizationId, "Find Test Zone", "POLYGON",
            new BigDecimal("51.5074"), new BigDecimal("-0.1278"), new BigDecimal("1000.00"),
            "51.5,-0.1;51.6,-0.1;51.6,-0.2", "A test geofence",
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testGeofence);

        Geofence found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.geofenceId());
        Assertions.assertEquals(organizationId, found.organizationId());
        Assertions.assertEquals("Find Test Zone", found.geofenceName());
        Assertions.assertEquals("POLYGON", found.geofenceType());
        Assertions.assertEquals(0, new BigDecimal("51.5074").compareTo(found.centerLatitude()));
        Assertions.assertEquals(0, new BigDecimal("-0.1278").compareTo(found.centerLongitude()));
        Assertions.assertEquals(0, new BigDecimal("1000.00").compareTo(found.radiusMeters()));
        Assertions.assertEquals("51.5,-0.1;51.6,-0.1;51.6,-0.2", found.polygonCoordinates());
        Assertions.assertEquals("A test geofence", found.description());
        Assertions.assertTrue(found.isActive());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void findById_ShouldReturnNullValues_ForNullableFields() throws SQLException {
        GeofenceRepository repository = new GeofenceRepository();
        Geofence testGeofence = new Geofence(
            0L, organizationId, "Null Test Zone", "CIRCLE",
            null, null, null, null, null,
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testGeofence);

        Geofence found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.geofenceId());
        Assertions.assertEquals(organizationId, found.organizationId());
        Assertions.assertEquals("Null Test Zone", found.geofenceName());
        Assertions.assertEquals("CIRCLE", found.geofenceType());
        Assertions.assertNull(found.centerLatitude());
        Assertions.assertNull(found.centerLongitude());
        Assertions.assertNull(found.radiusMeters());
        Assertions.assertNull(found.polygonCoordinates());
        Assertions.assertNull(found.description());
        Assertions.assertTrue(found.isActive());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void findById_ShouldReturnNull_WhenIdDoesNotExist() throws SQLException {
        GeofenceRepository repository = new GeofenceRepository();

        Geofence found = repository.findById(Long.MAX_VALUE);

        Assertions.assertNull(found);
    }

    @Test
    public final void findAll_ShouldReturnNonEmptyList() throws SQLException {
        GeofenceRepository repository = new GeofenceRepository();
        Geofence testGeofence = new Geofence(
            0L, organizationId, "FindAll Test Zone", "CIRCLE",
            new BigDecimal("34.0522"), new BigDecimal("-118.2437"), new BigDecimal("750.00"), "34.0522,-118.2437;34.0532,-118.2427", "FindAll test geofence",
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testGeofence);

        ArrayList<Geofence> geofences = repository.findAll();

        Assertions.assertTrue(geofences.size() >= 1);

        boolean found = false;
        for (Geofence geofence : geofences) {
            if (geofence.geofenceId() == insertedId) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found);
    }

    @Test
    public final void update_ShouldModifyGeofence_WhenIdExists() throws SQLException {
        GeofenceRepository repository = new GeofenceRepository();
        Geofence testGeofence = new Geofence(
            0L, organizationId, "Original Zone", "CIRCLE",
            new BigDecimal("40.7128"), new BigDecimal("-74.0060"), new BigDecimal("500.00"), "40.7128,-74.0060;40.7138,-74.0050", "Original description",
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testGeofence);

        Geofence updatedGeofence = new Geofence(
            insertedId, organizationId, "Updated Zone", "POLYGON",
            new BigDecimal("51.5074"), new BigDecimal("-0.1278"), new BigDecimal("2000.00"),
            "51.5,-0.1;51.6,-0.2", "Updated description",
            false, LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedGeofence);
        Assertions.assertTrue(updateResult);

        Geofence found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.geofenceId());
        Assertions.assertEquals(organizationId, found.organizationId());
        Assertions.assertEquals("Updated Zone", found.geofenceName());
        Assertions.assertEquals("POLYGON", found.geofenceType());
        Assertions.assertEquals(0, new BigDecimal("51.5074").compareTo(found.centerLatitude()));
        Assertions.assertEquals(0, new BigDecimal("-0.1278").compareTo(found.centerLongitude()));
        Assertions.assertEquals(0, new BigDecimal("2000.00").compareTo(found.radiusMeters()));
        Assertions.assertEquals("51.5,-0.1;51.6,-0.2", found.polygonCoordinates());
        Assertions.assertEquals("Updated description", found.description());
        Assertions.assertFalse(found.isActive());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void update_ShouldModifyNullValues_ForNullableFields() throws SQLException {
        GeofenceRepository repository = new GeofenceRepository();
        Geofence testGeofence = new Geofence(
            0L, organizationId, "Original Zone", "CIRCLE",
            new BigDecimal("40.7128"), new BigDecimal("-74.0060"), new BigDecimal("500.00"), "40.7128,-74.0060;40.7138,-74.0050", "Original description",
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testGeofence);

        Geofence updatedGeofence = new Geofence(
            insertedId, organizationId, "Updated Zone", "POLYGON",
            null, null, null,
            null, null,
            false, LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean updateResult = repository.update(updatedGeofence);
        Assertions.assertTrue(updateResult);

        Geofence found = repository.findById(insertedId);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(insertedId, found.geofenceId());
        Assertions.assertEquals(organizationId, found.organizationId());
        Assertions.assertEquals("Updated Zone", found.geofenceName());
        Assertions.assertEquals("POLYGON", found.geofenceType());
        Assertions.assertNull(found.centerLatitude());
        Assertions.assertNull(found.centerLongitude());
        Assertions.assertNull(found.radiusMeters());
        Assertions.assertNull(found.polygonCoordinates());
        Assertions.assertNull(found.description());
        Assertions.assertFalse(found.isActive());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.createdAt());
        Assertions.assertNotEquals(LocalDateTime.MIN, found.updatedAt());
    }

    @Test
    public final void update_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        GeofenceRepository repository = new GeofenceRepository();
        Geofence nonExistent = new Geofence(
            Long.MAX_VALUE, Long.MAX_VALUE, "Non-Existent", "CIRCLE",
            new BigDecimal("48.8566"), new BigDecimal("2.3522"), new BigDecimal("300.00"), "48.8566,2.3522;48.8576,2.3532", "Non-existent geofence",
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        boolean result = repository.update(nonExistent);

        Assertions.assertFalse(result);
    }

    @Test
    public final void deleteById_ShouldRemoveGeofence_WhenIdExists() throws SQLException {
        GeofenceRepository repository = new GeofenceRepository();
        Geofence testGeofence = new Geofence(
            0L, organizationId, "Delete Test Zone", "CIRCLE",
            new BigDecimal("35.6762"), new BigDecimal("139.6503"), new BigDecimal("1000.00"), "35.6762,139.6503;35.6772,139.6513", "Delete test geofence",
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );

        long insertedId = repository.insert(testGeofence);

        boolean deleteResult = repository.deleteById(insertedId);
        Assertions.assertTrue(deleteResult);

        Geofence found = repository.findById(insertedId);
        Assertions.assertNull(found);
    }

    @Test
    public final void deleteById_ShouldReturnFalse_WhenIdDoesNotExist() throws SQLException {
        GeofenceRepository repository = new GeofenceRepository();

        boolean result = repository.deleteById(Long.MAX_VALUE);

        Assertions.assertFalse(result);
    }
}
