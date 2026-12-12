# CareRelay

CareRelay is a home-care desk. A coordinator keeps a short list of people, opens an incident when someone needs help getting through the day, schedules a caregiver for a time window, and can ask a dispatcher for a ride to a named destination. The board tracks who is assigned, who is on the way, and whether the destination has been confirmed. It is an operations desk for visits and transfers.

## Status rules

An incident opens as `OPEN`. The first assigned visit or the first accepted transfer moves it to `IN_PROGRESS`.

A visit starts as `REQUESTED`. Assigning a caregiver sets the username and moves the visit to `ASSIGNED`. That assignment is rejected with `CAREGIVER_ALREADY_BOOKED` when the same caregiver already has an `ASSIGNED` or `EN_ROUTE` visit whose window overlaps. Windows that only touch at an endpoint do not overlap: a visit that ends at noon does not block one that starts at noon. `depart` moves `ASSIGNED` to `EN_ROUTE`. `completeVisit` moves `EN_ROUTE` to `COMPLETED`. `cancelVisit` is allowed from `REQUESTED` or `ASSIGNED`. Any other visit transition fails with `INVALID_VISIT_STATE`.

A transfer starts as `REQUESTED`. `acceptTransfer` stores the unit code and moves it to `ACCEPTED`. `pickUp` moves `ACCEPTED` to `PICKED_UP`. `confirmDestination` sets `destinationConfirmed`. `arrive` is allowed only from `PICKED_UP` and only when the destination is confirmed. Arrival without that confirmation fails with `DESTINATION_NOT_CONFIRMED`. Any other illegal transfer transition fails with `INVALID_TRANSFER_STATE`.

`closeIncident` is allowed when the incident is `IN_PROGRESS`, every visit is `COMPLETED` or `CANCELLED`, every transfer is `ARRIVED` or `CANCELLED`, and at least one visit was completed or one transfer arrived. `cancelIncident` cancels children that are still open, including en-route visits and picked-up transfers, and leaves completed visits and arrived transfers as they are. A closed or already cancelled incident cannot be cancelled. Illegal incident transitions fail with `INVALID_INCIDENT_STATE`.

Business rule failures are HTTP 422 problem documents with a `code` property. Unknown ids are HTTP 404.

## Who can call the API

HTTP Basic is stateless. These users are created at startup with BCrypt:

| User | Password | Role |
| --- | --- | --- |
| coordinator | coordinator-secret | ROLE_COORDINATOR |
| caregiver | caregiver-secret | ROLE_CAREGIVER |
| dispatcher | dispatcher-secret | ROLE_DISPATCHER |

The coordinator can call every endpoint. A caregiver can depart and complete only the visits assigned to that same username. A dispatcher can accept a transfer, confirm the destination, mark pickup, and mark arrival. Anyone else receives HTTP 403. Swagger UI and actuator health are public.

## Run

Start MySQL 8.4 on host port 3307:

```powershell
docker compose up -d
```

The database, user, and password are all `carerelay`. The app on the host uses `localhost:3307`.

```powershell
.\mvnw.cmd spring-boot:run
```

- API base: `http://localhost:8087`
- Swagger UI: `http://localhost:8087/swagger-ui.html`
- Health: `http://localhost:8087/actuator/health`

## Examples

```powershell
curl.exe -u coordinator:coordinator-secret -H "Content-Type: application/json" -d "{\"fullName\":\"Ada Lopez\",\"streetAddress\":\"10 Oak Street\",\"phoneNumber\":\"555-0100\",\"mobility\":\"WALKING\",\"crewNote\":\"Ring twice\"}" http://localhost:8087/api/v1/people

curl.exe -u coordinator:coordinator-secret http://localhost:8087/api/v1/people/1

curl.exe -u coordinator:coordinator-secret -H "Content-Type: application/json" -d "{\"personId\":1,\"urgency\":\"SAME_DAY\",\"summary\":\"Morning check-in\"}" http://localhost:8087/api/v1/incidents

curl.exe -u coordinator:coordinator-secret "http://localhost:8087/api/v1/incidents?status=OPEN"

curl.exe -u coordinator:coordinator-secret http://localhost:8087/api/v1/incidents/1

curl.exe -u coordinator:coordinator-secret -H "Content-Type: application/json" -d "{\"windowStart\":\"2026-12-12T10:00:00\",\"windowEnd\":\"2026-12-12T12:00:00\"}" http://localhost:8087/api/v1/incidents/1/visits

curl.exe -u coordinator:coordinator-secret -H "Content-Type: application/json" -d "{\"caregiverUsername\":\"caregiver\"}" http://localhost:8087/api/v1/visits/1/assignment

curl.exe -u caregiver:caregiver-secret -X POST http://localhost:8087/api/v1/visits/1/departure

curl.exe -u caregiver:caregiver-secret -X POST http://localhost:8087/api/v1/visits/1/completion

curl.exe -u coordinator:coordinator-secret -H "Content-Type: application/json" -d "{\"pickupAddress\":\"10 Oak Street\",\"destinationName\":\"Day Clinic\",\"destinationAddress\":\"20 Pine Street\",\"vehicleType\":\"WHEELCHAIR\"}" http://localhost:8087/api/v1/incidents/1/transfers

curl.exe -u dispatcher:dispatcher-secret -H "Content-Type: application/json" -d "{\"unitCode\":\"UNIT-4\"}" http://localhost:8087/api/v1/transfers/1/acceptance

curl.exe -u dispatcher:dispatcher-secret -X POST http://localhost:8087/api/v1/transfers/1/destination-confirmation

curl.exe -u dispatcher:dispatcher-secret -X POST http://localhost:8087/api/v1/transfers/1/pickup

curl.exe -u dispatcher:dispatcher-secret -X POST http://localhost:8087/api/v1/transfers/1/arrival

curl.exe -u coordinator:coordinator-secret -X POST http://localhost:8087/api/v1/incidents/1/closure
```

## Tests

Unit tests cover window overlap, arrival before destination confirmation, and illegal status transitions without starting Spring. One Spring Boot test starts MySQL 8.4 with Testcontainers and exercises the desk through MockMvc and HTTP Basic, including a double-booked caregiver (`422` / `CAREGIVER_ALREADY_BOOKED`), a non-overlapping assignment, arrival before confirmation, a transfer that reaches `ARRIVED`, and a caregiver forbidden from accepting a transfer.

Docker must be running. The test container is separate from the compose database on port 3307.

```powershell
.\mvnw.cmd test
```

## Desk UI

The Angular app in `frontend` proxies `/api` to this service. Start MySQL and the API first, then:

```powershell
cd frontend
npm start
```

Open `http://localhost:4200`. The sign-in card fills `coordinator`, `caregiver`, or `dispatcher`. The coordinator sees the board. The caregiver only moves a visit. The dispatcher only moves a transfer.

## Out of scope

CareRelay does not record diagnoses, medications, insurance, or GPS tracks, and it does not place emergency or 911 calls. It is not a medical chart and it does not bill anyone.
