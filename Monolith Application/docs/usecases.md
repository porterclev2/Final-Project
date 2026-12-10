# Use Cases

## Actors
| Actor | Type | Description |
|---|---|---|
| Driver | Primary | Person who owns or drives the car and wants to view its sensor data. |
| OBD-II Adapter | Secondary | Veepeak OBDCheck BLE+: an ELM327-compatible Bluetooth Low Energy adapter plugged into the car's OBD-II port that reports sensor values and trouble codes. |
| File System | Secondary | Local storage used to import and export recorded data. |

## Summary
| ID | Use Case | Primary Actor |
|---|---|---|
| UC-001 | Connect to OBD-II Adapter | Driver |
| UC-002 | Record Live Sensor Data | Driver |
| UC-003 | View Live Dashboard | Driver |
| UC-004 | Import OBD-II Log File | Driver |
| UC-005 | View Sensor History Chart | Driver |
| UC-006 | View Trip Summary | Driver |
| UC-007 | Read Diagnostic Trouble Codes | Driver |

---

## UC-001
| Field | Value |
|---|---|
| **Use Case** | Connect to OBD-II Adapter |
| **Primary Actor** | Driver |
| **Goal in Context** | The driver wants the application to talk to the car so data can be read from it. |
| **Preconditions** | The OBD-II adapter is plugged into the car, the car's ignition is on, the computer's Bluetooth is on, and no other app or phone is connected to the adapter. |
| **Trigger** | The driver selects "Connect". |
| **Scenario** | 1. The driver selects "Connect".<br>2. The system scans for nearby Bluetooth Low Energy devices and lists the ones named "VEEPEAK", plus a simulated adapter.<br>3. The driver chooses a device.<br>4. The system connects to the device, subscribes to its notifications and sends an initialization command.<br>5. The adapter responds with its protocol and version.<br>6. The system shows a "Connected" status. |
| **Exceptions** | 2a. No adapter is found: the system shows an error, and the driver checks that the adapter is plugged in, that the ignition is on, and that no phone is connected to it, then tries again.<br>5a. The adapter doesn't respond: the system times out and asks the driver to turn on the ignition and retry. |
| **Priority** | High |
| **Channel to Actor** | Application UI |
| **Secondary Actor** | OBD-II Adapter |
| **Channels to Secondary Actors** | Bluetooth Low Energy |

---

## UC-002
| Field | Value |
|---|---|
| **Use Case** | Record Live Sensor Data |
| **Primary Actor** | Driver |
| **Goal in Context** | The driver wants to save sensor readings from a drive so they can be analyzed later. |
| **Preconditions** | The system is connected to the adapter (UC-001). |
| **Trigger** | The driver selects "Start Recording". |
| **Scenario** | 1. The driver selects "Start Recording".<br>2. The system creates a new session with a start time.<br>3. The system repeatedly requests supported sensor values (speed, RPM, coolant temperature, throttle position, fuel level).<br>4. The system stores each reading with a timestamp in the session.<br>5. The driver selects "Stop Recording".<br>6. The system saves the session and shows how many readings were recorded. |
| **Exceptions** | 3a. A sensor isn't supported by the car: the system skips it and marks it as unavailable.<br>3b. The connection drops: the system saves what it has recorded so far and notifies the driver. |
| **Priority** | High |
| **Channel to Actor** | Application UI |
| **Secondary Actor** | OBD-II Adapter, File System |
| **Channels to Secondary Actors** | Bluetooth Low Energy; local file storage |

---

## UC-003
| Field | Value |
|---|---|
| **Use Case** | View Live Dashboard |
| **Primary Actor** | Driver |
| **Goal in Context** | The driver wants to see the car's current sensor values in real time. |
| **Preconditions** | The system is connected to the adapter (UC-001). |
| **Trigger** | The driver opens the dashboard. |
| **Scenario** | 1. The driver opens the dashboard.<br>2. The system requests the current sensor values from the adapter.<br>3. The system shows each value with its name and unit.<br>4. The system refreshes the values about once a second until the driver closes the dashboard. |
| **Exceptions** | 2a. A reading can't be parsed: the system shows "--" for that sensor and keeps updating the others.<br>2b. The connection drops: the system shows "Disconnected" and stops updating. |
| **Priority** | High |
| **Channel to Actor** | Application UI |
| **Secondary Actor** | OBD-II Adapter |
| **Channels to Secondary Actors** | Bluetooth Low Energy |

---

## UC-004
| Field | Value |
|---|---|
| **Use Case** | Import OBD-II Log File |
| **Primary Actor** | Driver |
| **Goal in Context** | The driver wants to load data recorded earlier, or by another tool, without being connected to the car. |
| **Preconditions** | A log file (CSV) of OBD-II readings exists on the computer. |
| **Trigger** | The driver selects "Import". |
| **Scenario** | 1. The driver selects "Import".<br>2. The system asks for a file.<br>3. The driver chooses a CSV file.<br>4. The system reads the header and maps the columns to known sensors.<br>5. The system parses each row into timestamped readings.<br>6. The system saves the data as a new session and shows it in the session list. |
| **Exceptions** | 4a. The file has no timestamp column: the system rejects the file and tells the driver which column is missing.<br>5a. Some rows are malformed: the system skips them and reports how many were skipped. |
| **Priority** | Medium |
| **Channel to Actor** | Application UI |
| **Secondary Actor** | File System |
| **Channels to Secondary Actors** | Local file storage |

---

## UC-005
| Field | Value |
|---|---|
| **Use Case** | View Sensor History Chart |
| **Primary Actor** | Driver |
| **Goal in Context** | The driver wants to see how a sensor's value changed over a recorded session. |
| **Preconditions** | At least one session exists (UC-002 or UC-004). |
| **Trigger** | The driver opens a session and chooses a sensor. |
| **Scenario** | 1. The driver opens the session list.<br>2. The driver selects a session.<br>3. The system shows the sensors available in that session.<br>4. The driver selects a sensor.<br>5. The system draws a line chart of the sensor's value over time. |
| **Exceptions** | 5a. The sensor has no readings in the session: the system shows a "No data" message. |
| **Priority** | High |
| **Channel to Actor** | Application UI |

---

## UC-006
| Field | Value |
|---|---|
| **Use Case** | View Trip Summary |
| **Primary Actor** | Driver |
| **Goal in Context** | The driver wants quick statistics about a drive without reading the raw data. |
| **Preconditions** | At least one session exists (UC-002 or UC-004). |
| **Trigger** | The driver selects "Summary" on a session. |
| **Scenario** | 1. The driver selects a session.<br>2. The driver selects "Summary".<br>3. The system calculates the duration, distance, average and max speed, max RPM, and max coolant temperature.<br>4. The system shows the statistics in a table. |
| **Exceptions** | 3a. A sensor needed for a statistic is missing: the system shows "N/A" for that statistic. |
| **Priority** | Medium |
| **Channel to Actor** | Application UI |

---

## UC-007
| Field | Value |
|---|---|
| **Use Case** | Read Diagnostic Trouble Codes |
| **Primary Actor** | Driver |
| **Goal in Context** | The driver's check-engine light is on, and they want to know why. |
| **Preconditions** | The system is connected to the adapter (UC-001). |
| **Trigger** | The driver selects "Read Codes". |
| **Scenario** | 1. The driver selects "Read Codes".<br>2. The system asks the adapter for stored trouble codes.<br>3. The adapter returns the codes.<br>4. The system decodes each code (for example, P0301) and looks up its description.<br>5. The system shows a list of codes with their descriptions. |
| **Exceptions** | 3a. No codes are stored: the system shows "No trouble codes found".<br>4a. A code has no known description: the system shows the code with "Unknown code". |
| **Priority** | Low |
| **Channel to Actor** | Application UI |
| **Secondary Actor** | OBD-II Adapter |
| **Channels to Secondary Actors** | Bluetooth Low Energy |
