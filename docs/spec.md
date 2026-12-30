# Jinadasa Hotel POS: Specification

- **Version:** 1.1 (approved by owner)
- **Date:** 2026-12-29
- **Status:** Approved on 2026-12-29

Points marked **[Proposed]** were not discussed with the owner. They are sensible defaults and can be changed.

## 1. Purpose

A point-of-sale system for Jinadasa Hotel, a restaurant selling rice, kottu, rice and curry, noodles and similar dishes, most of them in chicken, egg and veg versions.

It must let staff take an order and print a correct bill quickly, and let the owner see ingredient stock, revenue and profit.

## 2. Scope

**Included**

- Menu items with variants, sizes, extras, prices and recipes
- Ingredients, purchases, stock adjustments and low-stock warnings
- Orders, discounts, payment and printed bills
- Customers and their order history
- Daily, weekly and monthly revenue reports with profit margin
- Owner and cashier logins

**Not included in version 1**

- Online ordering, delivery and table booking
- Tax, service charge and loyalty points
- Card machine integration (a card payment is only recorded)
- Gas, salaries, rent and other expenses
- Unpaid or part-paid orders: customers, including dine-in, pay when they order
- Customer credit, QR and bank transfer payments
- Kitchen tickets or a kitchen screen: staff tell the kitchen
- More than one POS device or branch, and access from outside the hotel

## 3. Users and permissions

| Action | Owner | Cashier |
|---|---|---|
| Create orders, take payment | Yes | Yes |
| Apply discounts | Any amount | Up to the set limit |
| Print and reprint bills | Yes | Yes |
| View orders | Yes | Yes |
| Add and edit customers | Yes | Yes |
| Cancel a completed order **[Proposed]** | Yes | No |
| Manage items, variants, extras, prices and recipes | Yes | No |
| Manage ingredients, purchases and adjustments | Yes | No |
| View costs, profit and all reports | Yes | No |
| Manage users, hotel details and the discount limit | Yes | No |

The server must enforce these permissions. Hiding a button is not enough. Cost and profit values must not be sent to a cashier's browser.

## 4. Functional requirements

### 4.1 Login

- **AUTH-1** Users sign in with a username and password. Passwords are stored only as secure hashes.
- **AUTH-2** The owner can create users, reset passwords and deactivate users.
- **AUTH-3** The first owner account is created at first start from configuration, not from a password written in the code.
- **AUTH-4** The last active owner cannot be deactivated.

### 4.2 Menu items

- **ITEM-1** An item has a name, a category (e.g. Rice, Kottu, Noodles, Rice & Curry, Drinks) and an active flag.
- **ITEM-2** An item has one or more variants. Each variant has its own name, selling price, recipe and active flag. Example: Kottu has Chicken, Egg and Veg.
- **ITEM-3** Variant names are free text, so others such as "Mixed" can be added. An item without choices has a single variant named "Regular".
- **ITEM-7** Menu prices and recipes are for a normal portion. The owner chooses which items can also be ordered as a full portion. The menu does not list full portions separately.
- **ITEM-8** A full portion adds a fixed amount to the price, starting at Rs. 200, and uses a percentage of the normal recipe, starting at 150%. Both are the same for all dishes, and the owner can change them in the settings.
- **ITEM-9** The owner can choose that an item appears once on the menu and its variant is chosen in the order. Example: Drinks appears once, and the cashier chooses Cola, Pepsi or Sprite. Each variant keeps its own price, recipe and stock.
- **ITEM-4** Selling prices must be greater than zero.
- **ITEM-5** Items and variants are deactivated, not deleted. Inactive ones do not appear on the order screen but remain in old orders and reports.
- **ITEM-6** Items can be searched by name and filtered by category.

**Extras**

- **EXT-1** An extra, such as "Extra egg", "Extra chicken" or "Cheese", has a name, selling price, recipe and active flag. Its price must be greater than zero.
- **EXT-2** The owner chooses which items each extra can be added to.
- **EXT-3** An extra is always attached to a dish. It cannot be sold alone.
- **EXT-4** Extras are deactivated, not deleted, and follow the same recipe rules as variants (section 4.3).

### 4.3 Recipes

- **REC-1** A recipe lists the ingredients and quantities used for one portion of a variant or extra.
- **REC-2** For batch-cooked food such as rice and curry, the owner enters the average quantity per plate.
- **REC-3** A bottled drink is an ingredient measured in pieces, with a recipe of 1 piece.
- **REC-4** The recipe screen shows the current ingredient cost and expected profit per portion.
- **REC-5** Recipe changes affect future orders only.
- **REC-6** A variant or extra without a recipe can be sold, but is clearly marked "No recipe". Reports state how many units were sold without a recipe, because their profit is overstated. **[Proposed]**

### 4.4 Ingredients and stock

- **ING-1** An ingredient has a name, unit type, current quantity, average cost, warning level and active flag.
- **ING-2** Unit types are weight, volume and piece. Quantities are stored in g, ml or pieces. Users may enter and view kg or litres.
- **ING-3** The unit type cannot change once the ingredient is used in a recipe or stock movement.
- **ING-4** Every stock change creates a permanent movement record: ingredient, change, reason, date and time, user, and the related order or purchase.

**Purchases**

- **PUR-1** The owner records an ingredient, quantity, total price paid, date, and optional supplier name and note.
- **PUR-2** A purchase increases stock and updates the average cost (section 5.2).
- **PUR-3** Purchases cannot be edited after saving. Mistakes are fixed with a quantity adjustment and, if needed, a correction to the average cost. **[Proposed]**
- **PUR-4** Opening stock is entered as a purchase with the note "Opening stock", so that it has a cost.

**Adjustments**

- **ADJ-1** The owner can record **waste**, which removes a quantity.
- **ADJ-2** The owner can record a **stock count** by entering the actual quantity. The system records the difference.
- **ADJ-3** The owner can correct an average cost. The old and new values, user and time are kept.
- **ADJ-4** Every adjustment requires a reason.

### 4.5 Orders

- **ORD-1** The order screen shows active items by category. Tapping an item shows its variants and prices, and tapping a variant adds it to the order.
- **ORD-2** The user can change quantities and remove lines. Quantities are whole numbers of 1 or more.
- **ORD-16** The cashier chooses a full portion on the order line, below the extras. It applies to every portion on that line. The bill shows "(Full)" after the dish name. The amount and recipe of extras do not change.
- **ORD-17** For an item from ITEM-9, the cashier chooses the variant on the order line. Nothing is chosen at first, and the order cannot be paid until every line has a variant. If the chosen variant has a photo, it appears below the line. Choosing the same variant on two lines without extras or a full portion joins them.
- **ORD-13** Extras can be added to an order line. The quantity of an extra is per portion: 2 kottu with 1 extra egg each uses 2 extra eggs. The same dish with different extras is entered as separate lines.
- **ORD-3** An order is either dine-in or takeaway.
- **ORD-4** A customer is optional. A customer can be found by phone or name, or added without leaving the order.
- **ORD-5** One discount may be applied to the whole order, either a Rs. amount or a percentage. It cannot be negative or more than the subtotal. The user who applied it is recorded.
- **ORD-14** The owner sets the largest discount a cashier may give, as a percentage of the subtotal. The limit also applies to Rs. discounts. It starts at 10%. **[Proposed starting value]**
- **ORD-15** For a larger discount, the owner enters their own username and password on the order screen to approve that order. The approval is recorded, and the cashier stays signed in. **[Proposed]**
- **ORD-6** Payment is cash or card. For cash, the user enters the amount received and sees the change. Cash received must cover the total.
- **ORD-7** Completing an order saves the order and payment, reduces ingredient stock and assigns a bill number, all as one operation. If any step fails, nothing is saved.
- **ORD-8** If there is not enough of an ingredient, the user sees a warning naming it, and may still continue. Stock can therefore become negative.
- **ORD-9** An order stores its own copy of item, variant and extra names, prices, ingredient quantities and costs. Later changes do not alter old orders.
- **ORD-10** Pressing the complete button twice, or retrying after a network failure, must not create a second order.
- **ORD-11** Completed orders cannot be edited. A wrong order is cancelled and entered again.
- **ORD-12** Orders can be searched by bill number, date and customer.

**Cancelling**

- **CAN-1** Cancelling requires a reason. The user and time are recorded.
- **CAN-2** The order stays on record as "Cancelled" and its ingredients are returned to stock.
- **CAN-3** Cancelled orders are left out of revenue, cost and profit, including reports for the original day.
- **CAN-4** If the food was already cooked, the owner records it as waste separately. The cancel screen shows a reminder.
- **CAN-5** An order can be cancelled only once.

### 4.6 Bill

- **BILL-1** After an order is completed, the bill opens ready to print.
- **BILL-2** The bill fits an 80 mm thermal printer and uses the browser's print function.
- **BILL-3** It shows the hotel name, address and phone; bill number; date and time; cashier; order type; customer name if present; lines with quantity, unit price and amount, with extras listed under their dish; subtotal; discount; total; payment method; and cash received and change for cash payments.
- **BILL-4** Any bill can be reprinted. Reprints are marked "REPRINT", and bills for cancelled orders are marked "CANCELLED".
- **BILL-5** A printer problem does not affect the saved order.
- **BILL-6** Hotel name, address, phone and footer message are editable by the owner.
- **HOTEL-1** The owner can also set the opening hours, the year the hotel started and a photo. They are optional and appear on the welcome page, not on the bill.
- **BILL-7** Bills and screens are in English only.

Example (prices are for illustration only):

```text
          JINADASA HOTEL
        <address> / <phone>
------------------------------------
Bill: 000123      2026-12-29 12:45
Cashier: Nimal             Dine-in
------------------------------------
Kottu - Chicken
  2 x 900.00                1,800.00
  + Extra egg  2 x 100.00     200.00
------------------------------------
Subtotal                    2,000.00
Discount (10%)               -200.00
TOTAL                   Rs. 1,800.00
Cash                        2,000.00
Change                        200.00
------------------------------------
        Thank you, come again!
```

### 4.7 Customers

- **CUS-1** A customer has a name, a phone number and an optional note. Name and phone are required.
- **CUS-2** Phone numbers are unique. Spaces and dashes are ignored when comparing them.
- **CUS-3** The customer page shows their orders and total spent, excluding cancelled orders.
- **CUS-4** Customers are deactivated, not deleted.

### 4.8 Reports

- **REP-1 Low stock:** lists active ingredients at or below their warning level, with current quantity and warning level. Negative stock is highlighted. The owner's home screen shows the number of low ingredients.
- **REP-2 Revenue:** available daily, weekly and monthly. The owner selects a date, week or month.
- **REP-3** The revenue report shows number of orders, gross sales, discounts, net revenue, ingredient cost, gross profit and margin %.
- **REP-4** Weekly and monthly reports also show these figures for each day.
- **REP-5 By dish:** for the selected period, shows quantity sold, net revenue, cost, profit and margin % for each variant. A dish's figures include its extras. A second table shows the quantity and sales value, before discount, of each extra.
- **REP-6** Waste cost for the period is shown separately and is not deducted from gross profit. **[Proposed]**
- **REP-7** Reports can be printed from the browser.
- **REP-8** The label "Gross profit" is used, with a note that gas, salaries, rent and waste are not deducted.

## 5. Calculation rules

### 5.1 Money and dates

- All prices are in Sri Lankan rupees, shown as `Rs. 1,620.00`.
- Money uses exact decimal numbers, never floating point. Final amounts are rounded half-up to 2 decimal places. Average cost per g, ml or piece keeps 6 decimal places.
- The server is the authority for all totals. Amounts calculated in the browser are for display only.
- Times use the `Asia/Colombo` time zone. A day runs from midnight to midnight and a week from Monday to Sunday. **[Proposed]**
- An order belongs to the day on which it was completed.

### 5.2 Average cost

When a purchase is recorded:

```text
new average = (current quantity x current average + total price paid)
              / (current quantity + purchased quantity)
```

If current stock is zero or negative, the new average is the unit price of the new purchase. Sales, waste, stock counts and cancellations do not change the average.

Example: 5,000 g of chicken at Rs. 1.10/g, plus a purchase of 10,000 g for Rs. 12,000, gives (5,500 + 12,000) / 15,000 = Rs. 1.166667/g.

### 5.3 Orders and profit

```text
unit price    = variant price, plus the full portion price for a full portion
line amount   = quantity x (unit price + sum of (extra price x extras per portion))
subtotal      = sum of line amounts
discount      = Rs. amount, or subtotal x percentage
total         = subtotal - discount
cost          = sum of (ingredient quantity used, including extras,
                        x average cost at time of sale)
gross profit  = total - cost
margin %      = gross profit / total x 100
```

- In reports, gross sales is the sum of subtotals and net revenue is the sum of totals.
- If net revenue is zero, margin is shown as "-".
- For the by-dish report, an order's discount is shared between its lines in proportion to their amounts. The last line takes any rounding difference, so the lines always add up to the order total.

Example: 2 chicken kottu at Rs. 900 with a 10% discount. Each uses 150 g chicken at Rs. 1.20/g and 2 rotti at Rs. 40.

| Subtotal | Discount | Total | Cost | Gross profit | Margin |
|---|---|---|---|---|---|
| 1,800.00 | 180.00 | 1,620.00 | 520.00 | 1,100.00 | 67.9% |

## 6. Screens

| Screen | User | Purpose |
|---|---|---|
| Login | All | Sign in |
| New order | All | Default screen for cashiers |
| Orders | All | Search, view, reprint; owner can cancel |
| Customers | All | Manage customers and view history |
| Home | Owner | Today's figures and low-stock count |
| Welcome | All | Opens from the logo. Introduces the hotel with its name, address, phone, opening hours, starting year, photo, dishes and menu, from the settings and the menu |
| Items and recipes | Owner | Manage menu, extras, prices and recipes |
| Ingredients | Owner | Stock levels, purchases, adjustments and movement history |
| Reports | Owner | Low stock, revenue and by dish |
| Settings | Owner | Users, hotel details and cashier discount limit |

New order layout:

```text
+----------------------------------+----------------------+
| Search...                        | Dine-in | Takeaway   |
| [Rice][Kottu][Noodles][Drinks]   | Customer: Walk-in    |
|                                  |----------------------|
| +--------+ +--------+ +--------+ | Kottu - Chicken      |
| | Kottu  | | Cheese | | ...    | |  [-] 2 [+]  1,800.00 |
| |        | | Kottu  | |        | |----------------------|
| +--------+ +--------+ +--------+ | Subtotal    1,800.00 |
|                                  | Discount     -180.00 |
| Kottu: [Chicken] [Egg] [Veg]     | TOTAL       1,620.00 |
| Extras: [+ Egg] [+ Cheese]       | [ PAY ]              |
+----------------------------------+----------------------+
```

The order screen must work by touch or mouse on screens 1024 px wide and larger.

## 7. Technical design

### 7.1 Existing projects

| Part | Folder | Technology |
|---|---|---|
| Frontend | `Jinadasa-pos/` | React 19, Vite 8, JavaScript |
| Backend | `jinadasa_pos/` | Spring Boot 4.2.1, Java 17, Spring Data JPA, Maven, WAR packaging |
| Database | - | MySQL (driver already included) |

Still to be added: login security, input validation and database migrations in the backend, and page routing in the frontend. Database connection details must come from environment settings and must not be committed.

### 7.2 Structure

- The React app communicates with the backend through a JSON REST API under `/api`.
- The backend separates controllers, services and repositories. Business rules and calculations belong in services.
- Login uses a JWT that lasts 12 hours, sent in the `Authorization` header. Details are in [architecture.md](architecture.md), section 3.
- Database changes are made with versioned migration files.

### 7.3 Installation

- The database, backend and frontend all run on the one counter computer. Daily use needs no internet connection.
- The backend also serves the built frontend, so staff open one address in the browser. **[Proposed]**
- The system starts automatically when the computer starts, and is reachable only from that computer.

### 7.4 Data model

| Table | Main fields |
|---|---|
| `users` | username, password hash, role, active |
| `settings` | hotel name, address, phone, footer, opening hours, starting year, cashier discount limit, full portion price, full portion recipe % |
| `categories` | name, active |
| `items` | category, name, active, full portion allowed, variant chosen in the order |
| `item_variants` | item, name, price, active |
| `item_images` | item, photo type, photo. Optional, one for each item, at most 1 MB |
| `hotel_images` | photo type, photo of the hotel. The same rules as `item_images` |
| `variant_images` | variant, photo type, photo. The same rules as `item_images` |
| `extras` | name, price, active |
| `item_extras` | item, extra |
| `ingredients` | name, unit type, quantity, average cost, warning level, active |
| `recipe_lines` | variant or extra (exactly one), ingredient, quantity |
| `purchases` | ingredient, quantity, total price, date, supplier, note, user |
| `stock_movements` | ingredient, change, unit cost, type, reason, order or purchase, user, time |
| `cost_corrections` | ingredient, old cost, new cost, reason, user, time |
| `customers` | name, phone, note, active |
| `orders` | bill number, request key, type, status, customer, subtotal, discount type, discount value, discount amount, discount approved by, total, cost, payment method, cash received, change, user, completed time, cancel details |
| `order_lines` | order, variant, copied names, full portion flag, unit price, quantity, line amount, line cost, had-recipe flag |
| `order_line_extras` | order line, extra, copied name, unit price, quantity per portion, had-recipe flag |
| `order_line_ingredients` | order line, ingredient, quantity used, unit cost |

- Movement types are `PURCHASE`, `SALE`, `WASTE`, `COUNT` and `CANCEL`.
- Bill numbers are unique, increase over time and never reset.
- `request key` is unique for each checkout attempt and prevents duplicate orders (ORD-10).
- Stock updates lock the affected ingredient rows, so simultaneous sales cannot lose updates.

### 7.5 API outline

| Area | Endpoints |
|---|---|
| Login | `POST /api/auth/login`, `POST /api/auth/logout`, `GET /api/auth/me` |
| Users | `GET, POST /api/users`, `PUT /api/users/{id}` |
| Settings | `GET, PUT /api/settings`, `GET, PUT, DELETE /api/settings/image` |
| Categories | `GET, POST /api/categories`, `PUT /api/categories/{id}` |
| Items | `GET, POST /api/items`, `GET, PUT /api/items/{id}`, `GET, PUT, DELETE /api/items/{id}/image`, `GET, PUT, DELETE /api/variants/{id}/image` |
| Extras | `GET, POST /api/extras`, `PUT /api/extras/{id}` |
| Recipes | `GET, PUT /api/variants/{id}/recipe`, `GET, PUT /api/extras/{id}/recipe` |
| Ingredients | `GET, POST /api/ingredients`, `PUT /api/ingredients/{id}`, `GET /api/ingredients/{id}/movements` |
| Stock | `GET, POST /api/purchases`, `POST /api/stock-adjustments`, `POST /api/ingredients/{id}/cost-correction` |
| Customers | `GET, POST /api/customers`, `GET, PUT /api/customers/{id}`, `GET /api/customers/{id}/orders` |
| Orders | `POST /api/orders/check-stock`, `GET, POST /api/orders`, `GET /api/orders/{id}`, `POST /api/orders/{id}/cancel` |
| Reports | `GET /api/reports/low-stock`, `GET /api/reports/revenue`, `GET /api/reports/by-dish` |

Report endpoints for revenue and dishes take a period (`daily`, `weekly` or `monthly`) and a date. Errors return a suitable HTTP status and a message the user can understand.

## 8. Quality requirements

- Adding an item to an order responds immediately. Completing an order normally takes under 2 seconds.
- A normal monthly report loads in under 5 seconds.
- The database is backed up daily to a USB drive or another location, because all data is on one computer. Setup instructions must explain how to back up and restore.
- Automated tests cover every calculation in section 5, stock changes, cancellation, duplicate prevention and permissions.

## 9. Acceptance checks

1. The owner creates Kottu with Chicken, Egg and Veg variants at different prices, each with its own recipe.
2. Selling 2 chicken kottu reduces chicken by 300 g and rotti by 4.
3. The example in section 5.3 gives exactly the figures shown.
4. A discount above the subtotal is refused.
5. An order with insufficient stock shows a warning naming the ingredient, and can still be completed.
6. Changing a price, recipe or purchase cost does not change earlier orders or reports.
7. Cancelling an order returns its ingredients and removes it from revenue and profit.
8. Submitting the same checkout twice creates only one order and one stock deduction.
9. An ingredient at or below its warning level appears in the low-stock report.
10. Daily figures add up to the weekly and monthly totals, and the by-dish totals match net revenue.
11. A cashier who calls an owner-only address directly is refused.
12. The bill prints correctly on 80 mm paper, and a reprint is marked "REPRINT".
13. Two kottu with 1 extra egg each charge for 2 extra eggs, reduce egg stock to match, and list the extra under the kottu on the bill.
14. A cashier's discount above the limit is refused, whether entered as Rs. or %, unless the owner approves it.
15. With the internet disconnected, an order can be completed and its bill printed.

## 10. Approaches considered

| Approach | Trade-off | Decision |
|---|---|---|
| Count ready-to-sell portions | Simplest, but gives no warning about raw ingredients | Not chosen |
| **Ingredients reduced by recipe on each sale** | Automatic and gives profit per dish; recipes must be kept up to date and waste entered separately | **Chosen by owner** |
| Ingredients reduced by kitchen issue | Suits batch cooking, but gives no profit per dish and needs recording every time | Not chosen |
| Recipe and kitchen issue together | Closest to a real kitchen, but complex and may count ingredients twice | Not chosen |

Because recipe quantities are averages, calculated stock will drift from actual stock. Regular stock counts are needed to correct it.

## 11. Information needed from the hotel

These do not block development, but are needed before real use:

- Hotel address, phone number and bill footer message
- Full menu with variants and selling prices
- Ingredient list, opening quantities, costs and warning levels
- Extras, their prices and the dishes they can be added to
- Recipe quantities for each variant and extra
- Largest discount a cashier may give
- Receipt printer model, to test the 80 mm bill
