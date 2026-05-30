# Product Service

Microservicio reactivo para la gestion de productos. Implementa un CRUD completo usando Java 17, Spring Boot 3, Spring WebFlux, Spring Data R2DBC y H2 en memoria.

## Stack tecnologico

- Java 17+
- Spring Boot 3.x
- Spring WebFlux
- Spring Data R2DBC
- H2 Database con driver R2DBC
- JUnit 5, Mockito y WebTestClient
- JaCoCo
- Docker y Docker Compose

## Dominio

El dominio elegido es gestion de productos. Cada producto tiene:

- `id`
- `name`
- `description`
- `price`
- `stock`
- `active`

La tabla se crea automaticamente al iniciar la aplicacion mediante:

```text
src/main/resources/schema.sql
```

La base de datos es H2 en memoria, por lo que inicia vacia y los registros se crean mediante los endpoints de la API.

## Ejecutar con Docker

Desde la raiz del proyecto:

```bash
docker compose up --build
```

En segundo plano:

```bash
docker compose up --build -d
```

Ver estado:

```bash
docker compose ps
```

Ver logs:

```bash
docker compose logs -f product-service
```

Detener:

```bash
docker compose down
```

La API queda disponible en:

```text
http://localhost:8080
```

## Ejecutar localmente

Linux/macOS:

```bash
./mvnw spring-boot:run
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

## Ejecutar tests y generar cobertura

Linux/macOS:

```bash
./mvnw clean verify
```

Windows:

```powershell
.\mvnw.cmd clean verify
```

El reporte HTML de JaCoCo se genera en:

```text
target/site/jacoco/index.html
```

El build valida un minimo de 70% de cobertura en el paquete:

```text
com.example.productservice.product
```

## Endpoints

Base URL:

```text
http://localhost:8080/api/products
```

### Listar productos

```bash
curl http://localhost:8080/api/products
```

### Obtener producto por ID

```bash
curl http://localhost:8080/api/products/1
```

### Crear producto

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Monitor 27",
    "description": "QHD display",
    "price": 299.99,
    "stock": 8,
    "active": true
  }'
```

### Actualizar producto

```bash
curl -X PUT http://localhost:8080/api/products/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Monitor 27 Pro",
    "description": "QHD display with USB-C",
    "price": 349.99,
    "stock": 5,
    "active": true
  }'
```

### Eliminar producto

```bash
curl -X DELETE http://localhost:8080/api/products/1
```

## Probar con Postman

1. Levantar la aplicacion con `docker compose up --build -d`.
2. Crear una request `GET` a `http://localhost:8080/api/products`.
3. Crear una request `POST` a `http://localhost:8080/api/products`.
4. En `Body`, seleccionar `raw` y `JSON`.
5. Enviar un body como:

```json
{
  "name": "Mouse Gamer",
  "description": "Mouse RGB",
  "price": 59.90,
  "stock": 10,
  "active": true
}
```

## Modelo de error

Los errores se responden con una estructura estandar:

```json
{
  "timestamp": "2026-05-29T17:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Product 99 not found",
  "path": "/api/products/99"
}
```

## Estructura principal

```text
src/main/java/com/example/productservice
  ProductServiceApplication.java
  product/
    Product.java
    ProductRequest.java
    ProductResponse.java
    ProductRepository.java
    ProductService.java
    ProductController.java
  shared/
    ApiError.java
    BadRequestException.java
    ResourceNotFoundException.java
    GlobalErrorHandler.java
src/main/resources
  application.yml
  schema.sql
src/test/java/com/example/productservice/product
  ProductServiceTest.java
  ProductControllerTest.java
```
