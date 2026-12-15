# Automated static analysis

Tool: SpotBugs (Maven plugin 4.8.6.6). Date: 12/14/2026. Java 17.
Result: 59 findings, all Medium. Full list: spotbugs-findings.txt

| Finding | Count | Recommended correction | Status |
|---|---|---|---|
| Database statements and result sets may not be closed (OBL, ODR) | 38 | Declare them in try-with-resources, as MySqlOrderDao does | Open |
| Internal object references exposed (EI_EXPOSE) | 19 | None for injected DAOs; return copies from models if needed | Accepted, low risk |
| Unread field ShoppingCartController.productDao | 1 | Use it to check the product exists, or remove it | Fixed after the scan: the field is now used |
| Value unboxed then reboxed in MySqlProductDao.search | 1 | Simplify the null default | Open |

The automated tool also found the unused productDao noted in the manual review.