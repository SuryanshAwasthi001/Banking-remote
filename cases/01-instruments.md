# 01 / Instrument master

**35 minutes** · CRUD, validation and unique keys

A trading desk needs a catalogue of securities. Build a REST API to register, read, replace and delete an instrument. Let users filter the catalogue by instrument type.

## Data model

**Instrument**  
id, isin, name, type, currency

**Constraints**  
Unique ISIN, a nonblank name of up to 100 characters, EQUITY or BOND, and a three-letter uppercase currency code.

Use the simplified ISIN pattern [A-Z]{2}[A-Z0-9]{9}[0-9]. Skip checksum validation. This exercise has no dependent trades.

## Endpoint contract

| Method | Route | Expected result |
|---|---|---|
| POST | `/instruments` | 201 with the new instrument and its ID. |
| GET | `/instruments/{id}` | 200 with the stored record, or 404. |
| GET | `/instruments?type=BOND` | 200 with an array. Omit type to list all. |
| PUT | `/instruments/{id}` | 200 with all four input fields replaced. |
| DELETE | `/instruments/{id}` | 204 with an empty body. Remove the row. |

Return 400 for invalid input and 404 for an unknown ID. Use a numeric, server-generated ID. Return JSON from every successful call except DELETE.

## Example requests

Open [01-instruments.http](01-instruments.http) for full headers, bodies and expected results. Replace ID 1 with the ID returned by POST.

```text
POST /instruments
{"isin":"INE009A01021","name":"Infosys","type":"EQUITY","currency":"INR"}
```

## Demonstrate the following

1. Create the example, rename it to Infosys Ltd with PUT, then GET the same ID. The new name should be visible.
2. Submit the same ISIN twice. The second POST must return 409. A blank name or invalid instrument type must return 400.
3. List bonds and verify the equity is absent. Delete the equity and read the same ID again. Expect 404.

## Interview follow-up

Two clients both check for an ISIN before either saves it. Where would you enforce uniqueness, and which HTTP status should the losing request receive?

## Check your work

From `starter` run `./mvnw "-Dtest=InstrumentCheck" test`. In PowerShell use `.\mvnw.cmd "-Dtest=InstrumentCheck" test`. The five API checks exercise the main contract. Discuss races and injection of failures after the core flow works.
