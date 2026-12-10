# Requirements

## Functional Requirements
| ID | Requirement | Use Case |
|---|---|---|
| FR-01 | The system shall connect to a Veepeak OBDCheck BLE+ adapter over Bluetooth Low Energy. | UC-001 |
| FR-02 | The system shall show whether it is connected to the adapter. | UC-001 |
| FR-03 | The system shall read speed, RPM, coolant temperature, throttle position and fuel level from the car. | UC-002, UC-003 |
| FR-04 | The system shall record sensor readings with a timestamp into a session. | UC-002 |
| FR-05 | The system shall let the driver start and stop a recording. | UC-002 |
| FR-06 | The system shall show live sensor values with their units. | UC-003 |
| FR-07 | The system shall import OBD-II readings from a CSV file. | UC-004 |
| FR-08 | The system shall list all saved sessions. | UC-005, UC-006 |
| FR-09 | The system shall show a line chart of one sensor's values over time for a session. | UC-005 |
| FR-10 | The system shall calculate trip duration, distance, average speed, max speed, max RPM and max coolant temperature for a session. | UC-006 |
| FR-11 | The system shall read stored diagnostic trouble codes and show their descriptions. | UC-007 |

## Non-Functional Requirements
| ID | Requirement |
|---|---|
| NFR-01 | The system shall be written in Java. |
| NFR-02 | The system shall run as a single desktop application. |
| NFR-03 | The live dashboard shall refresh at least once per second. |
| NFR-04 | The system shall save recorded data if the connection to the adapter drops. |
| NFR-05 | The system shall show an error message instead of crashing when a file or reading is invalid. |
| NFR-06 | Saved sessions shall stay available after the application is closed and reopened. |
| NFR-07 | Every class shall have JUnit 5 unit tests. |
| NFR-08 | The system shall run on Windows 10 or later, or Linux with BlueZ, on a computer with Bluetooth 4.0 or later. |
| NFR-09 | The system shall include a simulated adapter so it can be used and tested without a car. |
