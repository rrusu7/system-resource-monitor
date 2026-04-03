#system-resource-monitor

---

Real-time system monitoring application that collects and displays hardware metrics such as CPU, memory, and disk usage.

The application is built using a layered architecture (Entity–Repository–Service), which keeps the codebase organized and easier to maintain. The Entity layer defines the database structures, the Repository layer handles database interactions via JPA, and the Service layer contains the core business logic including data collection and scheduling.

Hardware-level metrics are accessed using the OSHI library, allowing interaction with native system APIs to retrieve accurate host-level information not normally available through the JVM.

The project is fully containerized using Docker Compose, with a separate PostgreSQL container for persistence.

---

## Architecture
```text
       [ External Access ]                   [ SPRING BOOT INTERNAL ENGINE ]
      +------------------+                  +-------------------------------+
      |  User / Browser  |                  |    SystemMonitorScheduler     |
      |   (Frontend)     |                  |   (Triggers every 5 seconds)  |
      +--------+---------+                  +--------------+----------------+
               |                                           |
               | (HTTP GET)                                | (Calls logic)
               v                                           v
      +--------------------------+              +--------------------------+
      | SystemMonitorController  |   (Calls)    |   SystemMonitorService   |
      |   (Exposes REST API)     |<------------>|          (Logic)         |
      +----------+---------------+              +--------------+-----------+
                 |                                      |      |
                 |                                      |      | (Uses)
                 v                                      |      v
      +--------------------------+                      |  +-------------------+
      |    SystemMonitorDTO      |                      |  | SystemInfoService |
      |  (Data Transfer Object)  |                      |  |   (OSHI Engine)   |
      +--------------------------+                      |  +-------------------+
                                                        |
                 +--------------------------------------+
                 |
                 v
      +--------------------------+              +--------------------------+
      | SystemMonitorRepository  | <----------> |    PostgreSQL Database   |
      |    (JPA / Hibernate)     |              |        (Docker)          |
      +--------------------------+              +--------------------------+
  
```
---

## Workflow:

* Scheduler triggers SystemMonitorService every 5 seconds.
* SystemInfoService collects metrics using OSHI.
* SystemMonitorRepository saves metrics to PostgreSQL.
* SystemMonitorController exposes REST API endpoints for the frontend.
* Frontend/dashboard consumes API to display metrics in real-time.

---

## Technical Specifications

* Runtime: Java 25
* Framework: Spring Boot 4.0.3
* Database: PostgreSQL 18 (Alpine-based)
* Orchestration: Docker Compose
* Build Tool: Maven

---

## How to Run

### Option 1: Native (Recommended for any OS)
Use this method for **direct access** to all physical hardware metrics (CPU, RAM, Disks). 

1. **Prerequisite:** Java 17+ installed, Docker.
2. **Start DB:** `docker-compose up -d db`
3. **Run:**
   - **Windows:** `mvnw.cmd spring-boot:run`
   - **Linux/macOS:** `./mvnw spring-boot:run`

### Option 2: Docker (Best for Linux Servers)
Use this for **containerized deployments** on Linux-based environments.

1. **Prerequisite:** Docker installed.
2. **Run:** `docker-compose up --build`

> [!NOTE]
> On Windows, running via Docker (Option 2) is limited by the virtualization layer and will not report accurate host-level hardware data. For personal computer monitoring, **always use Option 1**.

## Verification

Check the database to verify metrics:
```text
SELECT * FROM system_monitor ORDER BY timestamp DESC LIMIT 10;
```

For live logs:
```text
docker-compose logs -f app
```
---

## REST API (Planned)

Endpoints to be implemented:

GET /api/metrics

Response example:
```text
[
  {
    "name": "CPU Usage",
    "value": 23.5,
    "unit": "%",
    "timestamp": "2026-04-02T15:30:10"
  },
  {
    "name": "Memory Usage",
    "value": 68.2,
    "unit": "%",
    "timestamp": "2026-04-02T15:30:10"
  }
]
```
---

## Visualization (Planned)

Web-based dashboard using Chart.js.

Real-time graphs for CPU, RAM, Disk usage.

REST API feeds data to the frontend.

---

## Notes

OSHI allows access to host metrics even inside Docker (pid: "host").

Spring JPA handles database persistence; schema is auto-created with ddl-auto=update (in development).

Docker Compose ensures environment reproducibility and portability.

---

## License

MIT License – see LICENSE file.