# Black-box tests: cart and checkout

## State transition
| Current state | Event | Next state |
|---|---|---|
| Empty | Add item | Has items |
| Has items | Set quantity to 0 (only item) | Empty |
| Has items | Checkout | Empty (order created) |

## Boundary value analysis: quantity
Lowest valid quantity is 1. Zero removes the item. Values tested: -1, 0, 1, 2.

## Test cases
| ID | Technique | Test | Expected | Actual | Result |
|---|---|---|---|---|---|
| TC-01 | State transition | Checkout with one item | Order created, cart empty | First run: "Checkout failed!". After fix: order 1 created, cart empty | Fail, then Pass on retest |
| TC-02 | Boundary value | Set quantity to 2 | Quantity 2 | Quantity 2, total 199.98 | Pass |
| TC-03 | Boundary value | Set quantity to 1 | Quantity 1 | Quantity 1, total 99.99 | Pass |
| TC-04 | Boundary value, state transition | Set quantity to 0 | Item removed | Cart empty, total 0 | Pass |
| TC-05 | Boundary value | Set quantity to -1 | Rejected with an error | First run: accepted, total -99.99. After fix: status 400, quantity unchanged | Fail, then Pass on retest |
| TC-06 | State transition | Add item to empty cart | Cart has one item | Cart has one item | Pass |
| TC-07 | Boundary value | Set quantity to 26 (stock 25) | Rejected with an error | First run: accepted 26. After fix: status 400 | Fail, then Pass on retest |
| TC-08 | State transition | Checkout with an empty cart | Rejected, no order created | First run: status 200, order 2 created. After fix: status 400 | Fail, then Pass on retest |
| TC-09 | State transition | Clear a cart with items | Cart empty, total 0 | Cart empty, total 0 | Pass |