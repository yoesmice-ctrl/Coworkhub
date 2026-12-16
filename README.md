# CoWorkHub

API REST y frontend web para la **gestión de una red de coworking**: sedes, salas, miembros con planes de membresía, disponibilidad y reservas con cálculo de costos, cancelaciones y control de acceso por rol.

> **Estado del proyecto:** en desarrollo, por bloques. La API (bloques 1 a 4) está completa y funcionando; falta el Bloque 5.

| Bloque | Contenido | Estado |
|---|---|---|
| 1 | `pom.xml`, configuración, `Clock`, enums, entidades JPA e `import.sql` | Listo |
| 2 | Repositorios (con bloqueo pesimista), DTOs `record`, excepciones y `@RestControllerAdvice` | Listo |
| 3 | Spring Security + JWT y Swagger/OpenAPI | Listo |
| 4 | Servicios (reglas de negocio RN-01 a RN-13) y controladores REST | Listo |
| 5 | Frontend, colección de pruebas (Insomnia, 14 escenarios) y README final | En curso |

## Tecnologías

| Área | Tecnología |
|---|---|
| Lenguaje | Java 21 |
| Framework | Spring Boot 4.1.x (Web MVC, Data JPA, Validation, Actuator) |
| Seguridad | Spring Security + JWT (expiración de 60 minutos) |
| Base de datos | MySQL 8.4 |
| Documentación | springdoc-openapi (Swagger UI) |
| Pruebas de API | Insomnia (colección `coworkhub-insomnia.json`) |
| Utilidades | Lombok |
| Frontend | HTML, CSS y JavaScript (vanilla) |
| Build | Maven |

## Arquitectura

Aplicación en **tres capas**:

| Capa | Paquete | Responsabilidad |
|---|---|---|
| Presentación | `presentation` | Controladores REST y DTOs (`record` de Java 21 con `@Valid`). Las entidades nunca se exponen |
| Negocio | `business` | Servicios (interfaz + implementación), reglas de negocio y excepciones |
| Persistencia | `persistence` | Entidades JPA, enums y repositorios |

Decisiones de diseño:

- Inyección de dependencias **por constructor**.
- `@Transactional` en las operaciones de escritura.
- Se inyecta `java.time.Clock` en lugar de usar `LocalDateTime.now()`, de modo que las reglas que dependen del tiempo se puedan probar con un reloj fijo.
- Las reservas simultáneas sobre la misma sala se evitan con **bloqueo pesimista** (`@Lock(LockModeType.PESSIMISTIC_WRITE)`).
- Todos los errores devuelven el mismo formato JSON (ver más abajo).

## Puesta en marcha

### Requisitos

- JDK 21
- Maven 3.9 o superior
- MySQL 8.4 en `localhost:3306`

### 1. Crear la base de datos

Ejecuta una sola vez, como administrador de MySQL, el script `docs/mysql-setup.sql`. Crea la base `coworkhub` y el usuario `coworkhub`.

### 2. Ejecutar la aplicación

```bash
mvn spring-boot:run
```

O desde el IDE, ejecutando la clase `CoWorkHubApplication`. La API queda en `http://localhost:8081`.

> **Importante:** el proyecto usa `spring.jpa.hibernate.ddl-auto=create`. En **cada arranque** se recrea el esquema y se vuelven a cargar los datos de `import.sql`. Cualquier dato creado durante una sesión se pierde al reiniciar.

### Variables de entorno

| Variable | Descripción |
|---|---|
| `SERVER_PORT` | Puerto de la API. Por defecto `8081` |
| `DB_PASSWORD` | Contraseña del usuario de MySQL |
| `JWT_SECRET` | Secreto para firmar los tokens (mínimo 32 caracteres). Si no se define, se usa un valor de desarrollo, que **no debe usarse en producción** |

### URLs

Base: `http://localhost:8081`

| Recurso | URL |
|---|---|
| Swagger UI | `/doc/swagger-ui.html` |
| Definición OpenAPI | `/v3/api-docs` |
| Estado de la aplicación | `/actuator/health` |

## Datos de prueba

`src/main/resources/import.sql` (con copia en `migration.sql`) carga datos iniciales con fechas relativas al día de ejecución: **2 sedes, 5 salas** (una inactiva, con equipamiento), **4 equipamientos, 3 servicios adicionales, 3 planes, 5 miembros** (uno suspendido), **4 usuarios** y **15 reservas** en distintos estados, algunas con servicios.

| Usuario | Contraseña | Rol | Miembro asociado |
|---|---|---|---|
| `admin` | `admin123` | `ADMIN` | — |
| `recepcion` | `recepcion123` | `RECEPTIONIST` | — |
| `carlos` | `miembro123` | `MEMBER` | Carlos Ramírez (plan Pro) |
| `laura` | `miembro123` | `MEMBER` | Laura Gómez (plan Basic) |

Las contraseñas se guardan con **BCrypt**. Estas credenciales son solo para pruebas.

## Modelo de datos

| Entidad | Tabla | Relaciones |
|---|---|---|
| `Location` | `locations` | 1 a N con `Room` |
| `Room` | `rooms` | N a 1 con `Location`; N a N con `Equipment` (tabla `room_equipment`) |
| `Equipment` | `equipment` | N a N con `Room` |
| `MembershipPlan` | `membership_plans` | 1 a N con `Member` |
| `Member` | `members` | N a 1 con `MembershipPlan` |
| `UserAccount` | `user_accounts` | 1 a 1 opcional con `Member` (`ADMIN` y `RECEPTIONIST` no tienen miembro) |
| `Booking` | `bookings` | N a 1 con `Room` y `Member`; 1 a N con `BookingItem` |
| `AdditionalService` | `additional_services` | 1 a N con `BookingItem` |
| `BookingItem` | `booking_items` | N a 1 con `Booking` y `AdditionalService` |

Enumeraciones:

| Enum | Valores |
|---|---|
| `RoomType` | `MEETING_ROOM`, `PRIVATE_OFFICE`, `DESK` |
| `MemberStatus` | `ACTIVE`, `SUSPENDED` |
| `BookingStatus` | `PENDING`, `CONFIRMED`, `COMPLETED`, `CANCELLED` |
| `Role` | `ADMIN`, `RECEPTIONIST`, `MEMBER` |

## Reglas de negocio

| Regla | Descripción |
|---|---|
| RN-01 | No puede haber traslape entre reservas `PENDING` o `CONFIRMED` de la misma sala. Si una termina justo cuando empieza otra, sí se permite |
| RN-02 | Duración de 30 minutos a 8 horas, en múltiplos de 30 minutos, y que empiece y termine el mismo día |
| RN-03 | Dentro del horario de la sede, en el futuro y con al menos 1 hora de anticipación |
| RN-04 | La sala debe estar activa y los asistentes no pueden superar su capacidad |
| RN-05 | Solo reservan los miembros `ACTIVE` |
| RN-06 | Las reservas activas futuras de un miembro no pueden superar el `maxActiveBookings` de su plan |
| RN-07 | Costo: las horas incluidas del plan en el mes valen $0; las excedentes se cobran a `hourlyRate × (1 − overageDiscount/100)`. Los servicios cuestan `cantidad × precio`, y el precio se guarda al momento de agregarlos |
| RN-08 | Cancelación: con 24 horas o más de anticipación, cargo 0 y se devuelven las horas. Entre 24 y 2 horas, cargo del 50% del costo de la sala. Con menos de 2 horas o ya iniciada, no se puede cancelar (`409`) |
| RN-09 | Estados: `PENDING → CONFIRMED → COMPLETED`, o `PENDING`/`CONFIRMED → CANCELLED`. No hay otras transiciones |
| RN-10 | Los servicios solo se agregan o quitan si la reserva está `PENDING` |
| RN-11 | Unicidad de `documentNumber`, `email`, `username`, nombre de sala dentro de su sede, y nombre de equipamiento, servicio y plan |
| RN-12 | No se elimina lo que está en uso: sede con salas, plan con miembros, sala o miembro con reservas, equipamiento o servicio usado (`409`) |
| RN-13 | Seguridad por rol y por propiedad del recurso: un `MEMBER` solo accede a lo suyo (`403` si intenta ver o modificar algo ajeno) |

## Formato de errores

Todo error responde con esta estructura:

```json
{
  "error": "Mensaje descriptivo",
  "codigo": "RN-01",
  "timestamp": "2026-12-11T18:30:00Z"
}
```

| Código HTTP | Cuándo |
|---|---|
| `400` | Error de validación de datos |
| `401` | Sin token o token inválido |
| `403` | Sin permiso o recurso de otro usuario |
| `404` | El recurso no existe |
| `409` | Violación de una regla de negocio o dato duplicado |

Las reglas de negocio nunca responden `500`.

## Endpoints

### Autenticación y plataforma

| Método | Ruta | Acceso |
|---|---|---|
| `POST` | `/auth/login` | Público (devuelve un JWT) |
| `GET` | `/auth/perfil` | Autenticado (usuario, rol y `miembroId`) |
| `GET` | `/actuator/health` | Público |
| `GET` | `/doc/swagger-ui.html`, `/v3/api-docs` | Público |

### Catálogos

Rutas: `/api/sedes`, `/api/salas`, `/api/equipamientos`, `/api/servicios-adicionales` y `/api/planes`.

| Método | Ruta | Acceso |
|---|---|---|
| `GET` | lista y `/{id}` (`/api/salas` acepta `?sedeId=`) | Autenticado |
| `POST`, `PUT /{id}`, `DELETE /{id}` | cada catálogo | Solo `ADMIN` |

### Miembros (`/api/miembros`)

| Método | Ruta | Acceso |
|---|---|---|
| `GET` | `?nombre=&estado=` | `ADMIN`, `RECEPTIONIST` |
| `GET` | `/{id}` | `ADMIN`, `RECEPTIONIST`; `MEMBER` solo el suyo |
| `POST` | `/api/miembros` (crea miembro y cuenta de usuario) | `ADMIN`, `RECEPTIONIST` |
| `PUT` | `/{id}` (nombre, email y plan) | `ADMIN`, `RECEPTIONIST` |
| `PATCH` | `/{id}/suspender` y `/{id}/activar` | `ADMIN`, `RECEPTIONIST` |
| `DELETE` | `/{id}` | `ADMIN`, `RECEPTIONIST` |
| `GET` | `/{id}/consumo?mes=yyyy-MM` (horas incluidas, usadas, restantes y excedentes) | `ADMIN`, `RECEPTIONIST`; `MEMBER` solo el suyo |

### Disponibilidad

| Método | Ruta | Acceso |
|---|---|---|
| `GET` | `/api/disponibilidad?sedeId=&fecha=&horaInicio=&horaFin=&capacidadMinima=&equipamientoIds=` | Autenticado |

### Reservas (`/api/reservas`)

| Método | Ruta | Acceso |
|---|---|---|
| `POST` | `/api/reservas` (responde `201` con el costo) | `ADMIN`, `RECEPTIONIST`; `MEMBER` solo a su nombre |
| `GET` | `/{id}` | `ADMIN`, `RECEPTIONIST`; `MEMBER` solo la suya |
| `GET` | `?miembroId=&salaId=&fecha=&estado=` | `ADMIN`, `RECEPTIONIST`; `MEMBER` solo su `miembroId` |
| `POST` | `/{id}/servicios` | `ADMIN`, `RECEPTIONIST`; `MEMBER` solo la suya |
| `DELETE` | `/{id}/servicios/{servicioId}` | `ADMIN`, `RECEPTIONIST`; `MEMBER` solo la suya |
| `POST` | `/{id}/confirmar` | `ADMIN`, `RECEPTIONIST` |
| `POST` | `/{id}/cancelar` | `ADMIN`, `RECEPTIONIST`; `MEMBER` solo la suya |
| `POST` | `/{id}/completar` | `ADMIN`, `RECEPTIONIST` |

## Pruebas de la API (Insomnia)

La colección `coworkhub-insomnia.json` está en la raíz del repositorio. Para usarla:

1. Abre Insomnia y ve a **Import** para cargar el archivo.
2. En el entorno base, `base_url` es `http://localhost:8081`.
3. Ejecuta el login del usuario con el que quieras probar; el token JWT se reutiliza en las demás peticiones.

La colección se organiza en las carpetas **Auth**, **Miembros**, **Catalogo** y **Reservas**. El archivo también se puede importar en Postman.

## Escenarios de aceptación

Se cubren con la colección de Insomnia (Bloque 5).

| # | Escenario | Resultado |
|---|---|---|
| 1 | Reservar una sala libre con 2 servicios | `201` con el costo calculado |
| 2 | Reservar en un horario que se cruza con otra reserva | `409` (RN-01) |
| 3 | Reservar de 10:00 a 11:00 cuando otra va de 09:00 a 10:00 | `201` |
| 4 | Reservar 45 minutos, o fuera del horario de la sede | `409` |
| 5 | Cancelar con 48 horas de anticipación | `200`, cargo 0 |
| 6 | Cancelar con 5 horas de anticipación | `200`, cargo del 50% |
| 7 | Cancelar con 2 horas de anticipación | `409` |
| 8 | Confirmar una reserva cancelada | `409` |
| 9 | Un miembro consulta la reserva de otro | `403` |
| 10 | Llamar un endpoint protegido sin token o con token alterado | `401` |
| 11 | Eliminar una sala con reservas futuras | `409` |
| 12 | Crear una sede sin nombre | `400` |
| 13 | Dos solicitudes simultáneas para la misma sala y horario | Una `201` y otra `409` |
| 14 | Listar miembros con `?estado=SUSPENDED` | `200`, solo los suspendidos |

## Estructura del proyecto

```
coworkhub
├── coworkhub-insomnia.json   Colección de pruebas de la API
├── docs/                     Script de creación de la base de datos
├── pom.xml
└── src/main
    ├── java/com/coworkhub
    │   ├── CoWorkHubApplication.java
    │   ├── config/           Clock, seguridad (JWT) y OpenAPI
    │   ├── persistence/
    │   │   ├── entity/       Entidades JPA
    │   │   ├── enums/        Enumeraciones
    │   │   └── repository/   Repositorios
    │   ├── business/         Servicios y excepciones
    │   └── presentation/     Controladores y DTOs
    └── resources
        ├── application.properties
        ├── import.sql        Datos iniciales
        └── migration.sql     Copia de import.sql
```

## Autor

Yojhan Vega ([@yoesmice-ctrl](https://github.com/yoesmice-ctrl))
