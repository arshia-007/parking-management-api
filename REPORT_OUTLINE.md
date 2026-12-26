# Report Outline (Write in Your Own Words)

Target length from the specification: **1,000–1,500 words** (excluding code, diagrams, tables, captions, references, and appendices).

Use this outline to study the implementation and draft your own PDF report:

1. **Introduction (~100 words)**
   - Student ID `w2122517` → Domain 7 (`Parking Management`), Variant A (`Tiered hourly charging`).
   - Personal extension (`F9`): Waitlist queue (`WaitlistEntry`) for preferred space types.
   - Insert your own private GitHub repository URL and final commit hash.

2. **OOP Design Rationale (~300 words, LO1–LO2)**
   - **Encapsulation:** Private fields, constructors, getters/setters in `CarPark`, `Space`, `Vehicle`, `ParkingSession`, `WaitlistEntry`; validation in services.
   - **Inheritance:** Abstract `Space` extended by `StandardSpace`, `AccessibleSpace`, and `EvChargingSpace`.
   - **Abstraction:** Abstract `Space` methods (`calculateHourlyRate()`, `getSpaceType()`), generic `CrudStore<T, ID>`, and `PricingRule` strategy interface.
   - **Polymorphism:** `Space.calculateBaseCharge(long)` and `TieredHourlyPricing.calculateCharge(Space, long)` call `space.calculateHourlyRate()` through the parent reference with no `if/else` on subclass type.

3. **Architecture and Spring Design (~250 words, LO2–LO3)**
   - Three-layer separation (`controller`, `service`, `repository`) plus `model`, `dto`, and `exception`.
   - Constructor injection across all controllers, services, and `TieredHourlyPricing` (no field `@Autowired`).
   - Configuration values in `application.properties` injected with `@Value`.
   - `PricingRule` interface: why `TieredHourlyPricing` has `@Component` and `StandardHourlyPricing` does not.
   - `GlobalExceptionHandler` (`@RestControllerAdvice`) mapping domain exceptions to `400`, `404`, and `409` JSON `ErrorResponse` payloads.

4. **Testing (~150 words, LO3–LO4)**
   - Explain what each test class covers (`SpaceHierarchyTest`, `TieredHourlyPricingTest`, `InMemoryRepositoryTest`, `ParkingSessionServiceTest`, `WaitlistServiceTest`, `ParkingSessionControllerTest`, `CarParkControllerTest`, `ParkingManagementApplicationTests`).
   - Include a screenshot of your own `./mvnw test` output.
   - Note what is not tested (e.g., concurrency stress testing, authentication/security, persistent database integration).

5. **Critical Evaluation (~250 words, LO4)**
   - Trade-offs of in-memory `ConcurrentHashMap` storage (fast and simple, but data resets on restart and does not scale across multiple instances).
   - How Spring Data JPA + PostgreSQL, bean validation (`jakarta.validation`), DTO mapping, and authentication could improve maintainability and security.
   - Discuss one alternative design (e.g. decorator pattern vs strategy interface for pricing, or persisting `Space` occupancy strictly via active session query instead of duplicating boolean state).

6. **Sustainability and Ethics (~150 words, LO4)**
   - Data minimisation & privacy: only registration plate, owner name, and session timestamps stored — discuss anonymising/retention limits for UK GDPR.
   - Efficiency: Streams aggregation avoids repeated nested loops; lightweight in-memory design reduces idle footprint.
   - Accessibility: Clear OpenAPI documentation, consistent HTTP error payloads, support for `AccessibleSpace`.

7. **Process and AI Reflection (~150 words, LO4–LO5)**
   - Link to your real `DEVLOG.md` entries and actual Git commits.
   - Honestly reflect on what you learned, checked, modified, or debugged when reviewing AI-generated code.

8. **Appendices (not counted)**
   - Rendered UML class diagram (`docs/class-diagram.mmd` / `docs/class-diagram.puml`).
   - Your own Swagger UI screenshots showing live endpoints (`404`, `409`/`400`, start/end session, summary).
   - Copy of your accurate `AI_USAGE.md` table.
   - Harvard references (Spring Boot, SpringDoc, Java Docs, Gamma et al., etc.).
