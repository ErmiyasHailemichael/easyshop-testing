# Manual static review: ShoppingCartController

Reviewer: Ermi. Date: 12/14/2026. Method: manual code reading.

| # | Finding | Recommended correction | Status |
|---|---|---|---|
| 1 | updateProductInCart accepted a negative quantity | Reject with 400 Bad Request | Fixed (DEF-002, commit 86204bd) |
| 2 | Each method catches every Exception and returns a generic 500 without logging the cause | Log the exception and return specific status codes | Open |
| 3 | addProductToCart does not check that the product exists | Look up the product first and return 404 | Fixed with DEF-003 |
| 4 | Updating a product that is not in the cart reports success and changes nothing | Return 404 | Open |
| 5 | The same user lookup is repeated in all four methods | Move it into one helper method | Open |

## Evidence of correction
The quantity check added to updateProductInCart, confirmed by TC-05.