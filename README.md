# system-resource-monitor

This project is a real-time system monitoring application that collects and displays hardware metrics such as CPU, memory, and disk usage.

The application is built using a layered service structure (Model–Repository–Service), which helps keep the codebase organized and easier to maintain. The Model layer defines the data structures, the Repository layer handles database interactions, and the Service layer contains the core application logic.

The infrastructure is containerized using Docker Compose. The PostgreSQL database runs in a separate container, allowing the application to remain independent from the persistence layer and making the setup easier to reproduce across environments.

On the presentation side, the backend exposes a REST API that is consumed by a web-based dashboard. This allows real-time visualization of the collected system metrics.

To access hardware-level information, the application uses the OSHI library. This enables interaction with native system APIs, making it possible to retrieve accurate host-level metrics that are not typically available through the standard JVM.

## Technical Specifications

Runtime: Java 25

Framework: Spring Boot 4.0.3

Database: PostgreSQL 18 (Alpine-based)

Orchestration: Docker Compose

Build Tool: Maven

## Setup & Running

1. Prerequisites
Ensure that Docker Desktop (or Docker Engine) is installed and running on your system.

2. Running the Application
To build the application image and start the entire environment, execute the following command in the root directory:
docker-compose up --build -d

3. Verification
The service captures metrics every 5 seconds. You can verify that the system is operational by checking the database entries via SQL:
SELECT * FROM system_monitor ORDER BY timestamp DESC LIMIT 10;

4. Visualization
Once the backend collection is ready, the project will be extended with:
REST API: To expose raw metrics as JSON.
Web Dashboard: A frontend interface using Chart.js for real-time graphical monitoring of the collected data.