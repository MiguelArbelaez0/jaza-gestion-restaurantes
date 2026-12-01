# JAZA | Consultoría para Restaurantes

Portal web para acompañar el flujo comercial de JAZA: una empresa de consultoría para restaurantes y empresas del sector gastronómico. La versión 1.0.0 cubre desde la solicitud pública de cotización hasta la aceptación de una propuesta y el inicio de una asesoría.

La interfaz y los mensajes están en español y se adaptan a pantallas móviles. El catálogo de servicios y los registros incluidos son **datos ficticios de demostración**; deben validarse antes de invitar clientes reales.

## Flujo de la versión 1

1. El cliente consulta los servicios de ejemplo y envía una solicitud sin crear cuenta.
2. El equipo JAZA inicia sesión, filtra solicitudes, actualiza el estado y guarda notas privadas.
3. JAZA define manualmente alcance, entregables, plazo, precio, moneda y vigencia. Cada ajuste crea una versión nueva con historial.
4. El equipo comparte un enlace privado por el canal que prefiera. El cliente ve solo la propuesta y puede aceptarla o enviar comentarios de ajuste.
5. La aceptación registra fecha, cliente y versión exacta. El panel muestra la asesoría y sus entregables acordados. La aceptación concurrente queda protegida por bloqueo de la solicitud y una restricción única en base de datos.

Pagos, facturación, agenda, notificaciones automáticas y seguimiento detallado de asesorías quedan fuera de esta versión.

## Arquitectura

- **Frontend:** Angular 20, TypeScript, formularios reactivos y diseño adaptable.
- **Backend:** Java 21, Spring Boot 3.4, Spring Security, JWT y Spring Data JPA.
- **Persistencia:** PostgreSQL 16. Flyway crea el esquema y carga registros sintéticos para la demo.
- **API:** REST bajo `/api`; documentación OpenAPI y Swagger UI.
- **Entorno local:** Docker Compose para PostgreSQL, API y web.
- **Pruebas:** JUnit 5, Spring Boot Test y Testcontainers con PostgreSQL real.
- **CI:** GitHub Actions ejecuta las pruebas de integración del backend y compila Angular.

## Ejecutar localmente

Requisitos: Docker Desktop iniciado con contenedores Linux. No hace falta instalar Java, Maven, Node ni Angular CLI para levantar la aplicación con Compose.

```powershell
Copy-Item .env.example .env
# Edita .env y reemplaza los secretos/credenciales de demostración antes de usar el portal.
docker compose up --build
```

- Portal público: <http://localhost:4200>
- Acceso del equipo: <http://localhost:4200/equipo>
- API: <http://localhost:8080>
- Swagger UI: <http://localhost:8080/swagger-ui.html>
- OpenAPI JSON: <http://localhost:8080/v3/api-docs>

Define usuario y contraseña de acceso en `.env`. Cambia `JAZA_ADMIN_USERNAME`, `JAZA_ADMIN_PASSWORD`, `JWT_SECRET` y las credenciales PostgreSQL antes de iniciar el entorno. `.env.example` solo contiene marcadores; reemplázalos por valores locales. No subas `.env` ni datos reales al repositorio.

Para detener Compose: `docker compose down`. Para borrar también la base de demostración local: `docker compose down -v`.

### Desarrollo sin Compose

Con Java 21, Maven, Node 22 y PostgreSQL 16 instalados:

```powershell
# Terminal 1: API
cd backend
mvn spring-boot:run

# Terminal 2: Angular
cd frontend
npm ci
npm start
```

La configuración de desarrollo de Angular reenvía `/api` a `http://localhost:8080`. Configura las variables de conexión y credenciales según `.env.example`.

## Pruebas y compilación

Las pruebas de integración necesitan Docker disponible para Testcontainers:

```powershell
mvn -f backend/pom.xml test
```

Compilación del frontend:

```powershell
cd frontend
npm ci
npm run build
```

La suite cubre el recorrido solicitud → propuesta → aceptación → asesoría, la concurrencia de dos aceptaciones, enlaces vencidos o reemplazados, privacidad de notas y solicitudes de ajuste.

## Ramas y versión

- `main`: versiones estables.
- `develop`: integración.
- `feature/solicitud-cotizacion`, `feature/panel-jaza`, `feature/propuestas` y `feature/aceptacion`: funcionalidades.
- Etiqueta estable: `v1.0.0`.

No se crea repositorio remoto ni se publica una demo desde este trabajo.

## Validar con JAZA antes de invitar clientes

- Catálogo real de servicios, nombres, alcance y resultados que se pueden prometer.
- Cómo presenta JAZA los plazos, entregables, moneda e impuestos en cada propuesta.
- Quiénes necesitan acceso al panel y cuál será el proceso para cambiar las credenciales iniciales.
- Texto de tratamiento de datos personales y canales de contacto que deben mostrarse.
- Si la solicitud de ajustes debe pedir una respuesta o fecha objetivo concreta.

Los registros de demostración usan nombres de negocios de prueba y correos `example.com`; la propuesta semilla puede abrirse en <http://localhost:4200/p/55555555-5555-4555-8555-555555555555>.
