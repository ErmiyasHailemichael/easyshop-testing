## DEF-001: Checkout fails for a cart with items

- Related test/review: TC-01, checkout with one item in the cart (state transition)
- Environment: macOS, Java 17.0.17, Spring Boot 2.7.3, MySQL 9.5.0, Chrome
- Steps to reproduce:
  1. Start the app and serve the store on port 5500.
  2. Open http://localhost:5500.
  3. Log in as `user`.
  4. Add one item (Champion Powerblend Hoodie) to the cart.
  5. Open the cart.
  6. Click Checkout.
- Code location: MySqlOrderDao.createOrder, OrdersController.checkout
- Expected result: A message "Order created!" with an order ID appears, and the cart is emptied.
- Actual result: A message "Checkout failed!" appears. No order is created and the item stays in the cart.
- Cause: The insert uses column `order_date` instead of `date`, leaves out the required `city`, `state` and `zip`, and sends null for `shipping_amount`.
- Severity: 1 (Critical)
- Priority: 1 (High)
- Status: Closed (fixed and retested 12/14)
- Correction: MySqlOrderDao now inserts into the correct columns. OrdersController takes the shipping details from the user's profile and sets shipping_amount to 0.
- Confirmation test: TC-01 rerun passed. "Order created! ID: 1" appeared.

![Checkout fixed](checkout-fixed.png)
![Checkout failed](checkout-failed.png)

## DEF-002: Cart accepts a negative quantity

- Related test/review: TC-05 (boundary value analysis)
- Environment: macOS, Java 17.0.17, Spring Boot 2.7.3, MySQL 9.5.0, API tested with curl
- Steps to reproduce:
  1. Log in as `user` through POST /login and copy the token.
  2. Add product 1 with POST /cart/products/1.
  3. Send PUT /cart/products/1 with body {"quantity": -1}.
- Code location: ShoppingCartController.updateProductInCart, MySqlShoppingCartDao.updateItemQuantity
- Expected result: The request is rejected and the cart does not change.
- Actual result: The request succeeds. Quantity is -1 and the total is -99.99.
- Severity: 2 (Major)
- Priority: 2 (Medium)
- Status: Closed (fixed and retested 12/14)
- Correction: ShoppingCartController now rejects a negative quantity with 400 Bad Request.
- Confirmation test: TC-05 rerun passed. Status 400, quantity stayed 1, total 99.99.

![Negative quantity fixed](negative-quantity-fixed.png)
![Negative quantity](negative-quantity.png)

## DEF-003: Cart accepts more items than are in stock

- Related test/review: TC-07 (boundary value analysis)
- Environment: macOS, Java 17.0.17, Spring Boot 2.7.3, MySQL 9.5.0, API tested with curl
- Steps to reproduce: Log in as `user`, add product 1, then send PUT /cart/products/1 with {"quantity": 26}. Stock is 25.
- Code location: ShoppingCartController.updateProductInCart
- Expected result: The request is rejected.
- Actual result: Quantity 26 is accepted.
- Severity: 2 (Major)
- Priority: 2 (Medium)
- Status: Closed (fixed and retested 12/14)
- Correction: Add and update now reject quantities above stock.
- Confirmation test: TC-07 rerun passed. 25 returned 200, 26 returned 400, adding one more returned 400.

![Stock limit fixed](stock-limit-fixed.png)

![Cart boundary results](cart-boundary-results.png)

## DEF-004: Checkout with an empty cart creates an order

- Related test/review: TC-08 (state transition)
- Environment: same as DEF-003
- Steps to reproduce: Log in as `user`, clear the cart, then send POST /orders.
- Code location: OrdersController.checkout
- Expected result: The request is rejected and no order is created.
- Actual result: Status 200 and order 2 is created.
- Severity: 2 (Major)
- Priority: 2 (Medium)
- Status: Closed (fixed and retested 12/14)
- Correction: OrdersController now rejects an empty cart with 400.
- Confirmation test: TC-08 rerun passed with status 400.

![Cart boundary results](cart-boundary-results.png)