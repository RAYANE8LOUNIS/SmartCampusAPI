
## Basic analysis
It is built only with JAX-RS (Jersey), runs on an embedded Grizzly server, stores data in memory using Java collections as stated by the requirements, and manages three core resources essentially `Room`, `Sensor`, and `SensorReading`.

## hwo to build and run

1. Open a terminal in the project folder.
2. Run:
   ```bash
   mvn clean compile exec:java
   ```
3. The server starts on `http://localhost:8080`.
4. The API base path is `http://localhost:8080/api/v1/`.
5. Stop the server with `Ctrl + C`.

## Sample cURL Commands
```bash
curl -i http://localhost:8080/api/v1/
```

```bash
curl -i -X POST http://localhost:8080/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"id":"LIB-101","name":"Main Library","capacity":100}'
```

```bash
curl -i http://localhost:8080/api/v1/rooms
```

```bash
curl -i -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"CO2-001","type":"CO2","status":"ACTIVE","currentValue":415.5,"roomId":"LIB-101"}'
```

```bash
curl -i "http://localhost:8080/api/v1/sensors?type=CO2"
```

```bash
curl -i -X POST http://localhost:8080/api/v1/sensors/CO2-001/readings \
  -H "Content-Type: application/json" \
  -d '{"value":420.0}'
```

```bash
curl -i http://localhost:8080/api/v1/sensors/CO2-001/readings
```

```bash
curl -i -X POST http://localhost:8080/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"id":"EMPTY-99","name":"Storage Room","capacity":10}'
```

```bash
curl -i -X DELETE http://localhost:8080/api/v1/rooms/EMPTY-99
```

## below are the report Answers

### Part 1: Service Architecture & Setup
**1. Project & Application Configuration**

The default JAX-RS lifecycle for resource classes is basically request scoped. so the runtime normally creates a new resource instance for each incoming request. That means controller fields are not very suitable for storing application state because the data would be immediately lost between requests so to avoid that this assignment will store data in a singleton `CampusRepository` and injects it into the resource classes. Because several requests can be processed at the same time the repository will use `ConcurrentHashMap` and also room sensor IDs are stored in thread-safe lists to reduce race conditions when multiple clients update the API concurrently.

**2. The "Discovery" Endpoint**

Hypermedia is useful because it lets the server tell the client where the important resources are instead of forcing the client to hardcode every URL so this improves RESTfulness because the response itself helps clients navigate the API if we compare it with with static documentation it basically makes client code less fragile if the URI structure changes later.

### Part 2: Room Management
**1. Room Resource Implementation**

Returning only room IDs makes the payload smaller and saves bandwidth but the client then has to make extra requests consequently to fetch names capacity and sensor information. Returning full room objects is larger but is usually easier for clients because they receive the useful data in one request. so the solution is returning full room objects which is reasonable because it keeps the API simpler for the client.

**2. Room Deletion & Safety Logic**

Yes the `DELETE` operation is idempotent. the reason is since a room exists and has no sensors the first request deletes it and returns `204 No Content`. If the same request is sent again, the room is already missing so the API returns `404 Not Found`. The response code changes, but the final server state stays the same after the first successful deletion, which is what idempotency requires.

### Part 3: Sensor Operations & Linking
**1. Sensor Resource & Integrity**

`@Consumes(MediaType.APPLICATION_JSON)` tells JAX-RS that the method only accepts JSON input. If a client sends `text/plain` or `application/xml` the framework rejects the request before the method body runs and normally returns `415 Unsupported Media Type`. This is useful because it enforces the contract at the framework level and stops invalid content types from reaching the business logic.

**2. Filtered Retrieval & Search**

Using a query parameter such as `/api/v1/sensors?type=CO2` is better for filtering because the client is still asking for the same collection resource just with a condition applied to it. A path like `/api/v1/sensors/type/CO2` makes the filter look like a completely different resource. Query parameters are also easier to combine if more filters are added later.

### Part 4: Deep Nesting with Sub-Resources
**1. The Sub-Resource Locator Pattern**

The Sub-Resource Locator pattern keeps the API easier to manage by moving reading-specific logic into a separate `SensorReadingController` instead of putting every nested route into `SensorController`. This improves readability and keeps responsibilities separate and scales better as the API grows. It also lets the sub-resource class work in the context of a specific sensor ID.

### Part 5: Advanced Error Handling, Exception Mapping & Logging
**2. Dependency Validation (422 Unprocessable Entity)**

`422 Unprocessable Entity` is more accurate than `404 Not Found` here because the request is sent to a valid endpoint and the JSON body is structurally valid. The main problem is that the body contains a reference to a room that does not exist so now the request cannot be processed logically. A `404` would wrongly suggest that the endpoint itself is missing.

**4. The Global Safety Net (500)**

Exposing raw Java stack traces is very risky because they can reveal internal package names, class names, server structure, framework details, and code locations. An attacker can use that information to learn how the system is built and look for known weaknesses, sql injection maybe. Returning a generic JSON `500` response instead helps avoid leaking internal implementation details.

**5. API Request & Response Logging Filters**

JAX-RS filters are alot better place for logging because logging is a cross-cutting concern that applies to every endpoint. If logging is written manually inside each resource method  the code becomes repetitive and easier to forget when new endpoints are added. A request/response filter keeps the controllers focused on business logic and applies logging consistently across the whole API.
