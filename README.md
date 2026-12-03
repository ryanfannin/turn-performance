# Turn Performance

Spring Boot API that calculates aircraft turn performance (arrival to departure) per airport against an SLA target.

## Quickstart

Requires Java 25. No other setup is needed: the database is in-memory H2 and is loaded on startup.

```bash
./gradlew bootRun      # starts on http://localhost:8080
./gradlew test         # runs the test suite
```

Try it:

```bash
curl "http://localhost:8080/api/airports/slas"
curl "http://localhost:8080/api/airports/performance?from=2026-08-03&to=2026-08-09"
curl "http://localhost:8080/api/airports/LGW/performance?from=2026-08-04&to=2026-08-05"
```

| Endpoint | Description |
|---|---|
| `GET /api/airports/slas` | SLA target (minutes) per airport |
| `GET /api/airports/performance?from&to` | Summary for all airports |
| `GET /api/airports/{code}/performance?from&to` | Aggregates, daily performance and turns for one airport |

`from` and `to` are required ISO dates (`yyyy-MM-dd`, inclusive). A range with no data returns `200` with zeros and empty lists; an unknown airport returns `404`.

## Architecture

```mermaid
flowchart LR
    FE[Front end] -->|HTTP + CORS| C[AirportsController]
    C --> PS[PerformanceService]
    C --> SS[SlaService]
    PS --> TR[TurnEventRepository]
    PS --> SR[SlaDefinitionRepository]
    SS --> SR
    TR --> DB[(In-memory H2)]
    SR --> DB
    J[events.json] -->|TurnEventLoader on startup, de-duplicated| TR
    S[data.sql] -->|SLA seed| DB
```

## How a turn is calculated

```mermaid
flowchart TD
    A[Find aircraftArrival events for airport in date range] --> B[For each arrival, fetch the next 10 events for that flight]
    B --> C[Key on flight number + arrival time, since flight numbers are reused]
    C --> D[Build Turn: arrival to departure minutes, operations from STARTED/COMPLETED pairs]
    D --> E{minutes <= SLA target?}
    E -->|yes| F[metSla = true]
    E -->|no| G[metSla = false]
    F --> H[Aggregate: count, average, compliance %, daily performance]
    G --> H
```

## Notes

- Events come from `src/main/resources/events.json`; the file contains exact duplicate events, which the loader ignores by `eventId`. 
- The SLA target is stored in `src/main/resources/data.sql` and is seeded on startup. I initially converted the data to a SQL file for the H2 database.
After re-reading I realised we were meant to use the data as is. I'm not keen on loading it into a database like this, but I'd built out all the JPA bits already.
In the real world presumably this would be more stream based. Would likely have part of the application listening to events coming in on some queue, then store them to a 
database, likely a DynamoDB or similar as there's no relational data here.
- Allowed CORS origins are configured in `CorsConfig`.
- Flights are determined by the next 10 events after an arrival. This is to counter any flights that landed at midnight, and might have their events spill into the next day. 
It does mean there is a possibility that incomplete flight data could cause some errors here, this would be something I'd improve given more time. Perhaps using a FSM or 
similar to track the state of a flight and only consider it complete when we have a departure event.

Link for talk through: https://cap.so/s/k03hj7mkhwrm8e4 
