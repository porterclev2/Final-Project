# Architecture

## Overview
The application is one `ObdApp` class that runs the menu, keeps all state in static fields and calls `BleObdReader` for everything that touches the adapter. `Session` and `Reading` hold recorded data.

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
