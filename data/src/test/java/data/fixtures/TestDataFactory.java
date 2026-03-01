package data.fixtures;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import data.models.AlertRule;
import data.models.Driver;
import data.models.Fleet;
import data.models.Geofence;
import data.models.MaintenanceType;
import data.models.Organization;
import data.models.SensorType;
import data.models.SystemUser;
import data.models.Trip;
import data.models.Vehicle;
import data.models.VehicleMake;
import data.models.VehicleModel;
import data.models.VehicleSensor;
import data.services.AlertRuleRepository;
import data.services.DriverRepository;
import data.services.FleetRepository;
import data.services.GeofenceRepository;
import data.services.MaintenanceTypeRepository;
import data.services.OrganizationRepository;
import data.services.SensorTypeRepository;
import data.services.SystemUserRepository;
import data.services.TripRepository;
import data.services.VehicleMakeRepository;
import data.services.VehicleModelRepository;
import data.services.VehicleRepository;
import data.services.VehicleSensorRepository;

public final class TestDataFactory {
    private TestDataFactory() {
    }

    // Insert methods

    public static final long insertOrganization() throws SQLException {
        OrganizationRepository repository = new OrganizationRepository();
        String uniqueId = UUID.randomUUID().toString();
        Organization model = new Organization(
            0L, "Test Org", "TEST_" + uniqueId, "Technology", "US", "UTC",
            "test_" + uniqueId + "@example.com", "+1-555-0100", "123 Test Street", "Suite 100",
            "TestCity", "TestState", "10001",
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );
        long id = repository.insert(model);
        return id;
    }

    public static final long insertVehicleMake() throws SQLException {
        VehicleMakeRepository repository = new VehicleMakeRepository();
        VehicleMake model = new VehicleMake(
            0L, "TestMake_" + UUID.randomUUID().toString(), "Japan", LocalDateTime.MIN
        );
        long id = repository.insert(model);
        return id;
    }

    public static final long insertSensorType() throws SQLException {
        SensorTypeRepository repository = new SensorTypeRepository();
        SensorType model = new SensorType(
            0L, "TestSensor_" + UUID.randomUUID().toString(), "Test", "units", "numeric",
            new BigDecimal("-100.00"), new BigDecimal("1000.00"), "Test sensor type description", LocalDateTime.MIN
        );
        long id = repository.insert(model);
        return id;
    }

    public static final long insertMaintenanceType() throws SQLException {
        MaintenanceTypeRepository repository = new MaintenanceTypeRepository();
        MaintenanceType model = new MaintenanceType(
            0L, "TestMaint_" + UUID.randomUUID().toString(), "Preventive",
            10000, 12, new BigDecimal("250.00"), "Test maintenance type description", LocalDateTime.MIN
        );
        long id = repository.insert(model);
        return id;
    }

    public static final long insertFleet(long organizationId) throws SQLException {
        FleetRepository repository = new FleetRepository();
        Fleet model = new Fleet(
            0L, organizationId, "Test Fleet", "TEST_" + UUID.randomUUID().toString(), "Delivery",
            "Test fleet description", "Test Manager", "manager@example.com", "+1-555-0200",
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );
        long id = repository.insert(model);
        return id;
    }

    public static final long insertVehicleModel(long vehicleMakeId) throws SQLException {
        VehicleModelRepository repository = new VehicleModelRepository();
        VehicleModel model = new VehicleModel(
            0L, vehicleMakeId, "TestModel_" + UUID.randomUUID().toString(), 2025, "Sedan",
            "Gasoline", new BigDecimal("2.00"), "Automatic", "FWD", 5,
            new BigDecimal("0.50"), new BigDecimal("1500.00"), LocalDateTime.MIN
        );
        long id = repository.insert(model);
        return id;
    }

    public static final long insertDriver(long organizationId) throws SQLException {
        DriverRepository repository = new DriverRepository();
        String uniqueId = UUID.randomUUID().toString();
        Driver model = new Driver(
            0L, organizationId, "DRV_" + uniqueId, "Test", "Driver",
            LocalDate.of(1990, 5, 15), "DL_" + uniqueId.substring(0, 8), "Class C", "US",
            LocalDate.of(2028, 12, 31), "+1-555-0300", "driver_" + uniqueId + "@example.com",
            "456 Driver Lane", "Apt 1A", "DriverCity", "DriverState", "20001",
            LocalDate.of(2020, 1, 15), LocalDate.of(2025, 6, 30),
            true, "Test driver", LocalDateTime.MIN, LocalDateTime.MIN
        );
        long id = repository.insert(model);
        return id;
    }

    public static final long insertGeofence(long organizationId) throws SQLException {
        GeofenceRepository repository = new GeofenceRepository();
        Geofence model = new Geofence(
            0L, organizationId, "TestGeo_" + UUID.randomUUID().toString(), "circle",
            new BigDecimal("40.71278000"), new BigDecimal("-74.00594000"), new BigDecimal("500.00"),
            "40.7128,-74.0060;40.7138,-74.0050;40.7118,-74.0070", "Test geofence zone",
            true, LocalDateTime.MIN, LocalDateTime.MIN
        );
        long id = repository.insert(model);
        return id;
    }

    public static final long insertAlertRule(long organizationId) throws SQLException {
        AlertRuleRepository repository = new AlertRuleRepository();
        AlertRule model = new AlertRule(
            0L, organizationId, "TestRule_" + UUID.randomUUID().toString(), "threshold", "safety",
            "speed > 120", new BigDecimal("120.00"), "high",
            "Test alert rule for speed monitoring", true, LocalDateTime.MIN, LocalDateTime.MIN
        );
        long id = repository.insert(model);
        return id;
    }

    public static final long insertSystemUser(long organizationId) throws SQLException {
        SystemUserRepository repository = new SystemUserRepository();
        String uniqueUsername = "test_" + UUID.randomUUID().toString();
        SystemUser model = new SystemUser(
            0L, organizationId, uniqueUsername, uniqueUsername + "@example.com", "hashedpass123",
            "Test", "User", "admin", "+1-555-0400",
            true, LocalDateTime.of(2025, 1, 15, 10, 30, 0), 0, LocalDateTime.of(2025, 2, 1, 0, 0, 0), LocalDateTime.of(2025, 1, 10, 8, 0, 0),
            LocalDateTime.MIN, LocalDateTime.MIN
        );
        long id = repository.insert(model);
        return id;
    }

    public static final long insertVehicle(long fleetId, long vehicleModelId) throws SQLException {
        VehicleRepository repository = new VehicleRepository();
        String uniqueId = UUID.randomUUID().toString().replace("-", "");
        Vehicle model = new Vehicle(
            0L, fleetId, vehicleModelId, uniqueId.substring(0, 17), "TST-" + uniqueId.substring(0, 8),
            "REG-" + uniqueId.substring(0, 6), "US", LocalDate.of(2027, 12, 31), LocalDate.of(2024, 6, 15),
            new BigDecimal("35000.00"), new BigDecimal("0.00"), new BigDecimal("0.00"), new BigDecimal("65.00"), new BigDecimal("75.00"), "White",
            "active", true, LocalDate.of(2026, 12, 31), "End of service life", "Test vehicle",
            LocalDateTime.MIN, LocalDateTime.MIN
        );
        long id = repository.insert(model);
        return id;
    }

    public static final long insertTrip(long vehicleId, long driverId) throws SQLException {
        TripRepository repository = new TripRepository();
        Trip model = new Trip(
            0L, vehicleId, driverId, LocalDateTime.now(), LocalDateTime.now(),
            new BigDecimal("40.71278000"), new BigDecimal("-74.00594000"), new BigDecimal("40.73061000"), new BigDecimal("-73.93524000"),
            new BigDecimal("15000.00"), new BigDecimal("15045.50"), new BigDecimal("45.50"), 55, new BigDecimal("49.60"), new BigDecimal("88.50"),
            8, new BigDecimal("4.20"), new BigDecimal("12.50"), "Delivery", "in_progress",
            LocalDateTime.MIN, LocalDateTime.MIN
        );
        long id = repository.insert(model);
        return id;
    }

    public static final long insertVehicleSensor(long vehicleId, long sensorTypeId) throws SQLException {
        VehicleSensorRepository repository = new VehicleSensorRepository();
        VehicleSensor model = new VehicleSensor(
            0L, vehicleId, sensorTypeId, "SN_" + UUID.randomUUID().toString().substring(0, 8), "TestManufacturer",
            "TestModel", LocalDate.of(2024, 1, 15), LocalDate.of(2024, 6, 15), LocalDate.of(2025, 6, 15), new BigDecimal("100.00"),
            true, LocalDate.of(2025, 12, 31), "Test vehicle sensor",
            LocalDateTime.MIN, LocalDateTime.MIN
        );
        long id = repository.insert(model);
        return id;
    }

    // Delete methods

    public static final boolean deleteOrganization(long id) throws SQLException {
        OrganizationRepository repository = new OrganizationRepository();
        boolean deleted = repository.deleteById(id);
        return deleted;
    }

    public static final boolean deleteVehicleMake(long id) throws SQLException {
        VehicleMakeRepository repository = new VehicleMakeRepository();
        boolean deleted = repository.deleteById(id);
        return deleted;
    }

    public static final boolean deleteSensorType(long id) throws SQLException {
        SensorTypeRepository repository = new SensorTypeRepository();
        boolean deleted = repository.deleteById(id);
        return deleted;
    }

    public static final boolean deleteMaintenanceType(long id) throws SQLException {
        MaintenanceTypeRepository repository = new MaintenanceTypeRepository();
        boolean deleted = repository.deleteById(id);
        return deleted;
    }

    public static final boolean deleteVehicleModel(long id) throws SQLException {
        VehicleModelRepository repository = new VehicleModelRepository();
        boolean deleted = repository.deleteById(id);
        return deleted;
    }
}
