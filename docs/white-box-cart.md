# White-box tests: checkout and cart total

Tool: JUnit 5 with Mockito. Coverage: JaCoCo 0.8.12. Java 17.
Test file: src/test/java/org/yearup/controllers/CheckoutTest.java
Run with: mvn test -Dtest=CheckoutTest

| Test | What it covers | Technique | Result |
|---|---|---|---|
| checkout_emptyCart_isRejected | Empty cart is rejected before the loop | Branch | Pass |
| checkout_oneItem_usesProfileAddressAndClearsCart | Loop runs once, normal path | Loop, statement | Pass |
| checkout_threeItems_addsThreeLineItems | Loop runs 3 times | Loop | Pass |
| checkout_databaseError_returns500AndKeepsCart | catch block | Branch | Pass |
| cartTotal_emptyCart_isZero | Total of an empty cart | Statement | Pass |
| cartTotal_threeItems_isSumOfLines | Total of several items | Statement | Pass |
| checkout_lineItem_passesExactValues | Exact values sent for each line item | Statement | Pass |
| checkout_setsCompleteOrderHeader | User, date, address and shipping amount | Statement | Pass |

Total: 8 run, 8 passed, 0 failed.

## Coverage
OrdersController: 100% instructions (123 of 123), 100% branches (4 of 4), 36 of 36 lines.
Overall project coverage is low because these tests target only checkout and cart total.
Full report: coverage/index.html

## Observation
An empty cart is now rejected (DEF-004), so the checkout loop is tested with 1 and 3 items.

![OrdersController coverage](coverage-orders.png)