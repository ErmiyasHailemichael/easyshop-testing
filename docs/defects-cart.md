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