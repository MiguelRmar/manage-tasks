# Proyecto: Gestor de Tareas (Sysman Test)

Este repositorio contiene la solución completa para la prueba técnica, integrando una base de datos Oracle 23c, un backend en Spring Boot 3 y un frontend en Angular 17.

## 🏗️ Arquitectura

-   **Base de Datos**: Oracle Database 23c Free. Lógica de negocio encapsulada en el paquete PL/SQL `TASK_PKG`.
-   **Backend**: Spring Boot 3 + JDBC. Implementado con **JAX-RS (Jersey)**.
-   **Frontend**: Angular 17. Uso de **Signals** para manejo de estado y diseño moderno con CSS Vanilla.
-   **Seguridad**: JWT (JSON Web Token) para asegurar los endpoints de tareas.
-   **Migraciones**: Flyway para el versionado de la base de datos.

---

## 📋 Prerrequisitos

-   [Docker Desktop](https://www.docker.com/products/docker-desktop/)
-   [Java 21 (JDK)](https://adoptium.net/) (Si se ejecuta localmente)
-   [Node.js (v18+)](https://nodejs.org/) (Si se ejecuta localmente)

---

## 🚀 Cómo Ejecutar el Proyecto

### Opción A: Usando Docker (Recomendado)

Esta opción levanta la base de datos, el backend y el frontend automáticamente.

1.  Asegúrate de que los puertos `8080`, `4200` (o `80`) y `1521` estén libres.
2.  Desde la raíz del proyecto, ejecuta:
    ```bash
    docker-compose up -d --build
    ```
3.  Accede a la aplicación en: **[http://localhost](http://localhost)**

### Opción B: Ejecución Manual (Desarrollo)

#### 1. Base de Datos (Docker)
Levanta solo el contenedor de Oracle:
```bash
docker-compose up -d db
```
*Espera a que el contenedor esté en estado 'healthy' (aprox. 1-2 min por primera vez).*

#### 2. Backend
```bash
cd backend
# Asegúrate de usar Java 21
mvn spring-boot:run
```
-   API Root: `http://localhost:8080/api/v1`

#### 3. Frontend
```bash
cd frontend
npm install
npm start
```
-   App URL: `http://localhost:4200`

---

## 📄 Documentación de la API

La API está documentada usando **OpenAPI 3.0 (Swagger)**. Una vez que el backend esté en ejecución, puedes acceder a la documentación interactiva en:

-   **Swagger UI**: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
-   **OpenAPI Spec (JSON)**: [http://localhost:8080/api/openapi.json](http://localhost:8080/api/openapi.json)

Desde Swagger UI, puedes probar directamente todos los endpoints de autenticación y tareas. Recuerda usar el botón **"Authorize"** para pegar tu token JWT después de hacer login.

---

## 🔐 Credenciales y Acceso

| Usuario | Contraseña | Rol |
| :--- | :--- | :--- |
| `admin` | `admin123` | Administrador / Usuario Base |

### Datos de Conexión DB (Oracle)
-   **Host**: `localhost`
-   **Port**: `1521`
-   **Service Name**: `FREEPDB1`
-   **User/Schema**: `sysman` / `sysman`

---

## 📁 Estructura del Proyecto

-   `db/`: Migraciones Flyway estructuradas por DDL, DML y Packages.
-   `backend/`: Código fuente de la API REST, seguridad y lógica de persistencia.
-   `frontend/`: Aplicación Angular con arquitectura por features.

---

## ✅ Funcionalidades Implementadas

-   [x] CRUD de tareas vía Procedimientos Almacenados.
-   [x] Filtrado por título y estado de completitud (en DB).
-   [x] Paginación desde base de datos.
-   [x] Autenticación JWT.
-   [x] Documentación interactiva con OpenAPI/Swagger.
-   [x] Frontend reactivo con Signals y persistencia de sesión.
