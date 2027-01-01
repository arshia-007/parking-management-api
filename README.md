# Parking Management API

Spring Boot REST API practice project for **5COSC019W Object Oriented Programming** (University of Westminster).

- **Allocated domain (`w2122517`, last digit `7`):** Domain 7 — Parking Management
- **Allocated variant (`w2122517`, second-to-last digit `1`):** Variant A — Tiered hourly charging
- **Personal extension (F9):** Car park waitlist queue (`WaitlistEntry`) for preferred space types
- **Project basis:** Built from a fresh project directory (does not reuse the `products-api` lab classes)

## Tech Stack

- Java 25
- Spring Boot 4.1.1 (`spring-boot-starter-webmvc`, `spring-boot-starter-webmvc-test`)
- SpringDoc OpenAPI / Swagger UI 3.1.1
- Maven Wrapper (`./mvnw` / `.\mvnw.cmd`)
- In-memory storage (`ConcurrentHashMap` inside each repository implementation)

## How to Run

### Start the API
- **macOS / Linux:**
  ```bash
  ./mvnw spring-boot:run
  ```
- **Windows (PowerShell):**
  ```powershell
  .\mvnw.cmd spring-boot:run
  ```

Once running, open Swagger UI in your browser:
- http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

### Run Tests
- **macOS / Linux:**
  ```bash
  ./mvnw test
  ```
- **Windows (PowerShell):**
  ```powershell
  .\mvnw.cmd test
  ```

## Business Rule Configuration (`src/main/resources/application.properties`)

| Property | Default | Meaning |
| --- | --- | --- |
| `parking.pricing.first-tier-hours` | `2` | Hours `1..2` billed at `100%` of the space's polymorphic hourly rate |
| `parking.pricing.second-tier-hours` | `5` | Hours `3..5` billed at `second-tier-multiplier` |
| `parking.pricing.second-tier-multiplier` | `0.80` | `20%` discount for hours in tier 2 |
| `parking.pricing.third-tier-multiplier` | `0.60` | `40%` discount for hours beyond tier 2 |
| `parking.pricing.minimum-billable-hours` | `1` | Minimum duration charged when ending a session |
| `parking.space.accessible-discount-multiplier` | `0.80` | Documented reference multiplier for accessible bays (`20%` off base rate) |

### Polymorphic Space Rates (`T4`)
- `StandardSpace`: `baseHourlyRate`
- `AccessibleSpace`: `baseHourlyRate * discountMultiplier` (default `0.80`)
- `EvChargingSpace`: `baseHourlyRate + chargingFeePerHour`

Example (6 hours on an `EvChargingSpace` with base rate `£6.50` + charging fee `£1.50` = `£8.00/hr`):
- Tier 1 (hours 1–2): `2 * £8.00 * 1.00 = £16.00`
- Tier 2 (hours 3–5): `3 * £8.00 * 0.80 = £19.20`
- Tier 3 (hour 6): `1 * £8.00 * 0.60 = £4.80`
- **Total charge:** `£40.00` (vs `£48.00` flat base charge)

## REST Endpoints

### Car Parks (`F1`, `F2`, `F5`)
| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/car-parks` | List all car parks (5 seeded at startup) |
| `GET` | `/car-parks/{id}` | Get car park by ID (`404` if missing) |
| `POST` | `/car-parks` | Create car park (`201`) |
| `PUT` | `/car-parks/{id}` | Update car park |
| `DELETE` | `/car-parks/{id}` | Delete car park (`204`; returns `409` if any space is occupied) |
| `GET` | `/car-parks/{id}/spaces` | One-to-many: list spaces belonging to a car park |
| `GET` | `/car-parks/{id}/availability` | Streams summary: total, occupied, and available space counts |

### Spaces (`F1`, `F2`, `F8`)
| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/spaces` | List spaces; optional `?type=STANDARD\|ACCESSIBLE\|EV_CHARGING` and `?available=true\|false` |
| `GET` | `/spaces/{id}` | Get space by ID (`404` if missing) |
| `POST` | `/spaces` | Create space (include `"type": "STANDARD"`, `"ACCESSIBLE"`, or `"EV_CHARGING"`) |
| `PUT` | `/spaces/{id}` | Update space |
| `DELETE` | `/spaces/{id}` | Delete space (`204`) |

### Vehicles (`F1`, `F2`, `F5`)
| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/vehicles` | List all vehicles (5 seeded at startup); optional `?electric=true\|false` filter |
| `GET` | `/vehicles/{id}` | Get vehicle by ID (`404` if missing) |
| `POST` | `/vehicles` | Register vehicle (`409` on duplicate registration plate) |
| `PUT` | `/vehicles/{id}` | Update vehicle |
| `DELETE` | `/vehicles/{id}` | Delete vehicle (`204`) |
| `GET` | `/vehicles/{id}/sessions` | One-to-many: list parking sessions for a vehicle |

### Parking Sessions (`F6`, `F7`, `F8`)
| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/sessions` | List sessions; optional `?active=true\|false` |
| `GET` | `/sessions/summary` | Streams summary: counts, total/average revenue, revenue by space type |
| `GET` | `/sessions/{id}` | Get session by ID (`404` if missing) |
| `POST` | `/sessions/start` | Start session; enforces space not occupied & vehicle has no active session (`409`) |
| `POST` | `/sessions/{id}/end` | End active session, verify `endTime > startTime` (`400`), apply `PricingRule` |
| `DELETE` | `/sessions/{id}` | Delete session (frees space if active) |

### Waitlist — Personal Extension (`F9`)
| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/waitlist` | List waitlist entries; optional `?carParkId=` |
| `GET` | `/waitlist/{id}` | Get waitlist entry by ID (`404` if missing) |
| `POST` | `/waitlist` | Add vehicle to waitlist for a preferred space type (`409` if duplicate active entry) |
| `POST` | `/waitlist/{id}/fulfil` | Allocate an available matching space (`409` if none free or already fulfilled) |
| `DELETE` | `/waitlist/{id}` | Remove waitlist entry (`204`) |

## Sample Request Payloads

Create an EV charging space (`POST /spaces`):
```json
{
  "type": "EV_CHARGING",
  "carParkId": 1,
  "spaceNumber": "M-E03",
  "hourlyRate": 6.00,
  "occupied": false,
  "chargerPowerKw": 22.0,
  "chargingFeePerHour": 2.00
}
```

Start a parking session (`POST /sessions/start`):
```json
{
  "spaceId": 2,
  "vehicleId": 3,
  "startTime": "2026-12-23T12:00:00"
}
```

End a parking session (`POST /sessions/{id}/end`):
```json
{
  "endTime": "2026-12-23T18:00:00"
}
```

Join waitlist (`POST /waitlist`):
```json
{
  "carParkId": 1,
  "vehicleId": 5,
  "preferredSpaceType": "STANDARD"
}
```

## Diagrams & Documentation

- UML Class Diagram (Mermaid): `docs/class-diagram.mmd`
- UML Class Diagram (PlantUML): `docs/class-diagram.puml`
- Report Outline: `REPORT_OUTLINE.md`
- Development Log Template: `DEVLOG.md`
- AI Usage Declaration: `AI_USAGE.md`

## Requirements Coverage Summary

- **F1 / F2:** Full CRUD for `CarPark`, `Space`, and `Vehicle` (plus session/waitlist endpoints).
- **F3:** At least 5 seeded records loaded in every in-memory repository constructor.
- **F4 / T7:** Custom `NotFoundException` (`404`), `BadRequestException` (`400`), `ConflictException` (`409`) handled by `GlobalExceptionHandler`.
- **F5:** One-to-many endpoints `GET /car-parks/{id}/spaces` and `GET /vehicles/{id}/sessions`.
- **F6 / F7:** Start/end session workflow enforcing both business rules and applying Variant A tiered hourly pricing.
- **F8:** Filtered search (`GET /spaces?type=...&available=...`) and Streams summary (`GET /sessions/summary`).
- **F9:** Waitlist extension (`WaitlistEntry`, `WaitlistRepository`, `WaitlistService`, `WaitlistController`, unit tests).
- **T1–T9:** Java 25, Spring Boot 4.1.1, Swagger UI, clean 3-layer packages, encapsulation, abstract hierarchy + polymorphic methods, constructor injection everywhere, generic `CrudStore<T, ID>`, `PricingRule` strategy interface with 2 implementations (`TieredHourlyPricing` active via `@Component`), `@Operation` on all endpoints.
- **T10:** JUnit 5, Mockito unit tests, `@WebMvcTest` controller tests, and `@SpringBootTest` context load test.
- **T11:** README and full class diagrams covering all layers and relationships.
