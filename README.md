# Proyecto: Gestor de Tareas (Sysman Test)

Este repositorio contiene la solución completa para la prueba técnica, integrando una base de datos Oracle PL/SQL, un backend en Spring Boot y un frontend en Angular.

## Arquitectura

-   **Base de Datos**: Oracle Database 23c Free (Docker). Lógica de negocio encapsulada en paquetes PL/SQL (`TASK_PKG`).
-   **Backend**: Java 21 + Spring Boot 3. Conexión a DB vía JDBC usando `SimpleJdbcCall` para invocar procedimientos almacenados.
-   **Frontend**: Angular 17+. Arquitectura Limpia, Componentes Standalone y manejo de estado con **Signals**.

---

## Prerrequisitos Globales

Asegúrate de tener instalado:
-   [Docker Desktop](https://www.docker.com/products/docker-desktop/)
-   [Java 21 (JDK)](https://adoptium.net/) (Recomendado usar [SDKMAN!](https://sdkman.io/))
-   [Node.js (LTS v18/v20)](https://nodejs.org/)

---

## 🚀 Guía de Ejecución

Sigue estos pasos en orden para levantar toda la aplicación.

### 1. Base de Datos (Oracle)

Ejecuta el contenedor de Docker que tendrá la base de datos Oracle.

```bash
# En la raíz del proyecto
docker-compose up -d
```

-   **Verificación**: Ejecuta `docker ps` y espera a que el estado sea `healthy` (puede tardar unos minutos la primera vez).
-   **Credenciales**:
    -   Host: `localhost`
    -   Puerto: `1521`
    -   Usuario: `sysman`
    -   Contraseña: `sysman`
    -   SID/Service Name: `FREE`

Los scripts de inicialización (`db/init.sql`) se ejecutan automáticamente al crear el contenedor.

### 2. Backend (Spring Boot)

El backend expone la API REST en el puerto `8080`.

>**Nota Importante**: Debido a restricciones de red, se ha incluido un archivo `settings.xml` en la carpeta `backend` para asegurar la descarga de dependencias desde Maven Central.

```bash
cd backend

# Asegúrate de usar Java 21
sdk use java 21.0.2-open  # O configura tu JAVA_HOME manualmente

# Compilar y Ejecutar
./mvnw -s settings.xml clean spring-boot:run
```

-   El servidor iniciará en: `http://localhost:8080`
-   Puedes probar que está corriendo: `curl http://localhost:8080/tasks`

### 3. Frontend (Angular)

El frontend es una aplicación SPA que consume la API del backend.

```bash
cd frontend

# Instalar dependencias (solo la primera vez)
npm install

# Iniciar servidor de desarrollo
npm start
```

-   La aplicación abrirá en: **[http://localhost:4200](http://localhost:4200)**
-   El frontend incluye un proxy (`proxy.conf.json`) para redirigir las llamas `/api` al backend (`localhost:8080`) configurada automáticamente.

---

## Estructura del Repositorio

```bash
.
├── db/                  # Scripts SQL y PL/SQL
│   ├── 01_ddl/          # Tablas, Secuencias, Triggers
│   ├── 03_packages/     # Paquetes (TASK_PKG)
│   └── init.sql         # Script maestro
├── backend/             # Proyecto Spring Boot
│   ├── src/main/java    # Código fuente Java
│   └── pom.xml          # Dependencias Maven
├── frontend/            # Proyecto Angular
│   ├── src/app/         # Componentes y Servicios (Core, Features)
│   └── angular.json     # Configuración Angular
└── docker-compose.yml   # Orquestación de contenedores
```
