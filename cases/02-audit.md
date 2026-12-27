# 02 / Trade audit trail

**50 minutes** · Transaction boundaries and history

A trader corrects a booked price. Operations must see the old price, new price, actor and time for every change. Keep cancelled trades available for review.

## Data model

**Trade**  
id, symbol, side (BUY or SELL), quantity, price, status (BOOKED or CANCELLED)

**TradeAudit**  
id, tradeId, action, actor, occurredAt, oldPrice, newPrice. A trade can have many events.

Symbols must match `[A-Z0-9.]{1,12}`.

The practice header `X-User` must match `[a-z0-9_-]{1,40}`. Real services should use authenticated identities.

Require X-User on writes. Use a positive integer quantity and a positive BigDecimal price with up to four decimal places. Use null for the absent price on creation or cancellation.

## Endpoint contract

| Method | Route | Expected result |
|---|---|---|
| POST | `/trades` | 201 with a BOOKED trade. Record CREATE. |
| GET | `/trades/{id}` | 200 with the current trade, even if cancelled. |
| PATCH | `/trades/{id}` | 200 with the revised price. Record AMEND. |
| DELETE | `/trades/{id}` | 204. Mark CANCELLED and record CANCEL. |
| GET | `/trades/{id}/audit` | 200 with events in creation order. |

Return 400 for invalid input and 404 for an unknown ID. Use a numeric, server-generated ID. Return JSON from every successful call except DELETE.

For CREATE use null as oldPrice. For CANCEL use null as newPrice and retain the final price on the trade. Use a server-side timestamp. The accepted price precision is 15 integer digits and 4 fractional digits.

## Example requests

Open [02-audit.http](02-audit.http) for full headers, bodies and expected results. Replace ID 1 with the ID returned by POST.

```text
POST /trades    |    X-User: asha
{"symbol":"INFY","side":"BUY","quantity":100,"price":1500.00}
PATCH /trades/1    |    X-User: ravi    |    {"price":1510.25}
```

## Demonstrate the following

1. Book at 1500.00, amend to 1510.25 and cancel. Verify three events. The middle event must identify ravi and both prices.
2. Cancel again. Expect 204 and no extra row. An amendment after cancellation must return 409. An unchanged price adds no entry.
3. Force an audit insert to fail. Verify that the original trade and history are unchanged. Keep writes in one database transaction.

## Interview follow-up

Would createdBy and lastModifiedAt let you reconstruct three earlier prices? How would you record unsuccessful attempts if operations also needed them?

## Check your work

From `starter` run `./mvnw "-Dtest=TradeAuditCheck" test`. In PowerShell use `.\mvnw.cmd "-Dtest=TradeAuditCheck" test`. The five API checks exercise the main contract. Discuss races and injection of failures after the core flow works.
