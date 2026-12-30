# Jinadasa Hotel POS: Development Plan

- **Date:** 2026-12-29
- **Based on:** [spec.md](spec.md) 1.1 and [architecture.md](architecture.md) 1.0

Each feature is built on its own branch from `development`, using the same branch name in both repositories. When its checks pass, it is merged into local `development` with a merge commit, so the next feature can start from it. Nothing is pushed without the owner's request.

| # | Branch | Backend | Frontend | Done when |
|---|---|---|---|---|
| 1 | `feat/auth` | Packages, configuration, full database migration, exceptions, JWT, CORS, users, settings | Tailwind, shadcn/ui, Axios, layout, login, settings and users pages | Owner and cashier can sign in; permission tests pass |
| 2 | `feat/menu-and-stock` | Categories, items, extras, ingredients, recipes, purchases, adjustments | Items, extras, ingredients and purchases pages | Average cost and stock movement tests pass |
| 3 | `feat/orders` | Customers, pricing, stock check, checkout, cancelling | New order, payment, bill, order list and customer pages | Acceptance checks 2 to 8 and 13 to 14 pass |
| 4 | `feat/reports` | Low stock, revenue and by-dish reports | Home and report pages | Acceptance checks 9 and 10 pass |
| 5 | `feat/production-setup` | Serve the frontend, packaging, setup guide | Production build | The packaged app runs from one address |

For each feature:

1. Write tests for the business rules, then the code that makes them pass.
2. Run the backend tests against MySQL, and the frontend lint, tests and build.
3. Check the pages in a real browser.
4. Commit in small steps and merge into `development`.

The full database structure is created in the first migration, because it is already agreed in the spec.

Checks that need the hotel: the 80 mm printer, the real menu and recipe quantities, and installation on the counter computer.
