# PostgreSQL Data Access — Java

A learning-focused project exploring PostgreSQL data access with JDBC, integration testing with JUnit 6, and cross-language symmetry with C#. Uses a multi-table relational schema as the sample domain to exercise real-world patterns: parameterized queries, explicit type mapping, resource lifecycle management, and module-wide test fixtures.

> **Symmetric counterpart**: An identical C# implementation exists with the same architecture, SQL queries (character-identical), and semantics — see [postgres-data-access-csharp](https://github.com/dasTanmoy0096/postgres-data-access-csharp).

## What This Project Covers

- **JDBC fundamentals** — `DataSource`, `Connection`, `PreparedStatement`, `ResultSet`, parameterized queries with explicit `Types` binding, type-safe reading with `getObject(i, Class<T>)`
- **Repository pattern** — 32 repository classes (Insert, FindById, FindAll, Update, Delete) with shared `mapRow` / `bindParameters` helpers
- **Integration testing with JUnit 6** — 225 tests with module-wide lifecycle fixture via ServiceLoader SPI (`TestExecutionListener`), parallel execution with dynamic thread strategy
- **Three-layer architecture** — data → logic → terminal, enforced by Java Platform Module System (JPMS) `exports` directives
- **Virtual Threads** — `Executors.newVirtualThreadPerTaskExecutor()` propagated through per-tier executor classes for async database access
- **Cross-language symmetry** — every class, method, SQL query, and code flow has a 1:1 equivalent in the C# counterpart, demonstrating how the same design translates across Java and C#

## Technology Stack

| Component | Version | Role |
|-----------|---------|------|
| PostgreSQL | 18.x or above | Database engine |
| Java (OpenJDK Temurin) | 25.x or above | Application language and runtime |
| PostgreSQL JDBC | 42.7.x | PostgreSQL JDBC driver |
| JUnit Jupiter | 6.x | Testing framework |
| JUnit Platform Launcher | 6.x | Test discovery and execution (fixture lifecycle) |
| Maven | 3.9.x or above | Build and dependency management |

## Project Setup

### Step 1 — Download Required Software

- [PostgreSQL](https://www.enterprisedb.com/download-postgresql-binaries) — 18.x or above
- [OpenJDK (Temurin)](https://adoptium.net/en-GB/temurin/releases?version=25&os=any&arch=any) — 25.x or above
- [Maven](https://maven.apache.org/download.cgi) — 3.9.x or above

### Step 2 — Configure PATH Environment Variable

- **PostgreSQL**: Add its `bin` folder to your system's `PATH` environment variable.
- **Java**: Add its `bin` folder to your system's `PATH` environment variable.
- **Maven**: Add its `bin` folder to your system's `PATH` environment variable.

### Step 3 — Initialize a Database Cluster

Open a terminal in an empty folder of your choice and run:

```shell
initdb -D . -A scram-sha-256 -W
```

The username defaults to your operating system's current user name. You will be prompted to enter a password — remember both the username and password for later steps.

### Step 4 — Start the Database Server

From the same folder where you initialized the cluster, run:

```shell
postgres -D .
```

This starts the database server on `localhost` at port `5432`.

### Step 5 — Create a Database

```shell
createdb databaseName
```

Replace `databaseName` with your preferred name.

### Step 6 — Load the Schema

From the `SQL` folder within this repository, run:

```shell
psql -d databaseName -U userName -f ./schema.sql
```

Replace `databaseName` and `userName` with the values from the previous steps. Enter the password when prompted.

### Step 7 — Configure Connection Settings

Open `data/src/main/java/data/StaticUtilities.java` and replace the placeholder values in `initializeDataSource()`:

- `"your_database"` → the database name from Step 5
- `"your_username"` → the username from Step 3
- `"your_password"` → the password from Step 3

### Step 8 — Verify the Setup

From the repository root, run the test suite:

```shell
mvn test
```

## Build & Run

From the repository root:

```shell
mvn "-Dmaven.test.skip=true" install
cd terminal
mvn exec:java
```

## Run Tests

From the repository root:

```shell
mvn test
```

## Architecture

Three-layer architecture with strict unidirectional dependency flow, enforced by Java Platform Module System (JPMS):

```
terminal (Console UI) → logic (Business Rules) → data (DB Access)
```

| Layer | Module | Description |
|-------|--------|-------------|
| **data** | `data` | Models (32 records), repositories, SQL queries, DataSource |
| **logic** | `logic` | Business services, validations, workflows |
| **terminal** | `terminal` | Console-based user interface entry point |

Layer constraints:
- **data** and **logic** modules contain zero presentation dependencies (no `System.out`, no `System.in`, no HTTP types)
- Only **terminal** depends on console I/O
- All database access goes through `DataSource` / `PGSimpleDataSource` — no raw connection instantiation
- Module visibility enforced via `module-info.java` `exports` directives — **terminal** exports nothing

## Sample Domain Schema

The project uses a 32-table relational schema as its sample domain, chosen to exercise a wide range of data access patterns: multi-level foreign key chains (5 levels deep), nullable columns, various SQL types (`VARCHAR`, `BIGINT`, `NUMERIC`, `BOOLEAN`, `DATE`, `TIMESTAMP`, `DOUBLE PRECISION`), and identity-generated primary keys.

| Group | Tables |
|-------|--------|
| Organization & Fleet | `organizations`, `fleets` |
| Vehicles | `vehicle_makes`, `vehicle_models`, `vehicles` |
| Drivers | `drivers`, `driver_vehicle_assignments` |
| Sensors & Telemetry | `sensor_types`, `vehicle_sensors`, `telemetry_readings`, `gps_telemetry`, `engine_telemetry`, `fuel_telemetry`, `battery_telemetry` |
| Trips & Events | `trips`, `trip_waypoints`, `geofences`, `geofence_events`, `diagnostic_trouble_codes` |
| Maintenance & Fuel | `maintenance_types`, `maintenance_records`, `fuel_transactions`, `charging_sessions` |
| Alerts & Safety | `alert_rules`, `alerts`, `driver_behavior_events`, `driver_safety_scores` |
| Statistics | `vehicle_daily_statistics`, `fleet_daily_statistics` |
| System & Audit | `system_users`, `user_sessions`, `audit_logs` |

All primary keys use `BIGINT GENERATED ALWAYS AS IDENTITY`. All SQL is ISO/IEC 9075:2023 compliant — no ORM, no vendor extensions.

## Project Structure

```
pom.xml                                    Parent POM (dependency management, modules, artifact output)
.mvn/                                      Maven configuration (parallel threads, wrapper properties)
artifacts/                                 Centralized build output (classes, JARs, test reports)
data/                                      Module: data (exports data.executors, data.models, data.services)
  pom.xml
  src/main/java/
    data/
      models/                              32 model records (1:1 mapping with database tables)
      services/                            DatabaseService, 32 repository classes (CRUD operations)
      executors/                           DataExecutors (Virtual Thread executor — singleton)
      StaticUtilities.java                 DataSource singleton
    module-info.java
  src/test/
    java/data/
      fixtures/                            TestDataFactory, TestDataFixture, TestDataInjector, TestDataLifetime, TestDataLifetimeManager
      services/                            32 repository integration tests
      TestStaticUtilities.java             Test assertion helpers
    resources/
      junit-platform.properties            JUnit parallel execution configuration
      META-INF/services/                   TestExecutionListener SPI registration
logic/                                     Module: logic (exports logic.executors, logic.services)
  pom.xml
  src/main/java/
    logic/
      services/                            Business services (SystemService)
      executors/                           LogicExecutors (propagated VTE reference)
    module-info.java
  src/test/
    java/logic/services/                   SystemServiceTests
    resources/junit-platform.properties
terminal/                                  Module: terminal (exports nothing)
  pom.xml
  src/main/java/
    terminal/
      executors/                           TerminalExecutors (propagated VTE reference)
      App.java                             Console entry point (async main via Virtual Threads)
    module-info.java
  src/test/
    resources/junit-platform.properties
SQL/
  schema.sql                               Full 32-table database schema
```

## Build Configuration

- **Multi-Module Maven**: Parent POM with centralized `dependencyManagement` and three child modules
- **Centralized Artifacts**: Parent POM `<build><directory>` redirects all output to `artifacts/{module}/`
- **Parallel Build**: `.mvn/maven.config` enables multi-core compilation (`--threads=1C`)
- **Parallel Tests**: `junit-platform.properties` per module — concurrent class execution, dynamic thread strategy

## License

This project is for educational and portfolio purposes.
