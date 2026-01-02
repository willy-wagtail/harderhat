# Harderhat

[![CI](https://github.com/Chiark-Collective/harderhat/actions/workflows/ci.yml/badge.svg)](https://github.com/Chiark-Collective/harderhat/actions/workflows/ci.yml)

A construction site safety observation system built with Spring Boot.

## What is this?

Harderhat helps track safety observations on construction sites. Workers can:
- Create draft observations
- Submit observations for triage
- Track actions taken on safety issues
- Mark observations as resolved or cancelled

## Prerequisites

Before running this project, you need to install:

### 1. Java 25

**macOS (using Homebrew):**
```bash
brew install openjdk@25
```

**Windows:**
1. Download from [Adoptium](https://adoptium.net/temurin/releases/?version=25)
2. Run the installer
3. Restart your terminal

**Verify installation:**
```bash
java -version
```
You should see `openjdk version "25"` or similar.

### 2. Maven (optional)

The project includes a Maven wrapper (`mvnw`), so you don't need to install Maven separately. But if you prefer:

**macOS:**
```bash
brew install maven
```

**Windows:**
```bash
choco install maven
```

## Running the Application

### 1. Clone the repository

```bash
git clone https://github.com/Chiark-Collective/harderhat.git
cd harderhat
```

### 2. Start the application

**macOS/Linux:**
```bash
./mvnw spring-boot:run
```

**Windows:**
```bash
mvnw.cmd spring-boot:run
```

**IntelliJ IDEA:**
1. Open IntelliJ and select **File → Open**
2. Navigate to the project folder and click **Open**
3. Wait for IntelliJ to import the project (progress bar in the bottom right)
4. If prompted, select **Trust Project**
5. IntelliJ should auto-detect Java 25. If not:
   - Go to **File → Project Structure → Project**
   - Set SDK to Java 25 (download if needed via the dropdown)
6. To run the application:
   - Open `src/main/java/com/chiark/harderhat/HarderhatApplication.java`
   - Click the green **▶** play button next to the `main` method
   - Or right-click the file and select **Run 'HarderhatApplication'**

The first run will download dependencies (this may take a few minutes).

### 3. Verify it's running

Open your browser to: http://localhost:8080/swagger

You should see the Swagger UI with the API documentation.

## Useful URLs

Once running, these URLs are available:

| URL | Description |
|-----|-------------|
| http://localhost:8080/swagger | API documentation (Swagger UI) |
| http://localhost:8080/api-docs | OpenAPI JSON spec |
| http://localhost:8080/h2 | Database console |
| http://localhost:8080/actuator | Health and metrics |

### Accessing the H2 Database Console

1. Go to http://localhost:8080/h2
2. Use these settings:
   - JDBC URL: `jdbc:h2:mem:harderhat`
   - Username: `sa`
   - Password: (leave empty)
3. Click "Connect"

## Running Tests

```bash
./mvnw test
```

Or on Windows:
```bash
mvnw.cmd test
```

## API Quick Start

### Create an observation

```bash
curl -X POST http://localhost:8080/observations/creation \
  -H "Content-Type: application/json" \
  -d '{"siteId": "550e8400-e29b-41d4-a716-446655440000"}'
```

### List all observations

```bash
curl http://localhost:8080/observations
```

### Submit an observation for triage

```bash
curl -X POST http://localhost:8080/observations/{id}/submission \
  -H "Content-Type: application/json" \
  -d '{"resolved": false}'
```

## Tech Stack

- **Java 25** - Language
- **Spring Boot 4.0** - Application framework
- **Spring Modulith** - Modular architecture
- **H2** - In-memory database
- **Liquibase** - Database migrations
