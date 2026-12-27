# 03 / Counterparty limit approval

**45 minutes** · Maker-checker rules and state changes

An analyst proposes an exposure limit for a counterparty. A different employee must approve or reject it. Build the request workflow and a queue of pending decisions.

## Data model

**LimitRequest**  
id, counterparty, amount, requestedBy, reviewedBy, status

**Transitions**  
Start in PENDING. An APPROVE decision sets APPROVED. A REJECT decision sets REJECTED. Both outcomes are final.

The practice header `X-User` must match `[a-z0-9_-]{1,40}`. Real services should use authenticated identities.

Require X-User on writes. Use a nonblank counterparty of at most 40 characters. The amount is in INR and has up to two decimal places. Only record the decision.

## Endpoint contract

| Method | Route | Expected result |
|---|---|---|
| POST | `/limit-requests` | 201. Save the maker and start in PENDING. |
| GET | `/limit-requests/{id}` | 200 with the request and current status. |
| GET | `/limit-requests?status=PENDING` | 200. Filter by the supplied status. |
| POST | `/limit-requests/{id}/decision` | 200. Store the reviewer and final status. |

Return 400 for invalid input and 404 for an unknown ID. Use a numeric, server-generated ID. Return JSON from every successful call except DELETE.

Allow up to 16 integer digits. Return the pending requests in increasing ID order. Require a status filter on the list endpoint.

## Example requests

Open [03-limits.http](03-limits.http) for full headers, bodies and expected results. Replace ID 1 with the ID returned by POST.

```text
POST /limit-requests    |    X-User: asha
{"counterparty":"CP-42","amount":250000.00}
POST /limit-requests/1/decision    |    X-User: ravi    |    {"decision":"APPROVE"}
```

## Demonstrate the following

1. Submit as asha. Try approving and rejecting as asha. Both attempts must return 403, and the request must stay PENDING.
2. Approve as ravi. Verify the maker and reviewer, and ensure the request leaves the pending list. Another decision must return 409.
3. Reject a different request and list REJECTED items. Missing actors, missing decisions and nonpositive amounts must return 400.

## Interview follow-up

Two reviewers load the same pending request and submit opposite decisions. How would you guarantee that only one decision is committed?

## Check your work

From `starter` run `./mvnw "-Dtest=LimitCheck" test`. In PowerShell use `.\mvnw.cmd "-Dtest=LimitCheck" test`. The five API checks exercise the main contract. Discuss races and injection of failures after the core flow works.
