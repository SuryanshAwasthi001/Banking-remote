# 04 / Order fills and retries

**60 minutes** · One-to-many records and idempotency

An order for 100 shares can execute in smaller pieces called fills. The venue sometimes resends an execution. Store each fill once and return the remaining quantity.

## Data model

**TradeOrder**  
id, symbol, quantity, filledQuantity. Return remainingQuantity and status with every order view.

**Fill**  
id, orderId, executionRef, quantity. A reference must be unique within one order. Different orders may reuse it.

Symbols must match `[A-Z0-9.]{1,12}`.

Use positive integer quantities and a nonblank executionRef of at most 40 characters. A successful fill response contains the order view. The remaining quantity can never be negative.

## Endpoint contract

| Method | Route | Expected result |
|---|---|---|
| POST | `/orders` | 201. Create an OPEN order with zero filled. |
| GET | `/orders/{id}` | 200. Return totals and current status. |
| POST | `/orders/{id}/fills` | 201 for a new fill, 200 for an exact replay. |
| GET | `/orders/{id}/fills` | 200. List fills in insertion order. |

Return 400 for invalid input and 404 for an unknown ID. Use a numeric, server-generated ID. Return JSON from every successful call except DELETE.

## Example requests

Open [04-fills.http](04-fills.http) for full headers, bodies and expected results. Replace ID 1 with the ID returned by POST.

```text
POST /orders    |    {"symbol":"INFY","quantity":100}
POST /orders/1/fills    |    {"executionRef":"E1","quantity":40}
POST /orders/1/fills    |    {"executionRef":"E2","quantity":60}
```

## Demonstrate the following

1. Fill 40 of 100. Expect PARTIALLY_FILLED with 60 remaining. Try another 61 and expect 409. Confirm that only one fill exists.
2. Fill the last 60. Expect FILLED and zero remaining. Replay the same E2 request. Return 200 with the current order and keep two fills.
3. Reuse E2 with 55 units. Return 409. If two new fills of 70 arrive together on a fresh order for 100, at most one may succeed.

## Interview follow-up

Which check should run first when a duplicate fill reaches an already filled order? How would you stop simultaneous fills from exceeding the order quantity?

## Check your work

From `starter` run `./mvnw "-Dtest=OrderCheck" test`. In PowerShell use `.\mvnw.cmd "-Dtest=OrderCheck" test`. The five API checks exercise the main contract. Discuss races and injection of failures after the core flow works.
