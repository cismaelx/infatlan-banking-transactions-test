# INFATLAN Banking Transactions

Sistema web para la administración de clientes, cuentas bancarias y transacciones financieras.

Esta carpeta contiene la versión completada del ejercicio práctico de INFATLAN, incorporando backend, frontend, migraciones de base de datos, documentación técnica y configuración con Docker Compose.

## Tecnologías utilizadas

### Backend

* Java 17
* Spring Boot 4.1.0
* Spring Web MVC
* Spring Data JPA
* Hibernate
* Bean Validation
* Flyway
* PostgreSQL
* Maven

### Frontend

* Angular 19
* TypeScript
* HTML
* SCSS
* RxJS
* Nginx

### Infraestructura

* Docker
* Docker Compose
* PostgreSQL 16
* Nginx

## Funcionalidades principales

El sistema permite administrar las siguientes operaciones:

### Clientes

* Registrar clientes.
* Consultar clientes.
* Buscar clientes.
* Ver información detallada.
* Actualizar datos.
* Dar de baja clientes.

### Cuentas bancarias

* Crear cuentas para clientes.
* Consultar cuentas.
* Buscar cuentas.
* Ver el detalle de una cuenta.
* Actualizar información.
* Dar de baja cuentas.
* Consultar el saldo disponible.

### Transacciones

* Registrar créditos.
* Registrar débitos.
* Realizar transferencias entre cuentas.
* Consultar el historial de transacciones.
* Consultar el detalle de una transacción.
* Registrar saldos anteriores y posteriores a cada operación.

## Ejecución con Docker Compose

### Requisitos

Para levantar el proyecto únicamente necesitamos tener instalado:

* Docker
* Docker Compose

### Levantar el proyecto

Desde la carpeta raíz del proyecto, donde se encuentra el archivo `docker-compose.yml`, ejecutamos:

```bash
docker compose up --build
```

Este comando construirá e iniciará automáticamente:

* La base de datos PostgreSQL
* El backend de Spring Boot
* El frontend de Angular

Una vez iniciados los contenedores, podemos acceder a la aplicación desde:

```text
http://localhost:4200
```

El backend estará disponible en:

```text
http://localhost:8081
```