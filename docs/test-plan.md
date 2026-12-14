# Test Plan: EasyShop clothing store

Team: Ermiyas Hailemichael and Asma Begum. 
Date: 12/12/2026.

## Application
A clothing store with a Java 17 and Spring Boot 2.7.3 REST API, a MySQL database, JWT login and an HTML/JavaScript front end.

## Test objectives
- Confirm that customers can register, log in, find products, manage a cart and check out.
- Find and fix defects, then retest.
- Measure code coverage of the tested code.

## Scope
In scope: registration, login, product search and price filter, shopping cart, checkout.
Out of scope: admin category and product management, profile editing, performance and load testing, browsers other than Chrome.

## Test environment and tools
macOS, Java 17.0.17, MySQL 9.5.0, Chrome, curl, JUnit 5, Mockito, JaCoCo 0.8.12, SpotBugs.

## Test approach
| Type | Method | Owner |
|---|---|---|
| Manual static review | ShoppingCartController / AuthenticationController | Ermi / Asma |
| Automated static analysis | SpotBugs | Both |
| Black-box | State transition, boundary values / decision table, equivalence partitioning | Ermi / Asma |
| White-box | Statement, branch and loop tests for checkout and cart / registration and product lookup | Ermi / Asma |

## Risks
| Risk | Mitigation |
|---|---|
| Short schedule | Test cart and account features first |
| Local database differs from the repo script | Check table structure with DESCRIBE |
| Older libraries fail on newer Java | Run tests with Java 17 |
| Partner work conflicts when merging | Separate branches and separate files |

## Entry criteria
The app builds and runs, the database is set up and test accounts work.

## Exit criteria
All planned test cases have been run, critical and major defects are fixed and retested, and the coverage report is generated.

## Test deliverables
Test plan, static review and analysis results, black-box test cases, automated tests, coverage report, defect reports, AI prompt log, slides and video.