# Development Log (`DEVLOG.md`)

> This is a starter template. Record your own real, dated entries here as you study, modify, test, and push updates to GitHub. Do not fabricate past dates or entries.

## Template Entry Format

```markdown
### YYYY-MM-DD
- **What I did:** Briefly describe the change or practice exercise you worked on.
- **Problem hit:** Describe one issue, test failure, or confusion you ran into.
- **Decision made:** Explain how you resolved it or why you chose a particular design.
```

## Entries

### 2026-12-27
- **What I did:** Updated `AI_USAGE.md` with the initial commit hash (`a4179c9`) and pushed the change (`dda8b82`) to GitHub.
- **Problem hit:** Got `fatal: not a git repository` because the IntelliJ terminal was open in the unzipped Desktop copy instead of the Git repository folder.
- **Decision made:** Copied the edited `AI_USAGE.md` into `C:\Users\Lenovo\.gemini\antigravity\scratch\parking-management-api` and decided to work only in that folder from now on.

### 2026-12-28
- **What I did:** Added 4 boundary unit tests (`1`, `3`, `5`, `10` hours) to `TieredHourlyPricingTest` and pushed commit `75bcc7b`.
- **Problem hit:** Opened `TieredHourlyPricing.java` instead of `TieredHourlyPricingTest.java` at first and accidentally added a breakpoint in the margin.
- **Decision made:** Switched to the test class inside `src/test`, verified the tests pass in IntelliJ, and committed from IntelliJ's Commit tab.

### 2026-12-30
- **What I did:** Added an optional `?electric=true/false` filter to `GET /vehicles` using Java Streams and created `VehicleServiceTest` with 3 Mockito unit tests.
- **Problem hit:** Initially created `VehicleServiceTest` in `src/main` instead of `src/test`, accidentally dropped a copy inside `ParkingManagementApplicationTests.java`, and replaced two imports in `VehicleController.java`.
- **Decision made:** Restored the imports and `ParkingManagementApplicationTests.java`, moved `VehicleServiceTest` into `src/test/.../service`, and confirmed all 3 Mockito tests pass.
-
### 2026-12-30 (Session 2)
- **What I did:** Updated `README.md` to document `GET /vehicles?electric=true|false` (`0ca029c`), blocked deleting car parks that still have occupied spaces with `CarParkServiceTest` (`80f03fd`), and added `GET /car-parks/{id}/availability` with `CarParkAvailabilityResponse` and a `@WebMvcTest` test (`ed99432`).
- **Problem hit:** Got `compact source file should not have package declaration` in `CarParkService.java` due to an extra closing brace after `deleteById` and accidentally removing `findSpacesByCarParkId`.
- **Decision made:** Replaced `CarParkService.java` cleanly with the missing method and braces restored, verified all tests passed in IntelliJ, and committed each feature separately.
-
### 2027-01-01
- **What I did:** Updated `README.md` to document `GET /car-parks/{id}/availability` and the `409` delete conflict (`451355c`), and began testing endpoints in Swagger UI.
- **Problem hit:** Could not type into the `id` input field for `GET /car-parks/{id}` in Swagger UI at first.
- **Decision made:** Clicked `Try it out` first to unlock the parameters, then executed requests and prepared screenshots for the report appendix.

### 2027-01-02
- **What I did:** Updated the UML class diagrams (`mmd` and `puml`), added `@ApiResponses` to `CarParkController`, added `SpaceControllerTest`, and updated `AI_USAGE.md`.
- **Problem hit:** Needed to keep documentation, Swagger annotations, and diagrams aligned with the newer endpoints and DTO added across earlier commits.
- **Decision made:** Verified all tests pass before committing each change separately, then moved on to exporting the diagram and completing the report appendix.