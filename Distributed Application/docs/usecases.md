# Use Cases

## Actors
| Actor | Type | Description |
|---|---|---|
| Analyst | Primary | Person who watches near-Earth objects, sets up watch rules and decides which objects need follow-up observations. |
| Scheduler | Primary | Timer inside `ingest-service` that polls the feeds every hour. |
| NASA NeoWs | Secondary | NASA's Near Earth Object Web Service (`api.nasa.gov/neo/rest/v1/feed`). Reports asteroid close approaches with size, speed, miss distance and a "potentially hazardous" flag. |
| JPL Fireball API | Secondary | JPL's fireball report service (`ssd-api.jpl.nasa.gov/fireball.api`). Reports bright meteors that entered the atmosphere, with their impact energy. |
| Telescope Fleet | Secondary | Simulated robotic telescopes (`scope-1`, `scope-2`) that take observation tasks from a shared queue. |

## Summary
| ID | Use Case | Primary Actor |
|---|---|---|
| UC-001 | Detect Asteroid Close Approaches | Analyst, Scheduler |
| UC-002 | Detect Fireballs | Analyst, Scheduler |
| UC-003 | Browse Threat Assessments | Analyst |
| UC-004 | Manage Watchlist | Analyst |
| UC-005 | Review Watchlist Alerts | Analyst |
| UC-006 | Schedule Follow-up Observations | Analyst |
| UC-007 | Monitor Telescope Fleet | Analyst |

## Threat Levels
The first rule that applies decides the level.

| Order | Rule | Applies when | Level |
|---|---|---|---|
| 1 | FireballEnergyRule | The object is a fireball | ELEVATED if impact energy is at least 1 kt, otherwise LOW |
| 2 | ImpactCorridorRule | Miss distance is under 1 lunar distance (384,400 km) and diameter is at least 50 m | HIGH |
| 3 | HazardousAsteroidRule | NASA flags the asteroid as potentially hazardous | ELEVATED |
| 4 | CloseApproachRule | Miss distance is under 5 lunar distances (1,922,000 km) | ELEVATED |
| 5 | DistantObjectRule | Miss distance is over 0.05 AU (7,479,894 km) | NONE |
| 6 | DefaultRule | Always | LOW |

---

## UC-001
| Field | Value |
|---|---|
| **Use Case** | Detect Asteroid Close Approaches |
| **Primary Actor** | Analyst, Scheduler |
| **Goal in Context** | The analyst wants every asteroid passing close to Earth in a date range to be found and given a threat level. |
| **Preconditions** | The system is running. In online mode the NASA API key is set (or `DEMO_KEY` is used); in offline mode the recorded responses are used. |
| **Trigger** | The analyst requests a poll for a date range, or the hourly schedule fires for today plus 7 days. |
| **Scenario** | 1. The analyst sends a poll request with a start and end date.<br>2. The system accepts the request and returns a poll id right away.<br>3. The system asks NASA NeoWs for the close approaches in the date range, 7 days at a time.<br>4. NeoWs returns the asteroids with their size, speed, miss distance and hazardous flag.<br>5. The system skips asteroids it has already processed.<br>6. The system applies the threat rules to each new asteroid and stores the level, rule and reason.<br>7. The system announces each assessment, so follow-up tasks (UC-006) and alerts (UC-005) can be created. |
| **Exceptions** | 1a. The end date is before the start date: the system rejects the request with `400 Bad Request`.<br>3a. NeoWs is unavailable or returns an error: the system logs it, skips this feed and still runs the fireball feed. The next poll retries.<br>3b. The hourly call limit is reached: the system uses cached responses or skips the feed until the limit resets. |
| **Priority** | High |
| **Channel to Actor** | REST API (`POST /api/polls`) |
| **Secondary Actor** | NASA NeoWs |
| **Channels to Secondary Actors** | HTTPS (JSON) |

---

## UC-002
| Field | Value |
|---|---|
| **Use Case** | Detect Fireballs |
| **Primary Actor** | Analyst, Scheduler |
| **Goal in Context** | The analyst wants bright meteors that hit the atmosphere in a date range to be recorded and rated by impact energy. |
| **Preconditions** | The system is running. |
| **Trigger** | The same poll as UC-001: the analyst's request or the hourly schedule. |
| **Scenario** | 1. The system asks the JPL Fireball API for fireballs between the start and end dates.<br>2. The API returns a list of field names and rows of values.<br>3. The system turns each row into a fireball with its date, velocity and impact energy.<br>4. The system skips fireballs it has already processed.<br>5. The system rates each new fireball with the fireball energy rule and stores the result.<br>6. The system announces each assessment. Fireballs never get observation tasks, because they have already burned up. |
| **Exceptions** | 1a. The Fireball API is unavailable: the system logs it and still processes the NeoWs feed.<br>3a. A row has no impact energy: the system rates the fireball as LOW. |
| **Priority** | Medium |
| **Channel to Actor** | REST API (`POST /api/polls`) |
| **Secondary Actor** | JPL Fireball API |
| **Channels to Secondary Actors** | HTTPS (JSON) |

---

## UC-003
| Field | Value |
|---|---|
| **Use Case** | Browse Threat Assessments |
| **Primary Actor** | Analyst |
| **Goal in Context** | The analyst wants to see which objects matter most and why. |
| **Preconditions** | At least one poll has finished (UC-001 or UC-002). |
| **Trigger** | The analyst lists objects or opens one object. |
| **Scenario** | 1. The analyst asks for objects, optionally filtered by threat level and kind.<br>2. The system returns the matching objects sorted by approach time, each with its level, rule and reason.<br>3. The analyst opens one object.<br>4. The system returns the object's assessment and its observation tasks with their status. |
| **Exceptions** | 1a. The level or kind is not a known value: the system returns `400 Bad Request`.<br>3a. The object id is unknown: the system returns `404 Not Found`. |
| **Priority** | High |
| **Channel to Actor** | REST API (`GET /api/objects`, `GET /api/objects/{id}`) |

---

## UC-004
| Field | Value |
|---|---|
| **Use Case** | Manage Watchlist |
| **Primary Actor** | Analyst |
| **Goal in Context** | The analyst wants to be told about the kinds of objects they care about without checking every poll. |
| **Preconditions** | The system is running. |
| **Trigger** | The analyst creates, lists or deletes a watch rule. |
| **Scenario** | 1. The analyst sends a new rule with an owner, a minimum threat level, and optionally a kind and a maximum miss distance.<br>2. The system validates and saves the rule and returns it with its id.<br>3. The analyst lists the rules.<br>4. The analyst deletes a rule by id, and the system confirms. |
| **Exceptions** | 1a. The owner is blank, or the level or kind is unknown: the system returns `400 Bad Request` and saves nothing.<br>4a. The rule id is unknown: the system returns `404 Not Found`. |
| **Priority** | Medium |
| **Channel to Actor** | REST API (`/api/watchlist`) |

---

## UC-005
| Field | Value |
|---|---|
| **Use Case** | Review Watchlist Alerts |
| **Primary Actor** | Analyst |
| **Goal in Context** | The analyst wants to see which new objects matched their watch rules. |
| **Preconditions** | At least one watch rule exists (UC-004). |
| **Trigger** | A new assessment arrives; later the analyst lists the alerts. |
| **Scenario** | 1. A new assessment arrives (UC-001 or UC-002).<br>2. The system checks the object against every watch rule: its level is at least the rule's minimum, its kind matches if the rule has one, and its miss distance is within the rule's maximum if the rule has one.<br>3. For each matching rule, the system creates an alert with the owner, object and level.<br>4. The analyst asks for alerts.<br>5. The system returns the alerts, newest first. |
| **Exceptions** | 2a. No rule matches: no alert is created.<br>3a. An alert for the same rule and object already exists: no new alert is created. |
| **Priority** | Medium |
| **Channel to Actor** | REST API (`GET /api/alerts`) |

---

## UC-006
| Field | Value |
|---|---|
| **Use Case** | Schedule Follow-up Observations |
| **Primary Actor** | Analyst |
| **Goal in Context** | Risky asteroids should be observed again by the telescope fleet to refine their orbit, and the analyst can ask for more observations. |
| **Preconditions** | The object has been assessed. At least one telescope is running. |
| **Trigger** | An ELEVATED or HIGH asteroid is assessed, or the analyst requests an observation of an object. |
| **Scenario** | 1. An asteroid is assessed as HIGH or ELEVATED, or the analyst requests an observation and receives `202 Accepted`.<br>2. The system plans the observations: three high-priority tasks of 5 exposures for HIGH, and one task of 3 exposures for ELEVATED or a manual request.<br>3. The system stores each task as QUEUED and puts it on the telescope queue with its priority.<br>4. A free telescope takes the highest-priority task, and the task becomes IN_PROGRESS.<br>5. The telescope slews to the target, takes the exposures one by one, and parks.<br>6. The telescope reports the result, and the task becomes COMPLETED. |
| **Exceptions** | 1a. The object already has planned tasks from an earlier assessment: no new tasks are planned.<br>1b. The analyst requests an observation of an unknown object: the system returns `404 Not Found`.<br>5a. The telescope faults during an exposure: it reports FAULT, parks after it recovers, and puts the task back on the queue for any telescope.<br>5b. The telescope process stops mid-task: RabbitMQ redelivers the unacknowledged task to another telescope.<br>5c. The task faults again after it was redelivered: the telescope reports it as failed, and the task becomes FAILED instead of being queued again. |
| **Priority** | High |
| **Channel to Actor** | REST API (`POST /api/objects/{id}/observations`) |
| **Secondary Actor** | Telescope Fleet |
| **Channels to Secondary Actors** | RabbitMQ (AMQP) |

---

## UC-007
| Field | Value |
|---|---|
| **Use Case** | Monitor Telescope Fleet |
| **Primary Actor** | Analyst |
| **Goal in Context** | The analyst wants to know what every telescope is doing and how the observation tasks are progressing. |
| **Preconditions** | The telescopes have started. |
| **Trigger** | The analyst lists telescopes or tasks. |
| **Scenario** | 1. Each telescope reports PARKED when it starts, then its mode and current task every time its mode changes.<br>2. The analyst asks for the telescopes.<br>3. The system returns each telescope's mode, current task and last update time.<br>4. The analyst asks for tasks, optionally filtered by status.<br>5. The system returns the matching tasks with their target, telescope and status. |
| **Exceptions** | 1a. A telescope's start-up report was lost: it is not listed until its mode next changes.<br>4a. The status is not a known value: the system returns `400 Bad Request`. |
| **Priority** | Medium |
| **Channel to Actor** | REST API (`GET /api/telescopes`, `GET /api/tasks`) |
| **Secondary Actor** | Telescope Fleet |
| **Channels to Secondary Actors** | RabbitMQ (AMQP) |
