# Emergencies Server

API backend para la aplicación de emergencias (SGUH). Proyecto Spring Boot escrito en Java 21 que expone endpoints REST para gestionar pacientes, camas, pruebas diagnósticas, personal y estadísticas, y además provee un broker WebSocket STOMP para notificaciones en tiempo real.

## Resumen rápido
- Java 21, Spring Boot 4
- Seguridad: JWT (stateless) con revocación por blacklist
- Persistencia: PostgreSQL (JPA/Hibernate)
- WebSocket STOMP en `/ws` (topics `/topic`, `/queue`)
- Puerto por defecto: 8443 (HTTPS)

## Contenido
- `src/main/java` - código fuente
- `src/main/resources/application.properties` - configuración principal
- `src/main/resources/keystore.p12` - keystore TLS (ejemplo)

## Requisitos
- JDK 21
- Maven (opcional, se incluye `mvnw`/`mvnw.cmd`)
- PostgreSQL (o ajustar `spring.datasource.*` para otra DB)

## Configuración importante (en `application.properties`)
Las propiedades principales que puedes necesitar editar:

- `server.port` (por defecto `8443`)
- `server.ssl.*` (keystore y password)
- `jwt.secret` - clave secreta para firmar JWT (ajústala para producción)
- `jwt.expiration-ms` - tiempo de expiración en milisegundos (por defecto `28800000` = 8h)
- `spring.datasource.url` / `spring.datasource.username` / `spring.datasource.password` - conexión a PostgreSQL
- `spring.jpa.hibernate.ddl-auto` - control del esquema (`none` por defecto)

Puedes sobrescribir propiedades mediante variables de entorno o argumentos `-D` al ejecutar (p. ej. `-Dspring.datasource.password=...`).

## Construir y ejecutar (Windows PowerShell)
Usa el wrapper incluido (`mvnw.cmd`) para construir y ejecutar:

```powershell
# Compilar
.
# Si prefieres, usa: .\mvnw.cmd clean package -DskipTests
.
```

El proyecto ya incluye `mvnw`/`mvnw.cmd`. Para ejecutar en modo desarrollo (desde la raíz del proyecto):

```powershell
# Ejecutar con el wrapper (arranca en HTTPS en el puerto configurado)
.\mvnw.cmd spring-boot:run

# O ejecutar el JAR tras empaquetar
.\mvnw.cmd clean package -DskipTests
java -jar target\server-0.0.1-SNAPSHOT.jar
```

Si no quieres HTTPS en local, puedes deshabilitar SSL temporalmente en `application.properties` (`server.ssl.enabled=false`) o ejecutar con un perfil que sobrescriba esa propiedad.

## Ejecutar tests

```powershell
.\mvnw.cmd test
```

## Endpoints principales (resumen)
Base: `/api`

- Auth
  - POST `/api/auth/login` - login (envía JSON {username, password}), devuelve JWT
  - POST `/api/auth/logout` - invalidar token (Authorization: Bearer <token>)
  - GET `/api/auth/me` - obtener info del usuario actual

- Pacientes (`/api/pacientes`)
  - POST `/registrar` - registrar paciente
  - POST `/{id}/triaje` - asignar triaje
  - PUT `/{id}/triaje` - modificar triaje
  - POST `/{id}/alta` - dar de alta
  - GET `/activos` - listar pacientes activos
  - GET `/{id}` - obtener por id
  - GET `/historial/{numeroIdentificacion}` - historial
  - GET `/mis-pacientes` - obtener pacientes asignados a un profesional

- Camas (`/api/camas`)
  - POST `/` - crear cama
  - GET `/` - listar
  - GET `/{id}` - obtener
  - PUT `/{id}/estado` - cambiar estado
  - DELETE `/{id}` - deshabilitar

- Pruebas (`/api/pruebas`)
  - POST `/solicitar` - solicitar prueba
  - PUT `/{id}/estado` - actualizar estado
  - GET `/paciente/{pacienteId}` - pruebas de un paciente
  - GET `/pendientes` - listar pendientes

- Staff (`/api/staff`)
  - GET `/working` - personal activo del turno

- Estadísticas (`/api/estadisticas`)
  - GET `` - estadísticas completas (nivel según rol)

- WebSocket (STOMP)
  - Endpoint: `/ws` (SockJS habilitado)
  - Broker: `/topic`, `/queue`

> Nota: algunos endpoints usan una convención RPC/acción (p. ej. `/solicitar`, `/{id}/alta`) en lugar de ser puramente CRUD RESTful. Esto es intencional y práctico para flujos de dominio.

## Autenticación y seguridad
- JWT: enviar cabecera `Authorization: Bearer <token>` en las peticiones protegidas
- Tokens generados en `AuthService` y validados por `JwtAuthenticationFilter`
- Revocación: logout guarda el `jti` del token en la tabla `TokenBlacklist`; el filtro rechaza tokens en la blacklist
- Expiración: `jwt.expiration-ms` controla la expiración (8 horas por defecto)

Ejemplo de login (curl, ignorando verificación TLS para desarrollo):

```bash
curl -k -X POST https://localhost:8443/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"secret"}'
```

Ejemplo petición protegida:

```bash
curl -k https://localhost:8443/api/pacientes/activos \
  -H "Authorization: Bearer <TOKEN>"
```

## Base de datos
- PostgreSQL por defecto. Ajusta `spring.datasource.*`.
- Las entidades JPA están en `com.emergencies.server.model`.
- `spring.jpa.hibernate.ddl-auto=none` por defecto (espera que la BD y migraciones estén gestionadas aparte).

## Notas para desarrollo
- La app usa Java records para DTOs (compatibles con Jackson) — no requieren `Serializable`.
- El código incluye un keystore de ejemplo; reemplázalo por uno válido antes de producción.
- Para pruebas WebSocket usar clientes STOMP (ej. `stompjs` en frontend) apuntando a `wss://<host>:<port>/ws`.

## Contribuir
1. Fork del repositorio
2. Crear branch con feature o bugfix
3. PR con una descripción clara y tests si aplica

## Licencia
(Indicar licencia del proyecto aquí)

## Contacto
Para dudas o problemas abrir un issue en GitHub.

