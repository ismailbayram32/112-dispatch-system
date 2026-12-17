# 112 Emergency Dispatch System

A full-stack real-time emergency command-and-control application featuring incident management, automated nearest-unit dispatch, and live map-based route simulation.

---

## Key Features

- **Automated Nearest-Team Dispatch:** Uses the Haversine formula to select the closest available unit (Ambulance, Police, or Fire) for each incident, with `TransactionSynchronizationManager.afterCommit` guarding against concurrent double-assignment.
- **Live Map & Route Simulation:** Fetches real driving routes from the OSRM API (with straight-line fallback when offline) and broadcasts real-time vehicle movement, on-scene arrival, response wait time, and return-to-base progress every second over WebSocket (STOMP).
- **Real-Time Operations Dashboard:** Incident updates, team locations/statuses, facility occupancy changes, and active routes sync live across all connected clients.
- **Role-Based Security & JWT:** Secured with Spring Security and JWT authentication (`ADMIN` and `OPERATOR` roles). Detailed analytics endpoints and views are restricted to `ADMIN` users.
- **Privacy Masking (KVKK):** Caller names and phone numbers are masked both in server logs and across the frontend UI (incident list, detail view, map popups, and toast notifications).
- **Pre-Seeded Istanbul Dataset:** On first startup, `DataSeeder` automatically populates 2 demo accounts, 15 Istanbul facilities (5 hospitals, 5 police stations, 5 fire stations), and 75 emergency response units.

---

## Tech Stack

### Backend (Maven — `pom.xml`)

| Library | Version | Purpose |
|---------|---------|---------|
| Spring Boot (`web`, `security`, `websocket`, `data-jpa`, `validation`) | 4.0.5 | REST API, security, STOMP WebSocket, ORM |
| Java | 25 | Runtime |
| `jjwt-api` / `jjwt-impl` / `jjwt-jackson` | 0.12.6 | JWT generation and validation |
| PostgreSQL JDBC Driver | Managed by Spring Boot | PostgreSQL / Supabase database connectivity |
| Jackson (`jackson-databind`) | Managed by Spring Boot | JSON serialization |

### Frontend (npm — `frontend/package.json`)

| Library | Version | Purpose |
|---------|---------|---------|
| React & React DOM | 19.2.5 | UI framework |
| Leaflet / React Leaflet | 1.9.4 / 5.0.0 | Interactive live map |
| Axios | 1.15.2 | HTTP client with JWT interceptor |
| `@stomp/stompjs` | 7.3.0 | Real-time WebSocket STOMP client |
| `sockjs-client` | 1.6.1 | WebSocket fallback |
| Vite | 8.0.9 | Build tool and dev server |

---

## Getting Started

### Prerequisites

- Java 25+
- Node.js 18+
- PostgreSQL (local or Supabase)
- Maven (or the bundled `mvnw` / `mvnw.cmd` wrapper)

### 1. Configure Environment Variables

Copy `.env.example` in the project root to `.env` and fill in your database and JWT credentials:

```bash
cp .env.example .env
```

| Variable | Default | Description |
|----------|---------|-------------|
| `DB_URL` | `jdbc:postgresql://localhost:5432/dispatch` | PostgreSQL / Supabase JDBC URL |
| `DB_USERNAME` | `postgres` | Database username |
| `DB_PASSWORD` | `change_me` | Database password |
| `JWT_SECRET` | — | At least 256-bit (32+ characters) JWT signing secret |
| `JWT_EXPIRATION` | `86400000` | Token validity duration in ms (default: 24 hours) |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | Allowed frontend origins (comma-separated) |

> `application.properties` automatically imports `.env` from the project root (`spring.config.import=optional:file:.env[.properties]`). Standard OS environment variables are also supported.

### 2. Run the Backend

```bash
./mvnw spring-boot:run
```

On Windows:

```cmd
mvnw.cmd spring-boot:run
```

The backend starts at `http://localhost:8080`. If the database is empty on first run, `DataSeeder` creates two demo accounts:
- **Admin:** `admin` / `admin123`
- **Operator:** `operatör` / `112112`

### 3. Run the Frontend

```bash
cd frontend
npm install
npm run dev
```

The frontend starts at `http://localhost:5173`. To point to a custom backend URL, set `VITE_API_URL` and `VITE_WS_URL` in `frontend/.env`.

---

## Project Structure

```text
dispatch/
├── src/main/java/com/merkez112/dispatch/
│   ├── DispatchApplication.java
│   ├── DataSeeder.java
│   ├── config/
│   │   ├── ApplicationConfig.java
│   │   ├── SecurityConfig.java
│   │   ├── JwtAuthenticationFilter.java
│   │   └── WebSocketConfig.java
│   ├── controller/
│   │   ├── AuthController.java
│   │   ├── DispatchController.java
│   │   ├── TeamController.java
│   │   ├── FacilityController.java
│   │   └── ReportController.java
│   ├── service/
│   │   ├── DispatchService.java
│   │   ├── AuthService.java
│   │   ├── JwtService.java
│   │   ├── MapService.java
│   │   ├── RouteSimulationService.java
│   │   ├── FacilityService.java
│   │   └── ReportService.java
│   ├── entity/
│   │   ├── Incident.java
│   │   ├── Dispatch.java
│   │   ├── Team.java
│   │   ├── Facility.java
│   │   ├── Location.java
│   │   └── User.java
│   ├── repository/
│   ├── dto/
│   ├── enums/
│   ├── util/
│   │   └── KvkkMaskUtils.java
│   └── exception/
│       └── GlobalExceptionHandler.java
├── src/main/resources/
│   └── application.properties
├── frontend/
│   ├── src/
│   │   ├── api/
│   │   │   ├── apiClient.js
│   │   │   └── websocket.js
│   │   ├── pages/
│   │   │   ├── Login.jsx
│   │   │   └── Dashboard.jsx
│   │   ├── components/
│   │   │   ├── LiveMap.jsx
│   │   │   ├── IncidentList.jsx
│   │   │   ├── IncidentDetail.jsx
│   │   │   ├── TeamList.jsx
│   │   │   ├── FacilityList.jsx
│   │   │   ├── CreateIncidentModal.jsx
│   │   │   └── StatsPanel.jsx
│   │   └── utils/
│   │       └── kvkkMask.js
│   ├── index.html
│   ├── vite.config.js
│   └── package.json
├── .env.example
└── pom.xml
```

---

## API Endpoints

### Authentication

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/auth/login` | Authenticate user and return JWT token |

### Incident & Dispatch Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/dispatch/incidents` | List all incidents |
| GET | `/api/v1/dispatch/incidents/status/{status}` | Filter incidents by status |
| GET | `/api/v1/dispatch/incident/{incidentId}` | Get dispatch record for an incident |
| POST | `/api/v1/dispatch/incident` | Create a new incident |
| POST | `/api/v1/dispatch/assign/{incidentId}` | Automatically assign the nearest available team |
| PATCH | `/api/v1/dispatch/complete/{dispatchId}` | Mark a dispatch as completed |

### Team Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/teams` | List all teams |
| PATCH | `/api/v1/teams/{id}/status` | Update a team's status |

### Facility Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/facilities` | List all facilities |
| PATCH | `/api/v1/facilities/{id}/occupancy` | Update facility occupancy |

### Reports

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/v1/reports/summary` | Authenticated | Top-bar operational summary |
| GET | `/api/v1/reports/stats` | `ADMIN` | Detailed analytics and breakdowns |

---

## WebSocket Channels

STOMP over `/ws`:

| Topic | Description |
|-------|-------------|
| `/topic/incidents` | Incident updates |
| `/topic/teams` | Team location and status updates |
| `/topic/dispatch` | Dispatch assignment notifications |
| `/topic/facilities` | Facility occupancy updates |
| `/topic/routes` | Live route simulation updates |

---

## Team

- İsmail Bayram ([@ismailbayram32](https://github.com/ismailbayram32))
- Emir Özkılıç ([@EmirOzkilic](https://github.com/EmirOzkilic))
- Ahmet Efe Karahan ([@Ahmetefekr](https://github.com/Ahmetefekr))
- Yiğit Aytürk ([@yigitaytt](https://github.com/yigitaytt))
- Yunus Emre Arıslan ([@yunusemrearislan](https://github.com/yunusemrearislan))
