# credit-card-facility-service

Microservicio Java 25 / Quarkus 3 que implementa la acción BIAN **`initiate`** sobre el
Control Record **`credit-card-facility`**, expuesto en dos capas de API (Experience y Business),
siguiendo **Arquitectura Hexagonal (Ports & Adapters)**.

## Endpoints implementados

Únicamente los definidos en el diseño de entrada, sin endpoints adicionales:

| Canal | API Type   | Método | URL                                                                          |
|-------|------------|--------|-------------------------------------------------------------------------------|
| web   | experience | POST   | `http://localhost:8080/web/experience/v1.0/credit-card/credit-card-facility/initiate` |
| —     | business   | POST   | `http://localhost:8080/business/v1.0/credit-card/credit-card-facility/initiate`       |

Ambos endpoints consumen `InitiateCreditCardFacilityRequest` y devuelven
`InitiateCreditCardFacilityResponse` (HTTP 201 Created).

### Ejemplo de request

```json
{
  "customerReferenceId": "CUST-0001",
  "productReferenceId": "PROD-CREDIT-CARD-GOLD",
  "requestedCreditLimit": 5000.00,
  "currency": "PEN"
}
```

### Ejemplo de response

```json
{
  "creditCardFacilityReferenceId": "3f29b6b0-8e1a-4e9a-9d38-8f6e2d3c9a11",
  "customerReferenceId": "CUST-0001",
  "productReferenceId": "PROD-CREDIT-CARD-GOLD",
  "requestedCreditLimit": 5000.00,
  "currency": "PEN",
  "status": "INITIATED",
  "creationDateTime": "2026-07-14T15:30:00Z"
}
```

## Arquitectura

Arquitectura hexagonal con separación estricta de responsabilidades:

```
com.bank.creditcard
├── domain
│   ├── model            -> CreditCardFacility (record), CreditCardFacilityStatus
│   ├── port.in           -> InitiateCreditCardFacilityUseCase (puerto de entrada)
│   └── port.out          -> CreditCardFacilityRepositoryPort (puerto de salida)
├── application
│   └── service           -> InitiateCreditCardFacilityService (orquesta el caso de uso)
└── infrastructure
    ├── adapter.in.web     -> ExperienceCreditCardFacilityResource, BusinessCreditCardFacilityResource
    ├── adapter.out.persistence -> CreditCardFacilityEntity (Panache), CreditCardFacilityRepositoryAdapter
    ├── dto                -> InitiateCreditCardFacilityRequest / Response (records)
    └── exception          -> ValidationExceptionMapper
```

- El **dominio** no depende de Quarkus, JPA ni JAX-RS.
- Los dos resources REST (experience y business) son **adaptadores de entrada distintos** que
  comparten el mismo puerto/caso de uso `InitiateCreditCardFacilityUseCase`, evitando duplicar
  lógica de negocio.
- La persistencia (`CreditCardFacilityRepositoryAdapter`) es el único punto que conoce Panache/Postgres,
  implementando el puerto de salida `CreditCardFacilityRepositoryPort`.

## Persistencia

Cada creación de `credit-card-facility` se guarda en PostgreSQL, tabla `credit_card_facility`,
gestionada mediante migraciones de **Flyway** (`src/main/resources/db/migration`).

## Requisitos

- Java 25
- Maven 3.9+
- Docker (para PostgreSQL o para construir la imagen del servicio)

## Ejecutar en modo desarrollo

```bash
# Levanta Postgres localmente (o usa uno propio y ajusta application.properties)
docker run -d --name credit-card-db \
  -e POSTGRES_DB=credit_card_db \
  -e POSTGRES_USER=credit_card_user \
  -e POSTGRES_PASSWORD=credit_card_pass \
  -p 5432:5432 postgres:16-alpine

./mvnw quarkus:dev
```

## Ejecutar pruebas unitarias / integración

```bash
./mvnw test
```

Las pruebas de los resources REST usan `@QuarkusTest` + RestAssured con una base de datos
H2 en memoria (modo compatibilidad PostgreSQL), configurada en `src/test/resources/application.properties`,
por lo que no requieren una instancia real de Postgres.

## Construir y ejecutar con Docker

### Opción A: docker-compose (recomendado, levanta Postgres + servicio)

```bash
docker-compose up --build
```

### Opción B: build manual

```bash
./mvnw package
docker build -f src/main/docker/Dockerfile.jvm -t credit-card-facility-service:jvm .
docker run -i --rm -p 8080:8080 \
  -e DB_URL=jdbc:postgresql://<host>:5432/credit_card_db \
  -e DB_USERNAME=credit_card_user \
  -e DB_PASSWORD=credit_card_pass \
  credit-card-facility-service:jvm
```

### Opción C: multi-stage (compila dentro del contenedor)

```bash
docker build -f src/main/docker/Dockerfile.multistage -t credit-card-facility-service:latest .
docker run -i --rm -p 8080:8080 credit-card-facility-service:latest
```

## Documentación de la API

Con el servicio corriendo:

- OpenAPI: `http://localhost:8080/openapi`
- Swagger UI: `http://localhost:8080/swagger-ui`
- Health check: `http://localhost:8080/health`

## Variables de entorno

| Variable      | Descripción                          | Default                                              |
|---------------|---------------------------------------|-------------------------------------------------------|
| `DB_URL`      | URL JDBC de PostgreSQL                | `jdbc:postgresql://localhost:5432/credit_card_db`     |
| `DB_USERNAME` | Usuario de base de datos              | `credit_card_user`                                    |
| `DB_PASSWORD` | Password de base de datos             | `credit_card_pass`                                    |
