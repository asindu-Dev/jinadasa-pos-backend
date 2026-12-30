# Jinadasa Hotel POS: Architecture

- **Version:** 1.0
- **Date:** 2026-12-29
- **Based on:** [spec.md](spec.md) version 1.1

`spec.md` says what the system must do. This document says how the code is organised. Codes such as ORD-7 refer to requirements in the spec.

## 1. Overview

```mermaid
flowchart LR
    subgraph PC["Counter computer"]
        B["Browser<br/>React app"] -->|"Axios, JSON, JWT"| S["Spring Boot<br/>REST API"]
        S -->|JPA| D[("MySQL")]
        B -->|"Browser print"| P["80 mm printer"]
    end
```

Everything runs on one computer and works without internet.

| Part | Technology | Status |
|---|---|---|
| Frontend | React 19, Vite 8, JavaScript | Installed |
| Design | Tailwind CSS 4, shadcn/ui | Installed |
| API calls | Axios | Installed |
| Forms | Formik, with Yup validation | Installed |
| Page routing | React Router 8 | Installed |
| Backend | Spring Boot 4.2.1, Java 17, Spring Web MVC, Spring Data JPA | Installed |
| Security | Spring Security with JWT | Installed |
| Input validation | Jakarta Validation | Installed |
| Database | MySQL | Installed |
| Database migrations | Flyway | Installed |

Bootstrap is not used, because its class names and base styles conflict with Tailwind, which shadcn/ui requires.

### Packages added to the starter projects

**Backend** (Spring Boot manages the versions):

| Artifact | Purpose |
|---|---|
| `spring-boot-starter-security` | Login and permissions |
| `spring-boot-starter-security-oauth2-resource-server` | Creating and checking JWTs |
| `spring-boot-starter-validation` | Request validation |
| `spring-boot-starter-flyway` and `org.flywaydb:flyway-mysql` | Database migrations |
| `lombok` | Getters, setters and constructors in entities and services |
| `spring-boot-starter-security-test` | Security tests |

**Frontend:**

- Main packages: `axios`, `formik`, `yup`, `react-router`, `tailwindcss`, `@tailwindcss/vite`
- Tests: `vitest`, `@testing-library/react`
- shadcn/ui: its setup command adds the packages it needs

## 2. Backend

### 2.1 Layers

```mermaid
flowchart TD
    C["Controller"] -->|"Request DTO"| S["Service (interface)"]
    S --> I["ServiceImpl"]
    I --> R["Repository"]
    R --> E["Entity"]
    E --> D[("MySQL")]
    I --> M["Mapper"]
    M -->|"Response DTO"| C
```

| Layer | Responsibility | Must not |
|---|---|---|
| Controller | Receive the request, validate the DTO, call one service, return the response | Contain business rules or use repositories |
| DTO | Carry request and response data. Written as Java records | Contain database code |
| Service | Interface listing the available operations | Contain code |
| ServiceImpl | Business rules, calculations and transactions | Return entities to controllers |
| Repository | Read and write data using Spring Data JPA | Contain business rules |
| Entity | Represent a database table | Be sent to the frontend |
| Mapper | Convert between entities and DTOs | Access the database |

General rules:

- Dependencies are passed through constructors.
- `@Transactional` is used in `ServiceImpl`, with `readOnly = true` for reads.
- Money and quantities use `BigDecimal`, never `double`.
- The current time comes from one `Clock` set to `Asia/Colombo`, so date rules can be tested.
- `spring.jpa.open-in-view` is `false`, so all data is loaded inside the service.

### 2.2 Packages

```text
jinadasa_pos/src/main/java/com/asindu/jinadasa_pos/
├── JinadasaPosApplication.java
├── ServletInitializer.java
├── config/          SecurityConfig, CorsConfig, ClockConfig, SpaConfig, AppProperties
├── controller/      REST controllers
├── dto/
│   ├── request/     Data received from the frontend
│   └── response/    Data returned to the frontend
├── service/         Service interfaces
│   └── impl/        Service implementations
├── repository/      Spring Data JPA repositories
├── entity/          Database entities
├── enums/           Role, UnitType, OrderType, OrderStatus, PaymentMethod,
│                    DiscountType, MovementType, ReportPeriod
├── mapper/          Entity and DTO conversion
├── exception/       Custom exceptions and GlobalExceptionHandler
├── security/        JwtService, ActiveUserJwtConverter, CurrentUser, OwnerBootstrap
└── util/            MoneyUtil, PhoneUtil

jinadasa_pos/src/main/resources/
├── application.properties
├── application-dev.properties
├── application-prod.properties
└── db/migration/    V1__create_tables.sql, V2__..., and so on
```

### 2.3 Main classes

| Area | Controller | Service and implementation | Entities |
|---|---|---|---|
| Login | `AuthController` | `AuthService` | `User` |
| Users | `UserController` | `UserService` | `User` |
| Hotel settings | `SettingsController` | `SettingsService` | `Settings` |
| Categories | `CategoryController` | `CategoryService` | `Category` |
| Items | `ItemController` | `ItemService` | `Item`, `ItemVariant` |
| Extras | `ExtraController` | `ExtraService` | `Extra` |
| Recipes | `RecipeController` | `RecipeService` | `RecipeLine` |
| Ingredients | `IngredientController` | `IngredientService` | `Ingredient`, `CostCorrection` |
| Purchases | `PurchaseController` | `PurchaseService` | `Purchase` |
| Stock | `StockAdjustmentController` | `StockService` | `StockMovement` |
| Customers | `CustomerController` | `CustomerService` | `Customer` |
| Orders | `OrderController` | `OrderService` | `Order`, `OrderLine`, `OrderLineExtra`, `OrderLineIngredient`, `BillCounter` |
| Reports | `ReportController` | `ReportService` | Read-only queries |

Two helper services keep important rules in one place:

- **`StockService`** is the only class that changes ingredient quantities. It writes a stock movement for every change (ING-4).
- **`PricingService`** performs the order calculations in spec section 5.3: line amounts, discount, total and cost.

Example of one operation across the layers:

```text
POST /api/purchases
  PurchaseController.create(CreatePurchaseRequest)
    PurchaseService.create(...)
      PurchaseServiceImpl.create(...)      @Transactional
        IngredientRepository.findByIdForUpdate(...)
        PurchaseRepository.save(...)
        StockService.addPurchase(...)      updates quantity, cost and movement
        PurchaseMapper.toResponse(...)
  201 Created with PurchaseResponse
```

### 2.4 Exceptions

Services throw custom exceptions. `GlobalExceptionHandler` (`@RestControllerAdvice`) turns them into one standard response, so controllers need no `try/catch`.

| Exception | Status | Example |
|---|---|---|
| Validation failure (built in) | 400 | Price is missing |
| `InvalidCredentialsException` | 401 | Wrong username or password at login |
| Missing, invalid or expired token (built in) | 401 | The 12-hour login has ended |
| Access denied (built in) | 403 | Cashier opens a report |
| `ResourceNotFoundException` | 404 | Order does not exist |
| `DuplicateResourceException` | 409 | Customer phone number already used |
| `BusinessRuleException` | 422 | Cash received is less than the total |
| `DiscountLimitExceededException` | 422 | Discount needs owner approval |
| `OwnerApprovalFailedException` | 422 | Wrong owner password for a discount |
| Any other error | 500 | General message to the user, details in the log |

`BusinessRuleException` is the parent of the two discount exceptions. All custom exceptions extend `RuntimeException`, so a failure rolls back the transaction.

```json
{
  "timestamp": "2026-12-29T12:45:00+05:30",
  "status": 422,
  "code": "DISCOUNT_LIMIT_EXCEEDED",
  "message": "This discount is above the 10% limit. Owner approval is required.",
  "path": "/api/orders",
  "fieldErrors": {}
}
```

Security errors happen before a request reaches a controller, so `SecurityConfig` returns the same format for 401 and 403.

## 3. Security

### 3.1 Login with JWT

```mermaid
sequenceDiagram
    participant U as React app
    participant A as Spring Boot
    participant D as MySQL
    U->>A: POST /api/auth/login (username, password)
    A->>D: Find active user
    A->>A: Check BCrypt password hash
    A-->>U: JWT (12 hours) and user details
    U->>A: Request with Authorization: Bearer token
    A->>A: Check signature and expiry
    A->>D: Check user is active and token version matches
    A-->>U: Response
```

- The token contains the user ID, token version, issue time and expiry time. It contains no private information.
- The role is read from the database on each request, so permission changes apply immediately.
- `users.token_version` increases on logout, password reset or deactivation. Existing tokens for that user then stop working.
- Tokens are signed with HS256, using a random secret of at least 32 bytes.
- The frontend keeps the token in `sessionStorage`. Closing the tab ends the login on that tab.
- The backend keeps no login session. CSRF protection is disabled because the token is sent in a header, not a cookie.
- Repeated failed passwords, at login or discount approval, are temporarily blocked: 5 failures lock that username for 5 minutes.
- Passwords and tokens are never written to logs.
- On first start, `OwnerBootstrap` creates the owner from environment variables if no owner exists (AUTH-3).

### 3.2 API permissions

Everything under `/api` requires a JWT, except login. `SecurityConfig` denies by default, and owner-only methods also use `@PreAuthorize("hasRole('OWNER')")`.

| Endpoint | Public | Cashier | Owner |
|---|---|---|---|
| `POST /api/auth/login` | Yes | Yes | Yes |
| `POST /api/auth/logout`, `GET /api/auth/me` | No | Yes | Yes |
| `GET /api/categories`, `/api/items`, `/api/items/{id}`, `/api/items/{id}/image`, `/api/variants/{id}/image`, `/api/extras` | No | Yes, without costs | Yes |
| Create or edit categories, items, item and variant photos, and extras | No | No | Yes |
| Variant and extra recipes: view and edit | No | No | Yes |
| `GET /api/settings`, `/api/settings/image` | No | Yes | Yes |
| `PUT /api/settings`, `PUT, DELETE /api/settings/image` | No | No | Yes |
| Customers: all endpoints | No | Yes | Yes |
| Orders: check stock, create, list, view | No | Yes, without costs | Yes |
| `POST /api/orders/{id}/cancel` | No | No | Yes |
| Ingredients, purchases and stock adjustments: all endpoints | No | No | Yes |
| Users: all endpoints | No | No | Yes |
| Reports: all endpoints | No | No | Yes |

**Keeping costs private:** cashiers and owners receive different response DTOs where costs are involved, for example `OrderResponse` and `OrderOwnerResponse`. Cost fields do not exist in the cashier version. The stock check tells cashiers only which ingredients are short.

### 3.3 Owner approval of large discounts

If a cashier's discount is above the limit (ORD-14):

1. The app asks for the owner's username and password.
2. It sends them once, inside the order request. They are not saved in the browser.
3. The server checks that they belong to an active owner and saves the owner's ID in `discount_approved_by`.
4. The cashier stays signed in, and no owner token is created.

A wrong approval password returns 422, not 401, because 401 would sign the cashier out.

### 3.4 CORS

During development, the frontend (`http://localhost:5173`) and backend (`http://localhost:8080`) have different addresses, so the browser needs CORS permission.

- `CorsConfig` allows only the addresses in `APP_CORS_ALLOWED_ORIGINS`. The `*` wildcard is not used.
- Allowed methods are `GET`, `POST`, `PUT` and `OPTIONS`. Allowed headers are `Authorization` and `Content-Type`.
- Cookies are not allowed, because they are not needed.
- CORS is enabled in `SecurityConfig`, so browser preflight requests are answered before the JWT check.
- In production, Spring Boot also serves the React app. Both share one address, so the allowed list is empty.

## 4. Frontend

### 4.1 Folders

```text
Jinadasa-pos/src/
├── main.jsx
├── App.jsx              Providers and routes
├── index.css            Tailwind and theme colours
├── pages/               One folder per page area
│   ├── auth/            LoginPage
│   ├── home/            HomePage
│   ├── welcome/         WelcomePage
│   ├── orders/          NewOrderPage, OrdersPage, OrderDetailsPage
│   ├── customers/       CustomersPage, CustomerDetailsPage
│   ├── items/           ItemsPage, ItemFormPage, ExtrasPage
│   ├── ingredients/     IngredientsPage, IngredientDetailsPage, PurchasesPage
│   ├── reports/         LowStockPage, RevenueReportPage, DishReportPage
│   ├── settings/        SettingsPage, UsersPage
│   └── errors/          NotFoundPage, AccessDeniedPage
├── components/
│   ├── ui/              shadcn/ui components
│   ├── common/          DataTable, FormField, ConfirmDialog, MoneyText,
│   │                    PageHeader, StatusBadge, LoadingState, EmptyState
│   ├── layout/          AppLayout, Sidebar, TopBar
│   ├── orders/          ItemGrid, VariantPicker, ExtrasPicker, OrderCart,
│   │                    DiscountDialog, OwnerApprovalDialog, PaymentDialog
│   ├── bill/            Bill, PrintBillButton
│   ├── customers/       CustomerPicker, CustomerForm
│   ├── inventory/       RecipeEditor, PurchaseForm, AdjustmentDialog
│   └── reports/         PeriodPicker, SummaryCards, RevenueTable
├── api/                 axiosClient.js and one file per API area
├── context/             AuthContext, CartContext
├── hooks/               useAuth, useCart, useApi
├── routes/              AppRoutes, ProtectedRoute, OwnerRoute
├── validation/          Yup rules for each form
└── lib/                 utils.js (shadcn), format.js, units.js
```

- **Pages** load data and arrange components. They are not reused.
- **Reusable components** receive data through props. Those in `ui` and `common` never call the API.
- Only files in `api/` use Axios.
- shadcn/ui is set to JavaScript with `"tsx": false` in `components.json`. The `@` shortcut points to `src`.

### 4.2 Pages and routes

| Route | Page | Access |
|---|---|---|
| `/login` | Login | Public |
| `/orders/new` | New order, the cashier's first page | All users |
| `/orders`, `/orders/:id` | Order list, and details with reprint | All users |
| `/customers`, `/customers/:id` | Customers and their history | All users |
| `/` | Home, the owner's first page. Cashiers are sent to `/orders/new` | Owner |
| `/items`, `/items/new`, `/items/:id` | Items, variants and recipes | Owner |
| `/extras` | Extras and recipes | Owner |
| `/ingredients`, `/ingredients/:id` | Stock levels, adjustments and history | Owner |
| `/purchases` | Purchases | Owner |
| `/reports/low-stock`, `/reports/revenue`, `/reports/by-dish` | Reports | Owner |
| `/welcome` | Introduction to the hotel, opened from the logo | All |
| `/settings`, `/settings/users` | Hotel details, discount limit and users | Owner |

`ProtectedRoute` checks that the user is signed in, and `OwnerRoute` checks the role. These only improve navigation. The backend enforces the real permissions.

### 4.3 API calls

`axiosClient.js` is the only Axios instance:

- The base address comes from `VITE_API_BASE_URL`.
- **Before each request:** it adds the `Authorization` header if a token exists.
- **After a 401:** it clears the token and opens the login page, except when the login request itself failed.
- **Other errors:** it converts them to one format containing `code`, `message` and `fieldErrors`.
- Requests that change data are never retried automatically.

### 4.4 Forms and state

- **Forms:** Formik manages values and submission, and Yup checks them. The shared `FormField` component connects Formik to the shadcn inputs. `fieldErrors` from the backend are shown beside the matching inputs.
- **Login state:** `AuthContext` holds the current user and token.
- **Current order:** `CartContext` uses a reducer for lines, extras, customer, order type and discount. It is cleared after a successful order.
- **Server data:** pages load it using `useApi`, which provides loading and error states. No separate state library is needed.
- **Totals:** the browser shows estimated totals. The bill always uses the totals returned by the server.

### 4.5 Printing bills

After an order is saved, `Bill` displays the server's response and `window.print()` opens the print window. Print-only CSS sets an 80 mm page and hides everything else. If printing fails, the order is already saved and can be reprinted from its details page.

## 5. Database

### 5.1 Relationships

```mermaid
erDiagram
    CATEGORIES ||--o{ ITEMS : contains
    ITEMS ||--|{ ITEM_VARIANTS : has
    ITEMS ||--o{ ITEM_EXTRAS : allows
    EXTRAS ||--o{ ITEM_EXTRAS : "used by"
    ITEM_VARIANTS ||--o{ RECIPE_LINES : uses
    EXTRAS ||--o{ RECIPE_LINES : uses
    INGREDIENTS ||--o{ RECIPE_LINES : "part of"
    INGREDIENTS ||--o{ PURCHASES : bought
    INGREDIENTS ||--o{ STOCK_MOVEMENTS : changes
    INGREDIENTS ||--o{ COST_CORRECTIONS : corrected
    CUSTOMERS |o--o{ ORDERS : places
    USERS ||--o{ ORDERS : creates
    ORDERS ||--|{ ORDER_LINES : contains
    ITEM_VARIANTS ||--o{ ORDER_LINES : "sold as"
    ORDER_LINES ||--o{ ORDER_LINE_EXTRAS : has
    EXTRAS ||--o{ ORDER_LINE_EXTRAS : "sold as"
    ORDER_LINES ||--o{ ORDER_LINE_INGREDIENTS : consumed
    INGREDIENTS ||--o{ ORDER_LINE_INGREDIENTS : "used in"
    ORDERS |o--o{ STOCK_MOVEMENTS : causes
    PURCHASES |o--o{ STOCK_MOVEMENTS : causes
```

`settings` and `bill_counter` each hold one row and stand alone. Fields are listed in spec section 7.4. This design adds:

- `users.token_version`, to end logins (section 3.1)
- `bill_counter`, to give bill numbers in order without gaps

### 5.2 Rules

| Data | Column type |
|---|---|
| Money | `DECIMAL(12,2)` |
| Quantities in g, ml or pieces | `DECIMAL(14,3)` |
| Average and unit cost | `DECIMAL(16,6)` |
| Dates with time | `DATETIME(3)`, in Sri Lanka time |
| Status and type fields | `VARCHAR`, using enum names |

- **Unique:** username, customer phone (digits only), bill number, order request key, and variant name within an item.
- **Indexes:** order completed time with status, order customer, and movement ingredient with time.
- **Database check:** a recipe line belongs to either a variant or an extra, never both.
- Tables use InnoDB and `utf8mb4`.
- Only Flyway changes the tables. Hibernate uses `ddl-auto=validate`. A migration that has been used is never edited; a new one is added.
- Records with history are deactivated, not deleted.

## 6. Completing an order

This is the most important operation, because the order, stock and bill must always agree.

```mermaid
sequenceDiagram
    participant U as React app
    participant O as OrderServiceImpl
    participant P as PricingService
    participant S as StockService
    participant D as MySQL
    U->>O: Stock check
    O-->>U: Names of any short ingredients (warning only)
    U->>O: Create order with request key
    O->>D: Look for an existing order with this key
    alt Key already used
        O-->>U: Return the existing order
    else New order
        Note over O,D: One transaction
        O->>D: Load active variants, extras and recipes
        O->>D: Lock ingredients in ID order
        O->>P: Calculate total, discount and cost
        O->>O: Check discount limit and cash received
        O->>D: Lock counter and take bill number
        O->>D: Save order with copied names, prices and costs
        O->>S: Reduce stock and save movements
        O->>D: Commit
        O-->>U: Saved order, ready to print
    end
```

- The app creates one request key (UUID) per checkout and reuses it if the user tries again. If two identical requests arrive together, the unique key stops the second, and the server returns the first order.
- The request contains IDs, quantities, discount and payment. It never contains trusted prices or totals.
- If a price changed after the item was added, the server rejects the order with a "price changed" message, so the customer is never charged an unexpected amount. The app sends the total it displayed for this comparison.
- Ingredients are always locked in ID order, so two orders cannot block each other.
- Low stock never stops a sale (ORD-8).
- Any failure undoes everything, including the bill number.

**Cancelling** locks the order first, checks that it is not already cancelled, then returns the ingredients saved in `order_line_ingredients`. It does not use the current recipe, which may have changed.

**Reports** use only the prices and costs saved with completed orders. Grouping and totals are calculated by database queries, not by loading every order.

## 7. Configuration

| Variable | Used by | Purpose |
|---|---|---|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Backend | Database connection |
| `JWT_SECRET` | Backend | Signs tokens |
| `JWT_EXPIRY_HOURS` | Backend | Default 12 |
| `APP_CORS_ALLOWED_ORIGINS` | Backend | Allowed frontend addresses |
| `OWNER_USERNAME`, `OWNER_PASSWORD` | Backend | First owner, used only once |
| `VITE_API_BASE_URL` | Frontend | `http://localhost:8080/api` in development, `/api` in production |

- Passwords and secrets are never committed. The backend does not start if `JWT_SECRET` is missing or too short.
- Values starting with `VITE_` are visible in the browser and must never contain secrets.
- The database user has access only to the POS database, and is not `root`.

**Development:** run MySQL, start the backend with `mvnw.cmd spring-boot:run`, and start the frontend with `npm run dev`.

**Production:**

1. Build the frontend with `npm run build`.
2. Copy `dist` into the backend's static files during packaging. `scripts/build-production.ps1` in the backend does steps 1 and 2.
3. Run the WAR with `java -jar`. A separate Tomcat server is not needed.
4. Set it to start with Windows and listen only on `127.0.0.1`.

`SpaConfig` returns `index.html` for page addresses such as `/orders/12`, so refreshing a page works. It never does this for `/api`. A daily `mysqldump` saves a backup to another drive, as required by the spec.

## 8. Testing

| Part | Test type | Main checks |
|---|---|---|
| `PricingService`, average cost | Unit | Every formula and example in spec section 5 |
| `ServiceImpl` classes | Unit with Mockito | Business rules and exceptions |
| Repositories and migrations | Integration with a MySQL test database | Report queries, unique keys and locks |
| Controllers | `MockMvc` | Validation, error format, and all permissions in section 3.2 |
| Checkout and cancelling | Integration | Duplicate requests, simultaneous orders, and full rollback |
| React components | Vitest and Testing Library | Cart, forms and protected routes |
| Whole system | Manual | Acceptance checks in spec section 9, including the printer |

Database tests use MySQL, not an in-memory database, because locking and decimal behaviour can differ.

## 9. Decisions

| Decision | Reason |
|---|---|
| Packages by layer | Requested, and clear for a project of this size |
| JWT for 12 hours, no refresh token | One login per shift, and simple to build |
| Spring Security's own JWT support | No extra JWT library to maintain |
| `sessionStorage` for the token | Works across page refreshes and ends when the tab closes. A malicious script could read it, so the app must not insert raw HTML |
| Tailwind and shadcn/ui without Bootstrap | One design system with no style conflicts |
| JavaScript | Matches the existing project |
| Hand-written mappers | Easy to follow, and prevents costs being exposed by accident |
| Flyway | Every database has the same, repeatable structure |

### Differences from the spec

This document takes priority over the spec on these points:

1. **Database:** `token_version` and `bill_counter` are added to the tables in spec section 7.4.
2. **Price changes at checkout:** the server rejects an order if its total no longer matches the total shown to the cashier.
