# Project Overview

A REST API service that finds the fastest delivery path between two cities using a road network stored in a local database. 
The service uses Dijkstra's algorithm to calculate the shortest travel time between cities.

**API Endpoints:**
- `POST /roads` - Create or update roads between cities
- `POST /routes/fastest` - Find the fastest path between two cities


## Technology Stack

- **Java 17(I used Java instead of Kotlin because I'm more comfortable with it)**
- **Spring Boot 3.5.9**
- **PostgreSQL 16** (via Docker)
- **Maven**
- **Lombok**

## Prerequisites

- Java 17 or higher
- Docker and Docker Compose

**Note:** This project includes Maven Wrapper (`mvnw`/`mvnw.cmd`), so you don't need to install Maven separately.

## Setup

### 1. Start PostgreSQL Database

Start the PostgreSQL database using Docker Compose:

```bash
docker-compose up -d
```

This will start a PostgreSQL container on port 5432 with:
- Database: `delivery_path`
- Username: `delivery`
- Password: `delivery`

### 2. Configure Application to Connect to Docker Database

The application is pre-configured to connect to the Docker PostgreSQL database. The configuration is in `src/main/resources/application.yml`:

```yaml
spring:
    datasource:
        url: jdbc:postgresql://localhost:5432/delivery_path
        username: delivery
        password: delivery
        driver-class-name: org.postgresql.Driver
    jpa:
        hibernate:
            ddl-auto: update
        show-sql: true
```

### 3. Build the Project

**Windows:**
```cmd
.\mvnw.cmd clean install
```

**Linux/Mac:**
```bash
./mvnw clean install
```

**Note:** If you have Maven installed, you can also use `mvn clean install` instead.

### 4. Run the Application

You can run the application in two ways:

#### Option A: Using Maven Wrapper

**Windows:**
```cmd
.\mvnw.cmd spring-boot:run
```

**Linux/Mac:**
```bash
./mvnw spring-boot:run
```

**Note:** If you have Maven installed, you can also use `mvn spring-boot:run` instead.

#### Option B: Run as Executable JAR

**Build the JAR:**

**Windows:**
```cmd
.\mvnw.cmd clean package
```

**Linux/Mac:**
```bash
./mvnw clean package
```

**Run the JAR:**
```bash
java -jar target/DeliveryPath-0.0.1-SNAPSHOT.jar
```

The application will start on `http://localhost:8080` by default.

## API Endpoints

### POST /roads

Creates or updates roads between cities. If a road already exists between the same source and destination cities, it will update the travel time instead of creating a duplicate.

**Request Body:**
```json
[
  {
    "fromCity": "Jakarta",
    "toCity": "Bandung",
    "travelTimeMinutes": 180
  }
]
```

**Example cURL (Linux/Mac/Git Bash):**
```bash
curl -X POST http://localhost:8080/roads \
  -H "Content-Type: application/json" \
  -d '[{"fromCity":"Jakarta","toCity":"Bandung","travelTimeMinutes":180}]'
```

**Example cURL (Windows PowerShell):**
```powershell
curl.exe -X POST http://localhost:8080/roads `
  -H "Content-Type: application/json" `
  -d "[{\`"fromCity\`":\`"Jakarta\`",\`"toCity\`":\`"Bandung\`",\`"travelTimeMinutes\`":180}]"
```

**Response:** `200 OK` (no body)

**Notes:**
- Cities are created automatically if they don't exist
- City names are case-insensitive (e.g., "Jakarta", "jakarta", "JAKARTA" are treated the same)
- Multiple roads can be added in a single request
- If a road with the same `fromCity` and `toCity` already exists, it will be updated with the new `travelTimeMinutes`

### POST /routes/fastest

Finds the fastest path between two cities and returns the route details.

**Request Body:**
```json
{
  "sourceCity": "Jakarta",
  "destinationCity": "Surabaya"
}
```

**Example cURL (Linux/Mac/Git Bash):**
```bash
curl -X POST http://localhost:8080/routes/fastest \
  -H "Content-Type: application/json" \
  -d '{"sourceCity":"Jakarta","destinationCity":"Surabaya"}'
```

**Example cURL (Windows PowerShell):**
```powershell
curl.exe -X POST http://localhost:8080/routes/fastest `
  -H "Content-Type: application/json" `
  -d "{\`"sourceCity\`":\`"Jakarta\`",\`"destinationCity\`":\`"Surabaya\`"}"
```

**Response:**
```json
{
  "pathCities": ["jakarta", "bandung", "surabaya"],
  "pathRoads": [
    {
      "fromCity": "jakarta",
      "toCity": "bandung",
      "travelTimeMinutes": 180
    },
    {
      "fromCity": "bandung",
      "toCity": "surabaya",
      "travelTimeMinutes": 200
    }
  ],
  "totalTravelTimeMinutes": 380
}
```

**Error Response (404):**
```json
{
  "error": "No route found between jakarta and newyork."
}
```

## Example Usage

### 1. Create a Road Network

**Linux/Mac/Git Bash:**
```bash
curl -X POST http://localhost:8080/roads \
  -H "Content-Type: application/json" \
  -d '[{"fromCity":"Jakarta","toCity":"Bandung","travelTimeMinutes":180},{"fromCity":"Bandung","toCity":"Surabaya","travelTimeMinutes":200},{"fromCity":"Jakarta","toCity":"Surabaya","travelTimeMinutes":500}]'
```

**Windows PowerShell:**
```powershell
curl.exe -X POST http://localhost:8080/roads `
  -H "Content-Type: application/json" `
  -d "[{\`"fromCity\`":\`"Jakarta\`",\`"toCity\`":\`"Bandung\`",\`"travelTimeMinutes\`":180},{\`"fromCity\`":\`"Bandung\`",\`"toCity\`":\`"Surabaya\`",\`"travelTimeMinutes\`":200},{\`"fromCity\`":\`"Jakarta\`",\`"toCity\`":\`"Surabaya\`",\`"travelTimeMinutes\`":500}]"
```

### 2. Find Fastest Route

**Linux/Mac/Git Bash:**
```bash
curl -X POST http://localhost:8080/routes/fastest \
  -H "Content-Type: application/json" \
  -d '{"sourceCity":"Jakarta","destinationCity":"Surabaya"}'
```

**Windows PowerShell:**
```powershell
curl.exe -X POST http://localhost:8080/routes/fastest `
  -H "Content-Type: application/json" `
  -d "{\`"sourceCity\`":\`"Jakarta\`",\`"destinationCity\`":\`"Surabaya\`"}"
```

### 3. Update Existing Road

**Linux/Mac/Git Bash:**
```bash
curl -X POST http://localhost:8080/roads \
  -H "Content-Type: application/json" \
  -d '[{"fromCity":"Jakarta","toCity":"Bandung","travelTimeMinutes":150}]'

```

**Windows PowerShell:**
```powershell
curl.exe -X POST http://localhost:8080/roads `
  -H "Content-Type: application/json" `
  -d "[{\`"fromCity\`":\`"Jakarta\`",\`"toCity\`":\`"Bandung\`",\`"travelTimeMinutes\`":150}]"

```


This will update the existing road instead of creating a new one.

## Testing


**Windows:**
```cmd
.\mvnw.cmd test
```

**Linux/Mac:**
```bash
./mvnw test
```
## Project Structure

```
src/
├── main/
│   ├── java/com/deliverypath/
│   │   ├── controller/     # REST controllers
│   │   ├── service/        # Business logic
│   │   ├── repository/     # Data access layer
│   │   ├── model/          # Entity classes (City, Road)
│   │   ├── DTO/            # Data transfer objects
│   │   └── exception/      # Exception handling
│   └── resources/
│       └── application.yml # Application configuration
└── test/
    └── java/               # Unit and integration tests
```

## Database Schema

- **cities**: `id` (UUID), `name` (String)
- **roads**: `id` (UUID), `fromCity` (City), `toCity` (City), `travelTimeMinutes` (int)

