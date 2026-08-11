# API de Gestión de Solicitudes de Soporte Técnico

## Descripción

Sistema completo de gestión de solicitudes de soporte técnico con autenticación JWT, gestión de usuarios y asignación de técnicos. Reemplaza el registro en papel y correos desordenados con una solución moderna basada en **Spring Boot 3.0+** (Backend) y **React 18+** (Frontend) con base de datos **MySQL 8.0**

## Objetivos

- Registrar solicitudes de soporte técnico.
- Consultar solicitudes existentes.
- Actualizar el estado y los datos de una solicitud.
- Gestionar usuarios con roles (ADMIN, TÉCNICO, CLIENTE).
- Asignar técnicos a solicitudes.
- Autenticar usuarios con JWT.
- Aplicar una arquitectura por capas: `controller`, `service`, `repository`, `model`.
- Implementar validaciones y manejo centralizado de errores.
- Proporcionar interfaz web amigable con React y Bootstrap.

## Estructura propuesta del proyecto

```text
sistema-soporte-tecnico/
├── backend/
│   ├── src/main/java/com/example/support/
│   │   ├── controller/
│   │   │   ├── AdminController.java
│   │   │   ├── AuthController.java
│   │   │   ├── ClienteController.java
│   │   │   └── TecnicoController.java
│   │   ├── service/
│   │   ├── repository/
│   │   ├── model/
│   │   ├── dto/
│   │   ├── security/
│   │   └── exception/
│   ├── src/main/resources/
│   │   └── application.properties
│   └── pom.xml
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   ├── services/
│   │   └── App.jsx
│   ├── package.json
│   └── .env
└── README.md
```

## Modelos principales

### Usuario
- `id`: Long
- `username`: String (Único)
- `password`: String (Encriptada con BCrypt)
- `email`: String (Único)
- `nombre`: String
- `apellido`: String
- `activo`: Boolean (Soft delete)
- `roles`: Set<Rol> (ADMIN, TÉCNICO, CLIENTE)
- `fechaCreacion`: LocalDateTime
- `fechaActualizacion`: LocalDateTime

### Rol
- `id`: Long
- `nombre`: String (ADMIN, TÉCNICO, CLIENTE)
- `descripcion`: String

### Solicitud
- `id`: Long
- `titulo`: String
- `descripcion`: String
- `estado`: String (NUEVA, EN_PROGRESO, RESUELTA)
- `prioridad`: String (BAJA, MEDIA, ALTA)
- `cliente`: Usuario
- `tecnico`: Usuario
- `observaciones`: String
- `fechaCreacion`: LocalDateTime
- `fechaActualizacion`: LocalDateTime

## Endpoints CRUD

### Autenticación
- `POST /api/auth/login` — Login de usuario
- `POST /api/auth/registro` — Registro de nuevo usuario
- `GET /api/auth/me` — Obtener datos del usuario actual

### Gestión de Usuarios (Admin)
- `POST /api/admin/usuarios/registrar` — Registrar usuario
- `POST /api/admin/clientes` — Crear cliente
- `POST /api/admin/tecnicos` — Crear técnico
- `GET /api/admin/usuarios` — Listar todos los usuarios
- `GET /api/admin/usuarios/{id}` — Obtener usuario por ID
- `GET /api/admin/usuarios/rol/TECNICO` — Listar técnicos
- `PUT /api/admin/usuarios/{id}` — Actualizar usuario
- `DELETE /api/admin/usuarios/{id}` — Desactivar usuario (soft delete)

### Gestión de Solicitudes (Técnico)
- `GET /api/tecnico/solicitudes` — Listar mis solicitudes asignadas
- `GET /api/tecnico/solicitudes/{id}` — Obtener solicitud asignada
- `PUT /api/tecnico/solicitudes/{id}/estado` — Cambiar estado de solicitud
- `PUT /api/tecnico/solicitudes/{id}/observaciones` — Agregar observaciones

### Gestión de Solicitudes (Admin)
- `GET /api/admin/solicitudes` — Listar todas las solicitudes
- `GET /api/admin/solicitudes/{id}` — Obtener solicitud por ID
- `PUT /api/admin/solicitudes/{id}/asignar` — Asignar técnico a solicitud
- `DELETE /api/admin/solicitudes/{id}` — Eliminar solicitud

## Validaciones

- Usar `@Valid` en los controladores.
- Validar campos obligatorios con `@NotNull`, `@NotBlank`.
- Validar longitud con `@Size`.
- Validar formato de email con `@Email`.
- Validar username único.
- Validar email único.
- Validar contraseña segura.

## Manejo de Errores

- Implementar un `@ControllerAdvice` global.
- Responder con JSON estructurado en errores.
- Incluir campos como `timestamp`, `status`, `error`, `message`, `path`.

### Clientes
- `GET /api/clientes` — Listar clientes.
- `POST /api/clientes` — Crear cliente.

### Técnicos
- `GET /api/tecnicos` — Listar técnicos.
- `POST /api/tecnicos` — Crear técnico.

## Validaciones

- Usar `@Valid` en los controladores.
- Validar campos obligatorios con `@NotNull`, `@NotBlank`.
- Validar longitud con `@Size`.
- Validar formato de email con `@Email`.

## Manejo de errores

- Implementar un `@ControllerAdvice` global.
- Responder con JSON estructurado en errores.
- Incluir campos como `timestamp`, `status`, `error`, `message`, `path`.

## Ejemplo de petición para crear una solicitud

```json
{
  "username": "juan_perez",
  "password": "SecurePass123!",
  "email": "juan@example.com",
  "nombre": "Juan",
  "apellido": "Pérez",
  "rol": "CLIENTE"
}
```

## Flujo de desarrollo

Modelar las entidades Usuario, Rol, Solicitud.
Crear clases DTO/entidad.
Implementar interfaces de repositorio con Spring Data JPA.
Crear servicios con lógica de negocio.
Crear controladores REST con validaciones.
Implementar seguridad con JWT.
Crear componentes React para la interfaz.
Probar manualmente con Postman o Swagger.

## Dependencias recomendadas

### Backend

Spring Boot Starter Web
Spring Boot Starter Security
Spring Boot Starter Data JPA
Spring Boot Starter Validation
MySQL Connector Java
JWT (jjwt)
Lombok
Springdoc OpenAPI / Swagger

### Frontend

React
React Router
Axios
Bootstrap
React Bootstrap

## Pruebas Funcionales

Usar Postman o Insomnia para verificar todos los endpoints CRUD:

Login
Crear usuario
Listar usuarios
Crear solicitud
Asignar técnico
Cambiar estado de solicitud

## Cómo ejecutar

### Requisitos Previos

Antes de ejecutar el proyecto, asegúrate de tener instalado:

- **Java 17 o superior**
- **Maven 3.8 o superior**
- **MySQL 8.0 o superior**
- **Node.js 16 o superior**
- **npm 8 o superior**


### Clonar el Repositorio
git clone https://github.com/orlandoCalderon7/Soporte_Tecnico

### Instalar Dependencias

mvn clean install

### Ejecutar Backend

mvn spring-boot:run

http://localhost:8080/api

### Ejecutar Frontend

cd frontend

### Instalar Dependencias

npm install

### Ejecutar Frontend

npm start

Frontend: http://localhost:3000

## Acceso a la aplicación

- Swagger UI: http://localhost:8080/swagger-ui.html

## Pruebas funcionales

- Usar Postman para verificar todos los endpoints CRUD.

## Notas finales

Esta API funciona con base de datos MySQL en tiempo de ejecución. Implementa las mejores prácticas de:

Arquitectura por capas (MVC)
RESTful API design
Seguridad con JWT
Validación de datos
Manejo de excepciones
Interfaz de usuario responsiva
Base de datos relacional
