# Architecture

## Overview
`ConsoleApp` builds an `ObdAnalyticsFacade` and a `Menu` of `MenuCommand` objects, one per option. Each command calls the facade, which is the single entry point to the subsystems:

| Pattern | Classes | Role |
|---|---|---|
| Factory | `ConnectionFactory` | Creates a `BleObdConnection` or `SimulatedObdConnection` behind `ObdConnection` |
| Adapter | `Elm327Adapter` / `VehicleDataSource` | Turns ELM327 text replies into sensor values and trouble codes |
| Observer | `LiveMonitor` / `ReadingListener` | Polls the car once per second and notifies the dashboard and `SessionRecorder` |
| Singleton | `SessionRepository` | Keeps every session and saves it through `CsvSessionFile` |
| Strategy | `SummaryStatistic` | One class per trip statistic, run by `TripSummary` |
| Facade | `ObdAnalyticsFacade` | One entry point for connecting, monitoring, recording, storage, summary and codes |
| Command | `MenuCommand` | One class per menu option, run by `Menu` |

`Session`, `Reading`, `SensorType` and `TroubleCode` hold the data.

## Layers
![Layer diagram](diagrams/layers.svg)

## Class Diagram
![Class diagram](diagrams/class.svg)

## Sequence Diagrams

### UC-001 Connect to OBD-II Adapter
![UC-001 sequence diagram](diagrams/uc001-connect.svg)

### UC-002 Record Live Sensor Data
![UC-002 sequence diagram](diagrams/uc002-record.svg)

### UC-003 View Live Dashboard
![UC-003 sequence diagram](diagrams/uc003-dashboard.svg)

### UC-004 Import OBD-II Log File
![UC-004 sequence diagram](diagrams/uc004-import.svg)

### UC-005 View Sensor History Chart
![UC-005 sequence diagram](diagrams/uc005-chart.svg)

### UC-006 View Trip Summary
![UC-006 sequence diagram](diagrams/uc006-summary.svg)

### UC-007 Read Diagnostic Trouble Codes
![UC-007 sequence diagram](diagrams/uc007-codes.svg)
