# Running the URL Shortener Project (Windows)

This guide documents how to configure, build, and run the **NanoUrl** URL Shortener full-stack application (`UrlShortner` Spring Boot backend + `frontend` React/Vite client) on Windows without uninstalling Java 25.

---

## 1. Repository Structure

- `UrlShortner/` — Spring Boot 3.3.1 backend (Java 21, Maven Wrapper, Lombok 1.18.32, Spring Security, JWT, JPA, MySQL)
- `frontend/` — React 19 + Vite 8 frontend
- `start-project.ps1` — PowerShell launcher that starts both servers in separate terminals using Java 21

---

## 2. Required Software

| Software | Required Version | Notes |
| --- | --- | --- |
| **Java JDK** | **Java 21 LTS** (Eclipse Temurin 21) | Required for Lombok 1.18.32 & Spring Boot 3.3.1 (Java 25 can remain installed globally) |
| **Maven** | Included via `./mvnw.cmd` | Wrapper uses Apache Maven 3.9.16 |
| **Node.js & npm** | Node.js 24.x, npm 11.x (or Node 20+) | Used for the Vite React frontend |
| **MySQL Server** | MySQL 8.0+ | Windows service `MySQLServer` running on `localhost:3306` |

### Installing Java 21 alongside Java 25

```powershell
winget install --id EclipseAdoptium.Temurin.21.JDK --exact
```

Default install path: `C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot` (exact patch folder may vary).

---

## 3. Environment Setup

Keep Java 25 as your system default if needed, and scope `JAVA_HOME` + `PATH` to **Java 21** per backend terminal session:

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
java -version
```

Verify Maven uses Java 21:

```powershell
cd UrlShortner
.\mvnw.cmd -v
```

---

## 4. Database & Secret Configuration

1. Ensure MySQL Server 8.0 is running (`MySQLServer` service):
   ```powershell
   Get-Service MySQL*
   ```
2. Create the `url_shortener` database (if not already present):
   ```sql
   CREATE DATABASE IF NOT EXISTS url_shortener CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
3. Copy `UrlShortner/.env.example` to `UrlShortner/.env` (`.env` is gitignored and never committed):
   ```powershell
   Copy-Item UrlShortner\.env.example UrlShortner\.env
   ```
4. Update `UrlShortner/.env` with your local MySQL credentials and a strong 256-bit+ Base64 `JWT_SECRET`:
   ```properties
   DB_URL=jdbc:mysql://localhost:3306/url_shortener?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   DB_USERNAME=root
   DB_PASSWORD=<your_mysql_password>
   DB_DRIVER=com.mysql.cj.jdbc.Driver
   BASE_URL=http://localhost:8080/r/
   JWT_SECRET=<base64_256bit_or_512bit_secret>
   JWT_EXPIRATION_MS=900000
   JWT_REFRESH_EXPIRATION_MS=604800000
   ```

`UrlShortner/src/main/resources/application.yml` imports `optional:file:.env[.properties]`, so Spring Boot loads `UrlShortner/.env` automatically when launched from `UrlShortner/`.

To generate a fresh 512-bit Base64 `JWT_SECRET` in PowerShell:
```powershell
$bytes = New-Object byte[] 64
[System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
[Convert]::ToBase64String($bytes)
```

---

## 5. Startup Commands

### Quick Start (Both Servers)

From the repository root:

```powershell
.\start-project.ps1
```

### Manual Startup (Two Separate Terminals)

#### Terminal 1 — Backend (`http://localhost:8080`)

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
cd "C:\Users\dhanu\OneDrive\Desktop\URL Shortener\UrlShortner\UrlShortner"
.\mvnw.cmd clean compile
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

#### Terminal 2 — Frontend (`http://localhost:3000`)

```powershell
cd "C:\Users\dhanu\OneDrive\Desktop\URL Shortener\UrlShortner\frontend"
npm install
npm run dev
```

### URLs
- **Frontend UI:** http://localhost:3000
- **Backend API:** http://localhost:8080
- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/api-docs

---

## 6. Common Errors and Solutions

| Error | Cause | Solution |
| --- | --- | --- |
| `cannot find symbol: method get...() / builder() / variable log` during `mvnw compile` | Maven is running with Java 25, which breaks annotation processing with Lombok `1.18.32` | Set `$env:JAVA_HOME` and `$env:PATH` to JDK 21 before running `.\mvnw.cmd` (or use `.\start-project.ps1`) |
| `Access denied for user 'roop'@'localhost'` or `'root'@'localhost'` | `DB_USERNAME` / `DB_PASSWORD` do not match your local MySQL instance | Configure `DB_USERNAME` and `DB_PASSWORD` in `UrlShortner/.env` |
| `WeakKeyException` or JWT signing failure on startup | `JWT_SECRET` is missing, not Base64-encoded, or shorter than 256 bits (32 bytes) | Generate a 256-bit+ Base64 secret (64 random bytes recommended) and set `JWT_SECRET` in `UrlShortner/.env` |
| `Communications link failure` | MySQL Server service is stopped or not listening on `localhost:3306` | Start the `MySQLServer` service (`Start-Service MySQLServer` in an elevated PowerShell) |
| CORS errors from `http://localhost:3000` | Frontend running on a non-allowed origin | `SecurityConfig.java` allows `http://localhost:3000` and `http://localhost:5173`; ensure Vite runs on port `3000` |
| `Port 8080 already in use` or `Port 3000 already in use` | A previous server instance is still running | Stop the existing Java/Node process (`Get-NetTCPConnection -LocalPort 8080,3000`) and retry |
