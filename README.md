# sampleCVE

Simple Spring Boot (Maven) app that includes Ehcache `2.10.9.2` and runs as a container.

## Build and run locally (without Docker)

```bash
mvn spring-boot:run
```

## Build JAR

```bash
mvn clean package
```

## Run with Docker

```bash
docker compose up --build
```

## Test endpoints

```bash
curl http://localhost:8080/
curl "http://localhost:8080/cache-test?value=test123"
```
