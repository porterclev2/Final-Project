## Description
OBD-II data analytics console application for the Veepeak OBDCheck BLE+ adapter, by Porter Clevidence

## Build and Run
```
mvn package
java -jar target/obd-analytics-1.0-SNAPSHOT.jar
```
Choose `1. Connect` and enter `SIMULATED` to run without a car. To use the real adapter, plug it into the car, turn the ignition on, and run the JAR with Windows Java (Bluetooth does not work inside WSL). Recorded and imported sessions are saved as CSV files in `sessions/`.

| Option | Use case |
| --- | --- |
| 1. Connect | UC-001 Connect to OBD-II Adapter |
| 2. Dashboard | UC-003 View Live Dashboard |
| 3. Start Recording / 4. Stop Recording | UC-002 Record Live Sensor Data |
| 5. Import CSV | UC-004 Import OBD-II Log File |
| 6. Chart | UC-005 View Sensor History Chart |
| 7. Summary | UC-006 View Trip Summary |
| 8. Read Codes | UC-007 Read Diagnostic Trouble Codes |

Imported CSV files need a `timestamp` column (epoch milliseconds) and any of `speed`, `rpm`, `coolant`, `throttle`, `fuel`.

## Run All Tests
```
mvn test
```
or as a single suite
```
mvn test -Dtest=CompleteUnitTest
```

Unit tests are in `src/test/java/app` and `src/test/java/model`. Acceptance tests (one or more per use case) are in `src/test/java/acceptance`. They run the application on the simulated adapter by typing menu choices into it and checking what it prints.

## Checkpoints
`../../temp_monolith` has a folder for each refactoring step. Each one mirrors `src` (`main/java` and `test/java`), so its contents can be copied into `src` and run with `mvn test`.

1. `1-Initial` - one `ObdApp` class runs the menu and every feature; `BleObdReader` talks to the adapter
