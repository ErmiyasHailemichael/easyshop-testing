# Partner contribution summary

Project: EasyShop testing (https://github.com/ErmiyasHailemichael/easyshop-testing)
Partners: Ermi (ErmiyasHailemichael) and Asma Begum (asmabegum8450-debug)

## Ermiyas: cart and checkout
- Draft test plan and manual static review of ShoppingCartController
- SpotBugs analysis of the whole project
- Black-box testing of the cart: state transitions and boundary values, 9 test cases (TC-01 to TC-09)
- White-box testing of checkout: 8 JUnit and Mockito tests, JaCoCo report (100% of OrdersController)
- Defects DEF-001 to DEF-004: reported, fixed and retested
- Two AI-assisted testing prompts, logged in docs/ai-prompts.md
- Pull request #1 (10 commits)
- Presentation slides, live demonstration and recorded video

## Asma: accounts and products
- Manual review of registration, login and product lookup
- Black-box testing: registration decision table and price-range equivalence partitions
- White-box testing: 5 unit tests and 8 HTTP-level tests, JaCoCo and SpotBugs reports (docs/asma-reports)
- Defects AP-01 and AP-02 reported; four defects fixed in commit 366c0c5 and confirmed by tests
- Pull request #2 (10 commits)
- Recorded video of her testing

## Shared
- Both partners committed to the repository (see commit history and pull requests #1 and #2).
- Pull request #1 was merged by Ermi after Asma completed and merged pull request #2.
- After merging, CheckoutTest and AccountsProductsTest were run together: 13 tests, all passing.