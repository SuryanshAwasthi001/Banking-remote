# BankingLab reference app

BankingLab is a Spring Boot practice app with four REST APIs and a [browser interface](http://127.0.0.1:8083/practice.html).<br>
An instrument describes an equity or bond. A trade records a purchase or sale, and its audit entries show who changed it.<br>
A limit request needs a decision from a second user. An order can have several fills, each recording part of the requested quantity.<br>
The app stores these six kinds of records in an in-memory H2 database that resets on restart.

[Build](#build-in-powershell) · [Run](#run-and-verify) · [API examples](#api-and-json) · [Classes](#layers-and-classes) · [Configuration](#configuration)

## API and JSON

Use `http://127.0.0.1:8083` as the base URL. Send JSON with `Content-Type: application/json` and replace `{id}` with the ID returned by the create request. Click a case name for runnable HTTP examples.

| Case | Entity and API | What you can do |
| --- | --- | --- |
| [Instruments](cases/01-instruments.http) | `Instrument` at `/instruments` | POST to create, GET to list or filter with `?type=EQUITY`. GET, PUT or DELETE `/instruments/{id}` to read, replace or remove one instrument. |
| [Trade audit](cases/02-audit.http) | `Trade` and `TradeAudit` at `/trades` | POST to book. GET, PATCH or DELETE `/trades/{id}` to read, reprice or cancel. GET `/trades/{id}/audit` for the event history. |
| [Limits](cases/03-limits.http) | `LimitRequest` at `/limit-requests` | POST to submit. GET `/limit-requests/{id}` or list with GET `/limit-requests?status=PENDING`. POST `/limit-requests/{id}/decision` to review. |
| [Order fills](cases/04-fills.http) | `TradeOrder` and `Fill` at `/orders` | POST to open an order. GET `/orders/{id}` for totals. POST or GET `/orders/{id}/fills` to record or list executions. |

**Browser tip.** The address bar sends GET. Try [/instruments](http://127.0.0.1:8083/instruments) or [pending limits](http://127.0.0.1:8083/limit-requests?status=PENDING). Opening `/trades` or `/orders` directly returns 405 because those collection paths accept only POST.

### Request fields

Trade writes and limit submissions and decisions require an `X-User` header with 1–40 lowercase letters, digits, underscores or hyphens. Use different values for the requester and reviewer. The header supplies a practice identity without authenticating the user.

| Operation | Example JSON body |
| --- | --- |
| Create or replace an instrument | `{"isin":"INE009A01021","name":"Infosys","type":"EQUITY","currency":"INR"}` |
| Book a trade | `{"symbol":"INFY","side":"BUY","quantity":100,"price":1500.25}` |
| Amend a trade | `{"price":1502.50}` |
| Submit a limit | `{"counterparty":"Example Bank","amount":25000.00}` |
| Review a limit | `{"decision":"APPROVE"}` |
| Open an order | `{"symbol":"INFY","quantity":100}` |
| Record a fill | `{"executionRef":"EXEC-1","quantity":40}` |

| JSON field | Rule |
| --- | --- |
| `isin` | Unique identifier with two uppercase letters, nine uppercase letters or digits, then one digit. |
| `name` | Nonblank instrument name up to 100 characters. |
| `type` | Instrument category, either `EQUITY` or `BOND`. |
| `currency` | Three uppercase letters. |
| `symbol` | 1–12 uppercase letters, digits or periods. |
| `side` | Trade direction, either `BUY` or `SELL`. |
| `quantity` | Positive integer. A fill cannot exceed the remaining order quantity. |
| `price` | Positive trade price with up to 15 integer digits and four decimal places. |
| `counterparty` | Nonblank name of the party requesting a limit, up to 40 characters. |
| `amount` | Positive limit with up to 16 integer digits and two decimal places. |
| `decision` | Either `APPROVE` or `REJECT`. The first decision is final. |
| `executionRef` | Nonblank reference up to 40 characters. Repeating it on the same order with the same quantity is safe. Changing the quantity returns 409. |

### Response fields

| JSON field | Meaning |
| --- | --- |
| `id` | Generated record identifier for subsequent requests. |
| `status` | Trades are `BOOKED` or `CANCELLED`. Limits are `PENDING`, `APPROVED` or `REJECTED`. Orders are `OPEN`, `PARTIALLY_FILLED` or `FILLED`. |
| `action`, `actor`, `occurredAt` | Audit event (`CREATE`, `AMEND` or `CANCEL`), user and timestamp. |
| `oldPrice`, `newPrice` | Prices before and after an event. The old price is null at creation and the new price is null at cancellation. |
| `requestedBy`, `reviewedBy` | Users who submitted and decided a limit. The reviewer is null while pending. |
| `filledQuantity`, `remainingQuantity` | Units executed and units still available. Filling 40 of 100 leaves 60. |

## Layers and classes

The [Java source](reference/src/main/java/dev/practice/banking/) groups classes by feature. To trace a request, follow `POST /instruments` from `InstrumentController` through `InstrumentService` to `InstrumentRepository`. The repository saves an `Instrument`, and the service returns an `InstrumentView` with the generated ID.

### Startup and errors

Spring Boot starts the app and shared handlers translate exceptions into HTTP responses.

- [`BankingApplication`](reference/src/main/java/dev/practice/banking/BankingApplication.java) — Starts Spring Boot and scans the banking packages for components.
- [`Problems`](reference/src/main/java/dev/practice/banking/common/Problems.java) — Defines Missing (404), Forbidden (403) and Conflict (409) exceptions for business rules.
- [`ApiErrors`](reference/src/main/java/dev/practice/banking/common/ApiErrors.java) — Returns ProblemDetail responses and maps optimistic locking and H2 duplicate keys to 409.

### Controller layer

Controllers read paths, headers and JSON, validate requests and choose HTTP response codes.

- [`InstrumentController`](reference/src/main/java/dev/practice/banking/instrument/InstrumentController.java) — Creates, reads, lists, replaces and deletes instruments.
- [`TradeController`](reference/src/main/java/dev/practice/banking/trade/TradeController.java) — Reads X-User for trade changes and exposes the audit history.
- [`LimitController`](reference/src/main/java/dev/practice/banking/limit/LimitController.java) — Accepts submissions and decisions and requires a status when listing requests.
- [`OrderController`](reference/src/main/java/dev/practice/banking/orders/OrderController.java) — Returns 201 for a new fill and 200 for a replay of the same fill.

### Request layer

Input records describe and validate JSON before the service runs.

- [`InstrumentInput`](reference/src/main/java/dev/practice/banking/instrument/InstrumentInput.java) — Validates the ISIN format, name, type and currency.
- [`TradeInput`](reference/src/main/java/dev/practice/banking/trade/TradeInput.java) — Validates a new trade. Amendment accepts only the replacement price.
- [`LimitInput`](reference/src/main/java/dev/practice/banking/limit/LimitInput.java) — Validates the counterparty and amount. Review requires a decision.
- [`OrderInput`](reference/src/main/java/dev/practice/banking/orders/OrderInput.java) — Validates symbol and quantity. Execution requires an execution reference and quantity.

### Service layer

Services run business operations inside transactions and convert stored data to response records.

- [`InstrumentService`](reference/src/main/java/dev/practice/banking/instrument/InstrumentService.java) — Loads, filters and saves instruments and reports missing IDs.
- [`TradeService`](reference/src/main/java/dev/practice/banking/trade/TradeService.java) — Writes trade changes and audit entries together and skips unchanged prices and repeated cancellations.
- [`LimitService`](reference/src/main/java/dev/practice/banking/limit/LimitService.java) — Submits requests, lists them by status and delegates the review to the entity.
- [`OrderService`](reference/src/main/java/dev/practice/banking/orders/OrderService.java) — Locks the order before checking prior fills. FillResult carries the current order and whether a new fill was created.

### Entity layer

Each JPA entity represents a stored record and holds the rules for changing its state.

- [`Instrument`](reference/src/main/java/dev/practice/banking/instrument/Instrument.java) — Stores an equity or bond with a unique ISIN and supports replacing its details.
- [`Trade`](reference/src/main/java/dev/practice/banking/trade/Trade.java) — Stores a booked trade, uses a version to detect concurrent changes and blocks changes after cancellation.
- [`TradeAudit`](reference/src/main/java/dev/practice/banking/trade/TradeAudit.java) — Links one event to one trade and records the actor, time and price change.
- [`LimitRequest`](reference/src/main/java/dev/practice/banking/limit/LimitRequest.java) — Allows one decision by someone other than the requester and uses a version to detect competing reviews.
- [`TradeOrder`](reference/src/main/java/dev/practice/banking/orders/TradeOrder.java) — Tracks filled quantity, calculates remaining quantity and status, and rejects overfills.
- [`Fill`](reference/src/main/java/dev/practice/banking/orders/Fill.java) — Stores one execution linked to an order with a unique reference within that order.

### Repository layer

Spring Data JPA implements these interfaces to read and write the H2 database.

- [`InstrumentRepository`](reference/src/main/java/dev/practice/banking/instrument/InstrumentRepository.java) — Lists all instruments or filters by type in ascending ID order.
- [`TradeRepository`](reference/src/main/java/dev/practice/banking/trade/TradeRepository.java) — Saves trades and looks them up by ID.
- [`TradeAuditRepository`](reference/src/main/java/dev/practice/banking/trade/TradeAuditRepository.java) — Reads one trade's audit events in ascending ID order.
- [`LimitRepository`](reference/src/main/java/dev/practice/banking/limit/LimitRepository.java) — Finds requests matching a status in ascending ID order.
- [`OrderRepository`](reference/src/main/java/dev/practice/banking/orders/OrderRepository.java) — Loads orders and provides a write lock for processing fills.
- [`FillRepository`](reference/src/main/java/dev/practice/banking/orders/FillRepository.java) — Finds a previous execution by order and reference and lists fills in ID order.

### Response layer

View records map entities to the JSON fields returned to clients.

- [`InstrumentView`](reference/src/main/java/dev/practice/banking/instrument/InstrumentView.java) — Returns the generated ID and four instrument fields.
- [`TradeView`](reference/src/main/java/dev/practice/banking/trade/TradeView.java) — Returns the trade ID, booking details and current status.
- [`AuditView`](reference/src/main/java/dev/practice/banking/trade/AuditView.java) — Returns the action, actor, event time and before and after prices.
- [`LimitView`](reference/src/main/java/dev/practice/banking/limit/LimitView.java) — Returns the amount, counterparty, requester, reviewer, status and ID.
- [`OrderView`](reference/src/main/java/dev/practice/banking/orders/OrderView.java) — Returns order totals and status. FillView returns one execution reference and quantity.

### Tests

These tests check startup, HTTP behavior and transaction safety.

- [`BankingApplicationTests`](reference/src/test/java/dev/practice/banking/BankingApplicationTests.java) — Checks that the Spring application context starts.
- [`ApiCheck`](reference/src/test/java/dev/practice/banking/ApiCheck.java) — Provides shared MockMvc helpers for JSON requests, user headers and generated IDs.
- [`InstrumentCheck`](reference/src/test/java/dev/practice/banking/InstrumentCheck.java) — Checks instrument operations, filters, duplicate ISINs, bad input and missing IDs.
- [`TradeAuditCheck`](reference/src/test/java/dev/practice/banking/TradeAuditCheck.java) — Checks history, actor validation, price changes and repeated cancellations.
- [`LimitCheck`](reference/src/test/java/dev/practice/banking/LimitCheck.java) — Checks review permissions, final decisions, validation and status filters.
- [`OrderCheck`](reference/src/test/java/dev/practice/banking/OrderCheck.java) — Checks partial and full fills, replays, invalid requests and overfills.
- [`TransactionTest`](reference/src/test/java/dev/practice/banking/TransactionTest.java) — Checks rollback after an audit failure and competing reviewers and fills.

## Configuration

The [application properties](reference/src/main/resources/application.properties) control the server, persistence and error responses.

| Property | Effect |
| --- | --- |
| `spring.application.name=banking-practice` | Sets the name shown in application logs. |
| `server.address=127.0.0.1` | Accepts connections only from the local machine. |
| `server.port=8083` | Sets the default HTTP port for the browser and API. |
| `spring.jpa.hibernate.ddl-auto=create-drop` | Creates the schema at startup and drops it at shutdown. |
| `spring.jpa.open-in-view=false` | Keeps the JPA session from staying open through response rendering. |
| `spring.mvc.problemdetails.enabled=true` | Enables structured error responses for supported Spring MVC exceptions. |

| File or setting | Purpose |
| --- | --- |
| [pom.xml](reference/pom.xml) | Selects Java 21 and Spring Boot 4.2.1 and declares Web MVC, validation, JPA, H2 and test dependencies. |
| `spring-boot-maven-plugin` | Packages the app and dependencies into an executable JAR. |
| `maven-surefire-plugin` | Runs test classes ending in `Check`, `Test` or `Tests` during the build. |
| [Wrapper properties](reference/.mvn/wrapper/maven-wrapper.properties) | Pins Maven 3.9.11 and the SHA-256 checksum for its download. |
| [Mockito configuration](reference/src/test/resources/mockito-extensions/org.mockito.plugins.MockMaker) | Selects the subclass mock maker for tests. |
| [practice.html](reference/src/main/resources/static/practice.html) | Provides the browser interface for sending requests and inspecting responses. |
| [HTTP case files](cases/) | Set `@base` to the running server and reuse the returned IDs in later steps. |

## Build in PowerShell

Open a terminal at the repository root. On the original machine the project is
at `D:\springboot_caseStudies\BankingLab`. Use your own JDK 21 path if different.

```powershell
Set-Location .\reference
$env:JAVA_HOME = 'C:\Program Files\JetBrains\IntelliJ IDEA 2024.2\jbr'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd -version
.\mvnw.cmd clean package
```

Check that Maven reports Java 21 and the build ends with BUILD SUCCESS.
The first build needs internet access. The wrapper scripts and
`.mvn/wrapper/maven-wrapper.properties` download Maven 3.9.11.
Keep these files with `pom.xml`, `src/main` and `src/test`.

## Run and verify

From the same terminal in `reference`, start the packaged application.

```powershell
java -jar .\target\banking-reference-1.0.0.jar --server.port=8083
```

Open the [Banking API lab](http://127.0.0.1:8083/practice.html) and select
a case. Click **Send request**, then **Next step** to continue. For a quick
check in another PowerShell window, run the following command.

```powershell
curl.exe -i http://127.0.0.1:8083/instruments
```

Expect HTTP 200 and an empty list on a fresh database. The [case files](cases/)
also target port 8083. Use the IDs returned by the POST requests.

Press Ctrl+C in the server terminal to stop it before rebuilding.
Restarting clears the in-memory data. If port 8083 is busy, identify its
owner before starting another instance.

```powershell
Get-NetTCPConnection -LocalPort 8083 -State Listen | Select-Object OwningProcess
```
