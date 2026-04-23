# Smart Campus System

**Student:** Sandaru Pramudith Arandara
**UOW No:** W2120089
**IIT No:** 20240717
**Module:** 5COSC022C.2 - Client-Server Architectures
**University:** University of Westminster (IIT)

---

## API Overview

This project is a RESTful web service built for a Smart Campus initiative. The API manages Rooms and Sensors across a smart university campus. It is built using JAX-RS (Jersey 2.39.1) as the REST framework and deployed on Apache Tomcat 9 as the servlet container. All data is stored in-memory using ConcurrentHashMap data structures as no database is used.

### Technology Stack
- **Framework:** JAX-RS (Jersey 2.39.1)
- **Server:** Apache Tomcat 9
- **Language:** Java 11
- **Build Tool:** Maven
- **Data Storage:** ConcurrentHashMap (in-memory)

### Base URL
```
http://localhost:8080/api/v1
```

### Available Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | /api/v1 | Discovery endpoint |
| GET | /api/v1/rooms | Get all rooms |
| POST | /api/v1/rooms | Create a room |
| GET | /api/v1/rooms/{roomId} | Get a single room |
| DELETE | /api/v1/rooms/{roomId} | Delete a room |
| GET | /api/v1/sensors | Get all sensors |
| POST | /api/v1/sensors | Create a sensor |
| GET | /api/v1/sensors/{sensorId} | Get a single sensor |
| PUT | /api/v1/sensors/{sensorId} | Update a sensor |
| DELETE | /api/v1/sensors/{sensorId} | Delete a sensor |
| GET | /api/v1/sensors/{sensorId}/readings | Get reading history |
| POST | /api/v1/sensors/{sensorId}/readings | Add a new reading |

---

## How to Build and Run

### Prerequisites
- Java JDK 11 or higher
- Apache Maven 3.6 or higher
- Apache Tomcat 9

### Step 1 - Clone the Repository
```bash
git clone https://github.com/Sandaru-Pramudith/SmartCampusSystem.git
cd SmartCampusSystem
```

### Step 2 - Build the WAR File
```bash
mvn clean package -Dmaven.test.skip=true
```
Wait for BUILD SUCCESS. This creates ROOT.war inside the target folder.

### Step 3 - Deploy to Tomcat
```bash
# Remove old deployment
rm -rf /usr/local/Cellar/tomcat@9/9.0.117/libexec/webapps/ROOT

# Copy WAR file
cp target/ROOT.war /usr/local/Cellar/tomcat@9/9.0.117/libexec/webapps/ROOT.war
```

### Step 4 - Start Tomcat
```bash
catalina start
```

### Step 5 - Verify Server is Running
Open browser and go to:
```
http://localhost:8080/api/v1
```
You should see a JSON response with API metadata.

### Step 6 - Stop Tomcat
```bash
catalina stop
```

---

## Sample curl Commands

### 1 - Discovery Endpoint
```bash
curl -X GET http://localhost:8080/api/v1
```

### 2 - Get All Rooms
```bash
curl -X GET http://localhost:8080/api/v1/rooms
```

### 3 - Create a New Room
```bash
curl -X POST http://localhost:8080/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"id":"LAB-202","name":"AI Lab","capacity":25}'
```

### 4 - Get a Single Room
```bash
curl -X GET http://localhost:8080/api/v1/rooms/LAB-202
```

### 5 - Delete a Room
```bash
curl -X DELETE http://localhost:8080/api/v1/rooms/LAB-202
```

### 6 - Create a Sensor with Valid Room ID
```bash
curl -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"CO2-005","type":"CO2","status":"ACTIVE","currentValue":400.0,"roomId":"LAB-101"}'
```

### 7 - Create a Sensor with Invalid Room ID (422 Error)
```bash
curl -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"CO2-999","type":"CO2","status":"ACTIVE","currentValue":400.0,"roomId":"FAKE-ROOM"}'
```

### 8 - Filter Sensors by Type
```bash
curl -X GET "http://localhost:8080/api/v1/sensors?type=CO2"
```

### 9 - Add a Reading to a Sensor
```bash
curl -X POST http://localhost:8080/api/v1/sensors/TEMP-001/readings \
  -H "Content-Type: application/json" \
  -d '{"value":24.5}'
```

### 10 - Get Reading History
```bash
curl -X GET http://localhost:8080/api/v1/sensors/TEMP-001/readings
```

### 11 - Try to Delete a Room With Sensors (409 Conflict)
```bash
curl -X DELETE http://localhost:8080/api/v1/rooms/LIB-301
```

### 12 - Update Sensor Status to MAINTENANCE
```bash
curl -X PUT http://localhost:8080/api/v1/sensors/TEMP-001 \
  -H "Content-Type: application/json" \
  -d '{"status":"MAINTENANCE"}'
```

### 13 - Try to Post Reading to MAINTENANCE Sensor (403 Forbidden)
```bash
curl -X POST http://localhost:8080/api/v1/sensors/TEMP-001/readings \
  -H "Content-Type: application/json" \
  -d '{"value":25.0}'
```

---

## Report: Answers to Coursework Questions

### Part 1.1 - JAX-RS Lifecycle Question

**Question:** In your report, explain the default lifecycle of a JAX-RS Resource class. Is a new instance instantiated for every incoming request, or does the runtime treat it as a singleton? Elaborate on how this architectural decision impacts the way you manage and synchronize your in-memory data structures (maps/lists) to prevent data loss or race conditions.

**Answer:**

JAX-RS by default creates a new instance of a resource class for each incoming HTTP request, which is called request-scoped lifecycle. This also means that any data that exists in the instance variable of resource classes will be lost at the end of each request because the instance is discarded in the same way as any other object.

This has a direct impact on how in-memory data will be managed in this project. Since each time a request is processed, a new RoomResource or SensorResource instance will be created, rooms and sensors could not be kept as fields inside of those classes, as the data would be lost after processing every request. To solve this issue, a new singleton class (DataStore) has been created to persist any shared data through the lifetime of the server, as it will use a static instance of itself.

A ConcurrentHashMap was used instead of a normal HashMap because multiple requests may need to access the same resources simultaneously. A HashMap cannot safely guarantee that the data stored inside of it has not been modified by multiple threads. A ConcurrentHashMap handles the concurrent modification of its contents much more safely than a HashMap would, and does not require manual synchronisation for access.

---

### Part 1.2 - HATEOAS Question

**Question:** Why is the provision of "Hypermedia" (links and navigation within responses) considered a hallmark of advanced RESTful design (HATEOAS)? How does this approach benefit client developers compared to static documentation?

**Answer:**

HATEOAS: "Hypermedia as Engine of Application State" is a type of advanced REST design, and allows the API to be both self-documenting and self navigable. It gives clients a way to find all of the API from a single entry point by allowing clients to follow links to related resources rather than simply returning back raw data.

In this project, the discovery endpoint (GET /api/v1) provides an overview of the rest of the API by linking (GET /api/v1/rooms) and (GET /api/v1/sensors). As clients use GET /api/v1 as their starting point, they can navigate and use all parts of the API by following the links provided similar to how a user navigates a web site by using hyperlinks to other pages. This is advantageous for developers since any changes made to the URL structure of the API will not break existing clients if they follow the links. Static documentation will not help when the API changes since it will become obsolete leading to errors for the client.

---

### Part 2.1 - IDs vs Full Objects Question

**Question:** When returning a list of rooms, what are the implications of returning only IDs versus returning the full room objects? Consider network bandwidth and client side processing.

**Answer:**

If you just return IDs list as a response, then you will get a smaller payload which will save on latency. But because of that, then the clients will need to issue a separate HTTP request for each item that they want all of the information about (this is known as the N+1 problem). This is why if you have 100 rooms, then it would take a total of 101 requests — one to get a list of room IDs and then one request to get the details for each room. It increases latency and load on both the server and the network unnecessarily.

On the other hand, if you send full room objects as part of the response, you are using more bandwidth in the response to the request but this way the client is able to show all of the information about a room in a single call instead of several calls. For a campus management system where rooms might be in the hundreds, sending full objects would be the way to go for a faster, smoother user experience. An alternative would be implementing pagination or adding a select fields query parameter to the service so the clients can decide how much information they want returned in the response.

---

### Part 2.2 - Idempotency Question

**Question:** Is the DELETE operation idempotent in your implementation? Provide a detailed justification by describing what happens if a client mistakenly sends the exact same DELETE request for a room multiple times.

**Answer:**

The DELETE method of HTTP is defined to be idempotent, that is, when the same DELETE request is sent multiple times to the same server each time will yield the same result. I implement the DELETE method as follows:

1. When a DELETE request is made for a room that currently exists the room will be removed from the system and the server will respond with a 204 No Content status code.
2. When a DELETE request is made for a room that previously existed, the room will not be found in the data store and the server will respond with a 404 Not Found status code.

The key here is that in both cases, the total state of the server after each DELETE call will be the same — there will not be any room present in either instance. Thus, my implementation of the DELETE method meets the RFC 9110 definition of idempotent by focusing on the state of the server as opposed to the value of the response code. The trade off between the change in response code on subsequent DELETE responses (from 204 to 404) is acceptable as the response code tells the client something about what has occurred to the room.

In conclusion the DELETE method can be said to be idempotent to the state of the server. After the first successful DELETE call the room will not be present for all future DELETE calls regardless of how many times the DELETE call is repeated.

---

### Part 3.1 - @Consumes Mismatch Question

**Question:** We explicitly use the @Consumes (MediaType.APPLICATION_JSON) annotation on the POST method. Explain the technical consequences if a client attempts to send data in a different format, such as text/plain or application/xml. How does JAX-RS handle this mismatch?

**Answer:**

The @Consumes annotation indicates that the POST endpoint will only accept requests that have a Content-Type of application/json. If a client sends a request with Content-Type: text/plain or Content-Type: application/xml, the JAX-RS runtime will reject the request and return HTTP 415 Unsupported Media Type before the resource method is executed. Also, no application code will run.

This validation occurs through the message body reader matching process. JAX-RS uses all registered MessageBodyReader implementations to determine if any of them can support the incoming content type on the request. If there are no matching implementations, JAX-RS automatically sends back a 415 response. Thus, this validation provides a simple and stringent contract between client and server with respect to the format of input supplied to business logic.

---

### Part 3.2 - QueryParam vs PathParam Question

**Question:** You implemented this filtering using @QueryParam. Contrast this with an alternative design where the type is part of the URL path (e.g., /api/v1/sensors/type/CO2). Why is the query parameter approach generally considered superior for filtering and searching collections?

**Answer:**

The use of @QueryParam for filtering sensors via GET /sensors?type=CO2 instead of having a filter in the URL path offers the following three advantages.

1. Query parameters are optional by design. When you do not specify the parameter all items are returned, which is expected behaviour and therefore follows the REST architecture. Path segments are required by structure, therefore if one segment is not included, the URL is invalid.

2. Multiple query parameters are easily combined for example /sensors?type=CO2&status=ACTIVE. Combining multiple path segments to filter would require path segments that would be difficult to read and difficult to maintain.

3. URL path segments are used to identify a particular resource for example /sensors/TEMP-001, whereas query parameters filter or search a resource or set of resources. Using mixed search logic and path segments violates the REST conventions and makes it difficult to understand and maintain the API.

---

### Part 4.1 - Sub Resource Locator Question

**Question:** Discuss the architectural benefits of the Sub-Resource Locator pattern. How does delegating logic to separate classes help manage complexity in large APIs compared to defining every nested path (e.g., sensors/{id}/readings/{rid}) in one massive controller class?

**Answer:**

Sub Resource Locator (SRL) Pattern is an API design pattern to deal with complexity issues in large APIs. Without an SRL pattern, you would have to define each nested path (for example /sensors/{id}/readings) within a single class thus making the SensorResource class very long, thereby making it extremely convoluted to work with, maintain and test.

A SensorReadingResource class is delegated from the SensorResource class to separate the two classes purpose — CRUD operations on the sensor are handled by SensorResource and reading history is handled by SensorReadingResource. The SensorReadingResource class receives the sensorId context via the constructor. The JAX-RS routing runtime handles the routing transparently. The SRL pattern mimics the structure used in large scale enterprise software projects whereby large APIs are broken into smaller more manageable controller classes thereby improving codebase maintainability, testability and enabling multiple teams to independently develop on the same codebase.

---

### Part 5.2 - 422 vs 404 Question

**Question:** Why is HTTP 422 often considered more semantically accurate than a standard 404 when the issue is a missing reference inside a valid JSON payload?

**Answer:**

When a server cannot find a resource matching a URL, a HTTP 404 Not Found must be returned. When using POST /api/v1/sensors with a roomId that does not exist, there is no issue with the URL — the problem relates to the data being sent within the request body.

HTTP 422 Unprocessable Entity was created to identify this type of situation immediately. It conveys the information that the request is properly formatted JSON with correct content type and has been interpreted correctly by the server, but the semantic content of the payload is incorrect as it references a non-existent resource. Returning 422 allows the client developer to check their payload data instead of checking their URL, thus making debugging faster and the contract between the API consumer and API provider clearer and more precise.

---

### Part 5.4 - Stack Trace Security Question

**Question:** From a cybersecurity standpoint, explain the risks associated with exposing internal Java stack traces to external API consumers. What specific information could an attacker gather from such a trace?

**Answer:**

Exposing Java stack traces via external API to consumers is an extreme security exposure. There are numerous types of sensitive information available from a single stack trace to an attacker.

An attacker can use the internal file path and package name information displayed in a stack trace to determine the exact structure of a project which could assist an attacker in creating a path traversal attack or injection attack. The library name and version number exposed to an attacker in a stack trace allows them to look up and use known CVEs based on the library version and use public exploits available. The class name and sequence of methods displayed in the stack trace reveals business logic of an application, confirms what code paths can be executed, and displays internal architecture of an application. The patterns seen in the error message and what caused the crash of an application can assist an attacker in sending input deliberately to cause an application to crash due to denial of service or to further probe for vulnerabilities.

The GlobalExceptionMapper catches all unhandled Throwable instances, logs detailed error information only on the server-side, and returns a generic 500 Internal Server Error JSON response — hence preserving all internal information from being exposed to any external consumer.

---

### Part 5.5 - Filters vs Manual Logging Question

**Question:** Why is it advantageous to use JAX-RS filters for cross-cutting concerns like logging, rather than manually inserting Logger.info() statements inside every single resource method?

**Answer:**

Manually adding logging to every resource method in an application would require having exactly the same code for logging in all the endpoints. This goes against the DRY principle (Don't Repeat Yourself), makes maintaining updates very cumbersome and would require making changes for all of the resource methods. When you change the format of your logging, you would have to make the changes to every single resource method line by line — therefore when working with many resource methods there is a high likelihood of missing the necessary changes to maintain consistency.

Using a JAX-RS filter annotated with @Provider allows the filter to be automatically invoked for each request and response by the JAX-RS runtime, without making any changes to the resource classes. This allows for cleaner code in the resource methods and allows them to remain focused only on business logic and not on logging. Additionally, filters provide a means of capturing requests that would never reach a resource method due to 415 Unsupported errors and therefore allow for a level of observability that manual logging inside of the resource method will never provide. This is how cross-cutting concerns are typically implemented within enterprise applications for logging, authentication and CORS handling.
# SmartCampusSystem
