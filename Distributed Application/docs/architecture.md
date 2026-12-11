# Architecture

## Overview
NEO Tracker watches near-Earth objects. It polls NASA NeoWs for asteroid close approaches and the JPL Fireball API for meteors, gives each object a threat level, alerts analysts whose watch rules match, and sends risky asteroids to a fleet of simulated robotic telescopes for follow-up observations.

It runs as five Spring Boot services plus a second telescope node. The services talk only through RabbitMQ and one REST API (`watch-api`):

| Service | Port | Responsibility | Owns |
|---|---|---|---|
| `watch-api` | 8080 | The REST API the analyst uses. Turns requests into events and answers queries from its own read model. | Object, task and telescope views; watch rules; alerts (watch DB) |
| `ingest-service` | 8081 | Polls NASA NeoWs and the JPL Fireball API, turns their JSON into `ObjectDetected` events, and skips objects it has already seen. | Seen object ids (memory); response cache (memory) |
| `assessment-service` | 8082 | Gives each detected object a threat level using the rule chain. | Assessments (assessment DB) |
| `tasking-service` | 8083 | Plans follow-up observations, queues them for the telescopes, and tracks each task's status. | Observation tasks (tasking DB) |
| `telescope-node` | 8084, 8085 | One simulated robotic telescope per instance (`scope-1`, `scope-2`). Takes one task at a time from the shared queue and reports its progress. | Its own mount position and mode (memory) |
| `common` | (library) | Event records, routing keys, `EventPublisher` and the `EventHandler` base class shared by every service. | Nothing at runtime |

### Why this architecture
- **The work is naturally asynchronous.** Polling NASA takes seconds and an observation takes minutes, so the REST API accepts the request (`202 Accepted`) and the work continues through events. The analyst never waits on NASA or a telescope.
- **Telescopes are a pool of workers.** Every node consumes the same `telescope.tasks` queue with a prefetch of 1, so tasks are spread across free telescopes (competing consumers). Adding a telescope is just another container. An unacknowledged task is redelivered if its node stops, so no task is lost (NFR-07).
- **Services fail independently.** Each service has its own database, and `watch-api` keeps a read model built from events. Queries still work while `tasking-service` or `assessment-service` is down, and their events wait in the queues until they come back.
- **One event, many listeners.** `ObjectAssessed` goes to both `tasking-service` and `watch-api` without the assessment service knowing either exists. A new consumer, such as an email notifier, only needs a new queue bound to the exchange.
- **RabbitMQ rather than Kafka.** The app needs a priority work queue with per-message acknowledgement and dead-lettering. It doesn't need to replay history, so RabbitMQ is the simpler fit.

## Data Responsibilities
| Data | Written by | Read by | How others learn about it |
|---|---|---|---|
| Raw NASA responses | `ingest-service` (cache) | `ingest-service` | Never shared; turned into `ObjectDetected` |
| Assessment (level, rule, reason) | `assessment-service` | `assessment-service` | `ObjectAssessed` event |
| Observation task and its status | `tasking-service` | `tasking-service` | `TaskStatusChanged` event |
| Telescope mode | `telescope-node` | `telescope-node` | `TelescopeStatusChanged` event |
| Object, task and telescope views | `watch-api` | `watch-api` | Built only from the three events above |
| Watch rules and alerts | `watch-api` | `watch-api` | Not shared |

## REST API (`watch-api`)
| Method and path | Use case | Request | Response |
|---|---|---|---|
| `POST /api/polls` | UC-001, UC-002 | `{"from": "2026-12-10", "to": "2026-12-17"}` | `202` `{"pollId": "..."}`; `400` if `to` is before `from` |
| `GET /api/objects?level=&kind=` | UC-003 | Optional `level` (NONE, LOW, ELEVATED, HIGH) and `kind` (ASTEROID, FIREBALL) | `200` list of objects; `400` for an unknown value |
| `GET /api/objects/{id}` | UC-003 | | `200` `{"object": {...}, "tasks": [...]}`; `404` if unknown |
| `POST /api/objects/{id}/observations` | UC-006 | | `202` `{"objectId": "...", "status": "REQUESTED"}`; `404` if unknown |
| `GET /api/watchlist` | UC-004 | | `200` list of rules |
| `POST /api/watchlist` | UC-004 | `{"owner": "Jade", "minLevel": "ELEVATED", "kind": "ASTEROID", "maxMissDistanceKm": 2000000}` | `201` rule with id; `400` if invalid |
| `DELETE /api/watchlist/{id}` | UC-004 | | `204`; `404` if unknown |
| `GET /api/alerts` | UC-005 | | `200` list of alerts, newest first |
| `GET /api/telescopes` | UC-007 | | `200` list of telescopes with mode and current task |
| `GET /api/tasks?status=` | UC-007 | Optional `status` (QUEUED, IN_PROGRESS, COMPLETED, FAILED) | `200` list of tasks; `400` for an unknown value |

## Messaging
Events go through the `neo.events` topic exchange. Each consuming service binds its own durable queue, so every service gets its own copy of an event. Telescope tasks go through the `telescope.tasks` work queue, which is shared by all telescopes.

| Routing key | Record | Published by | Consumed by (queue) |
|---|---|---|---|
| `poll.requested` | `PollRequested` | `watch-api` | `ingest-service` (`ingest.poll-requested`) |
| `object.detected` | `ObjectDetected` | `ingest-service` | `assessment-service` (`assessment.object-detected`) |
| `object.assessed` | `ObjectAssessed` | `assessment-service` | `tasking-service` (`tasking.object-assessed`), `watch-api` (`watch.object-assessed`) |
| `observation.requested` | `ObservationRequested` | `watch-api` | `tasking-service` (`tasking.observation-requested`) |
| `observation.started` | `ObservationStarted` | `telescope-node` | `tasking-service` (`tasking.observation-started`) |
| `observation.completed` | `ObservationCompleted` | `telescope-node` | `tasking-service` (`tasking.observation-completed`) |
| `task.status` | `TaskStatusChanged` | `tasking-service` | `watch-api` (`watch.task-status`) |
| `telescope.status` | `TelescopeStatusChanged` | `telescope-node` | `watch-api` (`watch.telescope-status`) |
| (work queue) | `ObservationTask` | `tasking-service` | every `telescope-node` (`telescope.tasks`, `x-max-priority` 10, prefetch 1) |

Reliability rules:
- **At-least-once delivery, idempotent handlers.** Every event has an `eventId`. `EventHandler.onEvent` skips ids it has already processed (NFR-09). The handlers are also idempotent by key: assessments and views are upserts, tasks are planned only once per object, and alerts only once per rule and object.
- **Dead-lettering.** A handler that throws rejects the message without requeueing, and the queue forwards it to `neo.dlx` → `neo.dead-letter` (NFR-08).
- **Telescope tasks are not deduplicated.** A redelivered task must run again on another telescope. A fault on the first attempt requeues the task; a fault on a redelivered task reports `success = false`, and the task becomes FAILED.

## Configuration
| Variable | Service | Default | Meaning |
|---|---|---|---|
| `NASA_API_KEY` | ingest | `DEMO_KEY` | api.nasa.gov key |
| `INGEST_OFFLINE` | ingest | `false` | Serve recorded NASA responses from `src/main/resources/offline` |
| `INGEST_CACHE_TTL` | ingest | `PT10M` | How long a NASA response is reused |
| `INGEST_HOURLY_LIMIT` | ingest | `25` | Most NASA calls per hour (`DEMO_KEY` allows 30) |
| `INGEST_POLL_INTERVAL` | ingest | `PT1H` | Time between scheduled polls |
| `TELESCOPE_ID` | telescope | `scope-1` | Telescope name in status events |
| `TELESCOPE_TIME_SCALE` | telescope | `1.0` | Multiplies every simulated duration; tests and demos use `0.05` |
| `TELESCOPE_FAULT_RATE` | telescope | `0.0` | Chance that one exposure faults |
| `TELESCOPE_RECOVERY_SECONDS` | telescope | `5` | Simulated time to recover from a fault |
| `SPRING_RABBITMQ_HOST` | all | `localhost` | RabbitMQ host |

## Design Patterns
| Pattern | Service | Classes | Role |
|---|---|---|---|
| Template Method | common | `EventHandler<T>` and every `*Handler` | `onEvent` fixes the steps (skip duplicate, `handle`, remember, dead-letter on failure); subclasses only write `handle` |
| Adapter | ingest | `NeoWsFeedAdapter`, `FireballFeedAdapter` / `DetectionFeed` | Turn NASA's two JSON formats into `DetectedObject` |
| Proxy | ingest | `CachingFeedClient` / `FeedClient` | Caches responses and enforces the hourly limit in front of `HttpFeedClient` or `OfflineFeedClient` |
| Chain of Responsibility | assessment | `ThreatRule` and the six rules | The first rule that applies decides the threat level |
| Strategy | tasking | `ObservationPlan`, `PlanSelector` | One class per way of planning observations, picked by threat level |
| Command | telescope | `TelescopeCommand`, `ObservationSequencer` | Slew, expose and park are objects that are run in order and logged |
| State | telescope | `TelescopeState` and its five states | Each mode allows only its own transitions |

The system also uses these distributed patterns: Publish-Subscribe (`neo.events`), Competing Consumers (`telescope.tasks`), Idempotent Consumer (`EventHandler`), Dead Letter Channel (`neo.dlx`), Database per Service, and asynchronous request-reply (`202 Accepted`, then query).

## Services
![Services diagram](diagrams/services.svg)

## Messaging Topology
![Messaging diagram](diagrams/messaging.svg)

## Class Diagrams

### common
![common class diagram](diagrams/class-common.svg)

### ingest-service
![ingest-service class diagram](diagrams/class-ingest.svg)

### assessment-service
![assessment-service class diagram](diagrams/class-assessment.svg)

### tasking-service
![tasking-service class diagram](diagrams/class-tasking.svg)

### telescope-node
![telescope-node class diagram](diagrams/class-telescope.svg)

### watch-api
![watch-api class diagram](diagrams/class-watch.svg)

## Sequence Diagrams

### UC-001 Detect Asteroid Close Approaches
![UC-001 sequence diagram](diagrams/uc001-asteroids.svg)

### UC-002 Detect Fireballs
![UC-002 sequence diagram](diagrams/uc002-fireballs.svg)

### UC-003 Browse Threat Assessments
![UC-003 sequence diagram](diagrams/uc003-browse.svg)

### UC-004 Manage Watchlist
![UC-004 sequence diagram](diagrams/uc004-watchlist.svg)

### UC-005 Review Watchlist Alerts
![UC-005 sequence diagram](diagrams/uc005-alerts.svg)

### UC-006 Schedule Follow-up Observations
![UC-006 sequence diagram](diagrams/uc006-observations.svg)

### UC-007 Monitor Telescope Fleet
![UC-007 sequence diagram](diagrams/uc007-fleet.svg)
