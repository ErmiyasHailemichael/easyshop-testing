# AI-assisted testing log
AI tool: Gemini

## Prompt 1: review of the checkout tests
- Testing activity: white-box testing
- Context provided: OrdersController.java, CheckoutTest.java, JaCoCo result of 100% line and branch coverage.
- How I used the response: I followed the suggestion of the ai prompt result and  added two tests, checkout_lineItem_passesExactValues and checkout_setsCompleteOrderHeader.
- Accepted: finding 2 (check exact line item values) and finding 3 (check the order header), because a wrong value could pass the old tests.
- Deferred: findings 1, 4, 5 and 6, because of limited time. Finding 4 (an empty cart creates an order) is a known open issue
- Rejected: none
- Result: 8 tests run, 8 passed

### Complete prompt
```
Act as a Principal Software Development Engineer in Test reviewing `OrdersController.java` (Spring Boot 2.7) and `CheckoutTest.java` (JUnit 5 + Mockito). JaCoCo reports 100% line and branch coverage.
Audit `CheckoutTest` strictly against `OrdersController.checkout()` to identify surviving mutants, weak Mockito assertions, call-order/partial-failure blind spots, unhandled null/boundary states, and scope leakage.
Rank findings from highest to lowest business risk. For each finding, provide:

1. The Gap: The specific unverified behavior or weak matcher.
2. Surviving Mutant / Risk: How the code can break while passing the suite.
3. Suggested Test: `@Test` method name + concise Arrange/Act/Assert snippet only.
Do not rewrite, refactor, or output the full existing `CheckoutTest.java` file.
(I attached OrdersController.java and CheckoutTest.java )
```