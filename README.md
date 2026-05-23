# Veritas Fake News Decision App

A Java Spring Boot application with a browser UI and embedded H2 persistence.
The app stores news submissions and returns a credibility decision with clickbait, sensationalism, and keyword highlights.

## Setup

Run the bundled local script from the project root:

```powershell
.\run_app.ps1
```

If PowerShell blocks local scripts, use:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\run_app.ps1
```

Then open:

```text
http://localhost:8080
```

## Run Manually

If Java 17 and Maven are already on your `PATH`, run:

```powershell
mvn spring-boot:run
```

## Project structure

- `src/main/java/com/example/fakenews` - backend source
- `src/main/resources/static/index.html` - frontend UI
- `src/main/resources/application.properties` - H2 database settings
- `pom.xml` - Maven build
