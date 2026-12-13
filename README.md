# Java Lending Application

A Java 17 / Spring Boot 3.3 REST application implementing the Tezza lending case study. The applications customer, product, loan, billing and notification responsibilities are separated into packages within one deployable service. This keeps the assessment solution straightforward while preserving clear module boundaries.

## Technology
- Java 17+
- Spring Boot 3.3.5, Spring Web, Spring Data JPA and Jakarta Validation
- Gradle wrapper
- H2 file database; Hibernate creates and updates tables automatically
- Springdoc OpenAPI / Swagger UI
- JUnit 5, Mockito and Spring Boot Test

No external messaging broker, cloud service, Docker setup or real SMS/email credentials are required. Notifications are persisted as mock delivery records.

## Run on Windows (PowerShell)
1. Install JDK 17 or newer.
2. Extract the ZIP.
3. From the project directory run:

   ```powershell
   .\gradlew.bat bootRun
   ```

4. Run automated tests:

   ```powershell
   .\gradlew.bat clean test
   ```

On macOS/Linux use `./gradlew bootRun` and `./gradlew clean test`.

The Gradle wrapper is included. The first run may require internet access to download the configured Gradle distribution and dependencies.

## URLs
- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs
- H2 console: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:file:./data/lendingdb`
  - User: `sa`
  - Password: blank

## Core API
| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/customers` | Register a customer |
| GET | `/api/customers` | List customers |
| GET | `/api/customers/{id}` | Retrieve a customer |
| PATCH | `/api/customers/{id}/loan-limit?amount=50000` | Update credit limit |
| PATCH | `/api/customers/{id}/billing-cycle?dayOfMonth=15` | Set or clear the common monthly billing day |
| GET | `/api/customers/{id}/financial-history` | Loan and repayment summary |
| POST | `/api/products` | Create a loan product |
| GET | `/api/products` | List products |
| GET | `/api/products/{id}` | Retrieve a product |
| PUT | `/api/products/{id}` | Update a product |
| POST | `/api/loans` | Create a loan |
| GET | `/api/loans` | List loans |
| GET | `/api/loans/{id}` | Retrieve a loan |
| GET | `/api/loans/{id}/installments` | View installment schedule |
| PATCH | `/api/loans/{id}/disburse` | Disburse a created loan |
| PATCH | `/api/loans/{id}/cancel` | Cancel before disbursement, subject to grace policy |
| POST | `/api/loans/{id}/repayments` | Record a repayment |
| GET | `/api/loans/{id}/repayments` | Repayment history |
| PATCH | `/api/loans/{id}/write-off` | Write off an overdue loan |
| POST | `/api/admin/sweeps/overdue?asOf=2026-12-20` | Run overdue sweep |
| GET | `/api/billing/customers/{id}/statement` | Consolidated outstanding obligations across a customer's loans |
| GET | `/api/notifications` | List mock notifications |
| GET | `/api/notifications/customer/{id}` | List a customer's notifications |

Notification configuration:
- `POST /api/notification-config/templates` creates an event/channel message template.
- `GET /api/notification-config/templates` lists templates.
- `POST /api/notification-config/rules` creates an event/channel delivery rule, optionally scoped to `productId` and `customerSegment`.
- `GET /api/notification-config/rules` lists rules.
- `PUT /api/notification-config/customers/{customerId}/preferences/{channel}?enabled=true` sets a channel preference.

## Example workflow

### 1. Create customer
`POST /api/customers`
```json
{"firstName":"John","lastName":"Kamau","email":"john@example.com","phoneNumber":"+254712345678","loanLimit":50000,"billingDayOfMonth":15,"customerSegment":"RETAIL"}
```

### 2. Create product
`POST /api/products`
```json
{"name":"Quick Cash 30","minAmount":500,"maxAmount":20000,"interestRate":10,"tenure":30,"tenureType":"DAYS","serviceFeeType":"PERCENTAGE","serviceFeeValue":2,"dailyFeeRate":0.5,"lateFeeAmount":200,"daysAfterDueBeforeFees":3,"maxInstallments":3,"serviceFeeTiming":"AT_ORIGINATION","cancellationGracePeriodDays":2}
```
`serviceFeeTiming` accepts `AT_ORIGINATION` or `POST_DISBURSEMENT`. `cancellationGracePeriodDays` controls the permitted cancellation window while the loan is still `CREATED`.

### 3. Create loan
`POST /api/loans`
```json
{"customerId":1,"productId":1,"amount":10000,"structure":"INSTALLMENT","numberOfInstallments":3}
```

### 4. Disburse
`PATCH /api/loans/1/disburse`

### 5. Record repayment
`POST /api/loans/1/repayments`
```json
{"amount":1000,"referenceNumber":"PAY-001"}
```

### 6. View consolidated obligations
`GET /api/billing/customers/1/statement`

A customer's optional `billingDayOfMonth` can be set on the customer record to align generated installment dates to a common monthly billing day (1–28). When unset, each loan retains its own calculated due dates. The statement aggregates unpaid installments across the customer's active loans.

## Business rules and assumptions
- Interest is flat for the loan: principal × configured interest rate / 100.
- Service fee is fixed or a percentage of principal and is applied at origination or disbursement according to product configuration.
- Customer exposure includes principal for `CREATED` loans and outstanding balances for `OPEN` / `OVERDUE` loans.
- Installment repayments are allocated in due-date order after accrued late and daily fees. Loan-level balance includes principal, interest and fees.
- Repayment reference numbers are unique per loan; the database unique constraint is the final duplicate guard.
- Daily and late fee eligibility is product-configurable. The overdue sweep records the number of daily-fee days already billed to avoid charging the same day twice.
- The scheduled sweep runs daily using the configured cron and `Africa/Nairobi` timezone by default; it can also be run manually.
- Notifications are event-driven and stored as mock EMAIL/SMS/PUSH records. EMAIL and SMS are enabled by default; PUSH can be enabled by a rule. Customer preferences can disable individual channels. Templates support `{{customerId}}`, `{{loanId}}` and `{{message}}`. Rules can be scoped to a product and/or customer segment; the most specific matching rule is used. Set `customerSegment` when registering a customer to enable segment-specific rules.
- Consolidated billing is exposed as a customer statement aggregating outstanding installments. This is not a separate invoicing/payment processor.
- H2 is file-backed. Hibernate `ddl-auto=update` creates/updates tables at startup. `database/schema.sql` documents the additional schema; `database/data.sql` contains optional sample records.
- Authentication, real payment rails and external email/SMS/push integrations are outside the stated assessment scope.

## Tests
Run `./gradlew clean test` (Windows: `gradlew.bat clean test`). The tests cover loan status/balance invariants, installment balance calculations, product validation and loan eligibility checks. Extend the suite when changing business rules.
