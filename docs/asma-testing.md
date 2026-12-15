# Accounts & Products Testing — Asma Begum

## Manual code review
Reviewed AuthenticationController.register and login, RegisterUserDto, MySqlUserDao.create, and ProductsController.getById. Findings are static observations, not runtime results.

- Critical: register trusts the client-supplied role; MySqlUserDao persists it. Assign USER server-side for public registration.
- High: confirmPassword is only checked for nonemptiness by the DTO; register never compares it to password. Reject mismatches before writing data.
- Medium: duplicate username raises BAD_REQUEST inside a broad catch, which replaces it with INTERNAL_SERVER_ERROR. Preserve ResponseStatusException.
- Medium: product lookup similarly converts NOT_FOUND to INTERNAL_SERVER_ERROR.
- Medium: user and profile creation are separate operations; investigate transactional rollback if profile creation fails.
- Positive: DAO uses parameterized SQL and BCrypt password hashing.

## Black-box technique 1: registration decision table
Use a fresh local test database and unique usernames for each case. All unspecified fields are nonempty. Expected behavior is the proposed secure contract; actual outcomes are not executed.

| ID | Username exists | Passwords match | Role | Expected |
|---|---|---|---|---|
| R1 | No | Yes | USER | 201, user and profile created |
| R2 | Yes | Yes | USER | 400, no new account |
| R3 | No | No | USER | 400, no new account |
| R4 | No | Yes | ADMIN | 400/403, no privileged account |

Send POST /register with username, password, confirmPassword and role as JSON. For R2 repeat an existing username. Verify response and database state.

## Black-box technique 2: price equivalence partitioning
Use GET /products with a controlled catalog containing prices 10, 30 and 60. Expected invalid-range behavior is a proposed requirement, not documented API behavior.

| ID | Query | Partition | Expected |
|---|---|---|---|
| P1 | minPrice=20&maxPrice=50 | Valid range | 200, only price 30 |
| P2 | minPrice=70&maxPrice=90 | Valid range without matches | 200, empty list |
| P3 | minPrice=abc | Invalid numeric type | 400 |
| P4 | minPrice=50&maxPrice=20 | Reversed range | Proposed 400; confirm with team |
| P5 | no parameters | Unbounded | 200, all fixture products |

All nine cases: NOT RUN. Record actual status, body and pass/fail after execution.

## Defect reports
### AP-01 — Public registration trusts role (Critical)
Precondition: authorized local test environment, unused username. Submit POST /register with matching nonempty passwords and role ADMIN. Expected: reject privileged role or force USER. Static observation: controller forwards role to User constructor and MySqlUserDao writes role to database. Runtime reproduction pending. Fix: enforce server-side role assignment and add regression tests.

### AP-02 — Password confirmation ignored (High)
Precondition: unused username in local test environment. Submit POST /register with different nonempty password and confirmPassword values and role USER. Expected: 400 and no account/profile. Static observation: DTO checks nonemptiness only; controller never reads confirmPassword. Runtime reproduction pending. Fix: compare values before DAO calls.

## White-box tests
AccountsProductsTest covers successful registration, duplicate username branch and missing product branch. The latter two assert intended HTTP semantics and are expected to fail against the reviewed code. Mockito isolates DAOs; no live database needed. Run `./mvnw -Dtest=AccountsProductsTest test` (or `bash mvnw -Dtest=AccountsProductsTest test`). Actual results pending.

## AI assistance log
Actual user prompt: “do it from here” (following request to complete Accounts & Products testing). AI inspected source, drafted documentation and tests. Human review and execution remain necessary.
Suggested follow-up prompt (not executed): “Review the registration decision table for missing partitions and distinguish static findings from executed evidence.”

## Actual Test Execution Results

Date: December 14, 2026
Environment: Java 17, Maven 3.10.3
Command: mvn -Dtest=AccountsProductsTest test

- Total tests: 3
- Passed: 1
- Failed: 2
- Errors: 0
- Skipped: 0

| Test | Expected | Actual | Result |
|---|---|---|---|
| Successful registration | 201 | 201 | PASS |
| Duplicate username | 400 | 500 | FAIL |
| Missing product | 404 | 500 | FAIL |

Both failures confirm the exception-handling
defects identified during manual code review.

## Defect Fix Verification

Commit: 366c0c5

Changes:
- Reject mismatched registration passwords.
- Reject privileged roles during public registration.
- Return 400 for duplicate usernames.
- Return 404 for missing products.

SpotBugs analysis completed successfully.

## Final Confirmation Testing

All five automated tests passed after defect fixes.
- Tests: 5
- Passed: 5
- Failed: 0
- Errors: 0

All four identified defects were fixed and
verified through automated confirmation testing.

SpotBugs analysis completed successfully.
Manual database-backed black-box execution remains
pending due to local database authentication issues.

## JaCoCo Coverage Results

Tool: JaCoCo 0.8.12

- Overall instruction coverage: 7%
- Overall branch coverage: 6%
- Controller instruction coverage: 16%
- Controller branch coverage: 31%
- Authentication model instruction coverage: 36%
- Automated tests: 5 passed, 0 failed

Coverage is limited to the Accounts and Products
automated test suite, not the entire team's tests.


## Final HTTP-Level Testing

Executed 8 additional HTTP tests using Spring MockMvc.

- Registration decision table: 4 tests passed.
- Product price filtering: 4 tests passed.
- White-box tests: 5 passed.
- Total: 13 passed, 0 failed.

HTTP testing used mocked database dependencies
because local MySQL authentication was unavailable.

Actual SQL filtering remains unverified.
The reversed price-range case remains pending
confirmation of the expected behavior.

## Final HTTP-Level Testing

Executed 8 additional HTTP tests using Spring MockMvc.

- Registration decision table: 4 tests passed.
- Product price filtering: 4 tests passed.
- White-box tests: 5 passed.
- Total: 13 passed, 0 failed.

HTTP testing used mocked database dependencies
because local MySQL authentication was unavailable.

Actual SQL filtering remains unverified.
The reversed price-range case remains pending
confirmation of the expected behavior.
