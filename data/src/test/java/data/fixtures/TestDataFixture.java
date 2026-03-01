package data.fixtures;

import java.sql.SQLException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import data.executors.DataExecutors;

public final class TestDataFixture implements TestDataLifetime {
    public TestDataFixture() {
    }

    private long organizationId;
    private long vehicleMakeId;
    private long sensorTypeId;
    private long maintenanceTypeId;
    private long fleetId;
    private long vehicleModelId;
    private long driverId;
    private long geofenceId;
    private long alertRuleId;
    private long systemUserId;
    private long vehicleId;
    private long tripId;
    private long vehicleSensorId;

    public final void open() throws InterruptedException, ExecutionException {
        Future<Long> organizationTask = DataExecutors.getVirtualThreadExecutor().submit(() -> TestDataFactory.insertOrganization());
        Future<Long> vehicleMakeTask = DataExecutors.getVirtualThreadExecutor().submit(() -> TestDataFactory.insertVehicleMake());
        Future<Long> sensorTypeTask = DataExecutors.getVirtualThreadExecutor().submit(() -> TestDataFactory.insertSensorType());
        Future<Long> maintenanceTypeTask = DataExecutors.getVirtualThreadExecutor().submit(() -> TestDataFactory.insertMaintenanceType());

        vehicleMakeId = vehicleMakeTask.get();
        Future<Long> vehicleModelTask = DataExecutors.getVirtualThreadExecutor().submit(() -> TestDataFactory.insertVehicleModel(vehicleMakeId));

        organizationId = organizationTask.get();
        Future<Long> fleetTask = DataExecutors.getVirtualThreadExecutor().submit(() -> TestDataFactory.insertFleet(organizationId));
        Future<Long> driverTask = DataExecutors.getVirtualThreadExecutor().submit(() -> TestDataFactory.insertDriver(organizationId));
        Future<Long> geofenceTask = DataExecutors.getVirtualThreadExecutor().submit(() -> TestDataFactory.insertGeofence(organizationId));
        Future<Long> alertRuleTask = DataExecutors.getVirtualThreadExecutor().submit(() -> TestDataFactory.insertAlertRule(organizationId));
        Future<Long> systemUserTask = DataExecutors.getVirtualThreadExecutor().submit(() -> TestDataFactory.insertSystemUser(organizationId));

        vehicleModelId = vehicleModelTask.get();
        fleetId = fleetTask.get();
        Future<Long> vehicleTask = DataExecutors.getVirtualThreadExecutor().submit(() -> TestDataFactory.insertVehicle(fleetId, vehicleModelId));

        sensorTypeId = sensorTypeTask.get();
        driverId = driverTask.get();

        vehicleId = vehicleTask.get();
        Future<Long> tripTask = DataExecutors.getVirtualThreadExecutor().submit(() -> TestDataFactory.insertTrip(vehicleId, driverId));
        Future<Long> vehicleSensorTask = DataExecutors.getVirtualThreadExecutor().submit(() -> TestDataFactory.insertVehicleSensor(vehicleId, sensorTypeId));

        maintenanceTypeId = maintenanceTypeTask.get();
        geofenceId = geofenceTask.get();
        alertRuleId = alertRuleTask.get();
        systemUserId = systemUserTask.get();
        tripId = tripTask.get();
        vehicleSensorId = vehicleSensorTask.get();
    }

    public final void close() throws InterruptedException, ExecutionException, SQLException {
        TestDataFactory.deleteOrganization(organizationId);

        Future sensorTypeDelTask = DataExecutors.getVirtualThreadExecutor().submit(() -> TestDataFactory.deleteSensorType(sensorTypeId));
        Future maintenanceTypeDelTask = DataExecutors.getVirtualThreadExecutor().submit(() -> TestDataFactory.deleteMaintenanceType(maintenanceTypeId));

        TestDataFactory.deleteVehicleModel(vehicleModelId);

        Future vehicleMakeDelTask = DataExecutors.getVirtualThreadExecutor().submit(() -> TestDataFactory.deleteVehicleMake(vehicleMakeId));

        sensorTypeDelTask.get();
        maintenanceTypeDelTask.get();

        vehicleMakeDelTask.get();
    }

    public final long getOrganizationId() {
        return organizationId;
    }

    public final long getVehicleMakeId() {
        return vehicleMakeId;
    }

    public final long getSensorTypeId() {
        return sensorTypeId;
    }

    public final long getMaintenanceTypeId() {
        return maintenanceTypeId;
    }

    public final long getFleetId() {
        return fleetId;
    }

    public final long getVehicleModelId() {
        return vehicleModelId;
    }

    public final long getDriverId() {
        return driverId;
    }

    public final long getGeofenceId() {
        return geofenceId;
    }

    public final long getAlertRuleId() {
        return alertRuleId;
    }

    public final long getSystemUserId() {
        return systemUserId;
    }

    public final long getVehicleId() {
        return vehicleId;
    }

    public final long getTripId() {
        return tripId;
    }

    public final long getVehicleSensorId() {
        return vehicleSensorId;
    }
}
