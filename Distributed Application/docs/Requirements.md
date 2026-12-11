# Requirements

## Functional Requirements
| ID | Requirement | Use Case |
|---|---|---|
| FR-01 | The system shall fetch near-Earth asteroid close approaches for a date range from NASA NeoWs. | UC-001 |
| FR-02 | The system shall poll both feeds every hour for today plus 7 days, and when the analyst requests a poll for a date range. | UC-001, UC-002 |
| FR-03 | The system shall fetch fireball (bright meteor) reports for a date range from the JPL Fireball API. | UC-002 |
| FR-04 | The system shall process each object only once, so a repeated poll creates no duplicate assessments, tasks or alerts. | UC-001, UC-002, UC-005, UC-006 |
| FR-05 | The system shall give every detected object a threat level (NONE, LOW, ELEVATED or HIGH) together with the rule that decided it and a reason. | UC-001, UC-002 |
| FR-06 | The system shall list assessed objects, filtered by threat level and kind (asteroid or fireball), sorted by approach time. | UC-003 |
| FR-07 | The system shall show one object's details: its assessment and its observation tasks. | UC-003 |
| FR-08 | The system shall let the analyst create, list and delete watch rules. A rule has an owner, a minimum threat level, and optionally a kind and a maximum miss distance. | UC-004 |
| FR-09 | The system shall create an alert when a newly assessed object matches a watch rule, and list the alerts newest first. | UC-005 |
| FR-10 | The system shall schedule follow-up observations automatically: three tasks for a HIGH asteroid, one for an ELEVATED asteroid, and none for fireballs or LOW and NONE objects. | UC-006 |
| FR-11 | The system shall let the analyst request a follow-up observation of any assessed object. | UC-006 |
| FR-12 | The system shall hand observation tasks to the available telescopes, highest priority first, with each telescope running one task at a time. | UC-006 |
| FR-13 | A telescope shall slew to the target, take the planned exposures and park, and the task's status shall move from QUEUED to IN_PROGRESS to COMPLETED or FAILED. | UC-006 |
| FR-14 | The system shall show each telescope's mode (PARKED, SLEWING, TRACKING, EXPOSING or FAULT) and current task, and list tasks by status. | UC-007 |

## Non-Functional Requirements
| ID | Requirement |
|---|---|
| NFR-01 | The system shall be written in Java 17 with Spring Boot, as one Maven multi-module project. |
| NFR-02 | Each service shall run as its own process and own its own data. No service reads another service's database. |
| NFR-03 | Services shall communicate only through REST and RabbitMQ. |
| NFR-04 | The whole system (RabbitMQ, five services and two telescope nodes) shall start with one `docker compose up`. |
| NFR-05 | The system shall stay within the NASA API rate limit: responses are cached and outgoing calls are capped per hour. The API key comes from the `NASA_API_KEY` environment variable, which defaults to `DEMO_KEY`. |
| NFR-06 | If a NASA API is unavailable, the poll shall log the failed feed and still process the other feed. The next poll retries. |
| NFR-07 | An observation task shall not be lost if a telescope stops mid-task. RabbitMQ redelivers it to another telescope. |
| NFR-08 | A message that can't be processed shall go to a dead-letter queue instead of blocking its queue. |
| NFR-09 | Delivering the same event twice shall not create duplicate records. |
| NFR-10 | The system shall include an offline feed mode that serves recorded NASA responses, so it can be run and tested without internet access. |
| NFR-11 | The telescopes shall be simulated, with a configurable time scale so a demo or test finishes in seconds. |
| NFR-12 | Every REST request shall answer within 1 second. Long work (polling and observing) shall run in the background, and its request shall return `202 Accepted`. |
| NFR-13 | Every class shall have JUnit 5 unit tests, and every use case shall have acceptance tests that run against the running system through the REST API. |
