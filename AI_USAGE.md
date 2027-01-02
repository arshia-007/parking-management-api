# AI Usage Declaration

This file records generative AI assistance accurately in line with Section 8 of the 5COSC019W coursework specification. Update this table with any further prompts, reviews, edits, and actual Git commit hashes as you work on the project.

| Date | Tool and version | Purpose | Prompt (summary) | What was generated | What you changed and why | Commit hash |
| --- | --- | --- | --- | --- | --- | --- |
| 2026-12-23 | Antigravity (Gemini) | Practice project scaffolding, implementation, tests, and documentation | Build a clean Spring Boot practice project for Domain 7 (Parking Management), Variant A (Tiered hourly charging), student ID `w2122517`, following the module requirements | Fresh Maven project, model hierarchy, generic repository interface + in-memory stores, `PricingRule` interface and implementations, services, controllers with Swagger annotations, JUnit/Mockito/`@WebMvcTest` tests, README, diagrams, and outline | Ran `.\mvnw.cmd test` locally to confirm the build passes, checked `.gitignore` excludes `target/`, initialized Git, and pushed the baseline to GitHub | `a4179c9` |
| 2026-12-28 | Antigravity (Gemini) | Test guidance | Asked how to add boundary unit tests for `TieredHourlyPricing` | 4 boundary `@Test` methods (`1`, `3`, `5`, `10` hours) | Pasted into `TieredHourlyPricingTest` (after fixing wrong file), ran in IntelliJ, committed | `75bcc7b` |
| 2026-12-30 | Antigravity (Gemini) | Feature & test guidance | Asked for small code improvements (`?electric=` filter, car park delete guard, availability endpoint) | Code snippets and Mockito/`@WebMvcTest` test templates | Implemented edits in IntelliJ, fixed imports/braces/`src/test` placement, verified tests pass, committed | `0e1f04d`, `80f03fd`, `ed99432` |
| 2027-01-01 | Antigravity (Gemini) | Documentation & Swagger guidance | Asked how to update `README.md` and use Swagger UI `Try it out` | README table updates and endpoint test walkthrough | Updated `README.md`, committed, and started testing endpoints in Swagger UI | `451355c` |

> **Academic Integrity Reminder:** If you submit any work for assessment, keep this declaration accurate and honest. Undeclared AI use is treated as academic misconduct under University of Westminster regulations.
