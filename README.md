<p align="center">
  <img src=".github/assets/jaza-banner.svg" alt="JAZA | Consultoría para Restaurantes" width="100%">
</p>

<p align="center">
  <a href="https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes/actions/workflows/ci.yml/badge.svg?branch=main"></a>
  <img alt="Java 21" src="https://img.shields.io/badge/Java-21-53765b?logo=openjdk&logoColor=white">
  <img alt="Angular" src="https://img.shields.io/badge/Angular-20-b34b48?logo=angular&logoColor=white">
  <img alt="PostgreSQL" src="https://img.shields.io/badge/PostgreSQL-16-526d91?logo=postgresql&logoColor=white">
  <img alt="Versión" src="https://img.shields.io/badge/versi%C3%B3n-1.0.0-b08062">
</p>

JAZA asesora a restaurantes y empresas del sector gastronómico en la gestión de su negocio. En el portal, un restaurante puede contar qué necesita, recibir una propuesta a la medida y decidir si quiere iniciar la asesoría.

**La primera reunión es gratuita.** Tú eliges si la prefieres virtual o presencial. Puedes indicar tu preferencia en el campo «¿Qué necesitas resolver?» y el equipo te contacta para acordar la fecha. Si decides continuar, JAZA te presenta el alcance y el precio de la asesoría antes de que la aceptes.

La demo está publicada en Render y utiliza servicios y registros de ejemplo. Para explorar el formulario, usa datos ficticios.

## Entrar a JAZA en línea

### Acceso de administración para el equipo

Para revisar solicitudes o asesorías, inicia sesión con el usuario `equipo` y la contraseña del equipo en [jaza-gestion-restaurantes.onrender.com/equipo](https://jaza-gestion-restaurantes.onrender.com/equipo). Si ya iniciaste sesión en ese navegador, puedes [abrir el panel directamente](https://jaza-gestion-restaurantes.onrender.com/panel).

Si administras el despliegue y necesitas la contraseña, abre el servicio `jaza-gestion-restaurantes` en Render, entra en **Environment** y pulsa **Copy value** junto a `JAZA_ADMIN_PASSWORD`. Pega ese valor en el campo **Contraseña** del acceso del equipo.

### Acceso para clientes

Puedes [visitar el portal de JAZA](https://jaza-gestion-restaurantes.onrender.com/) o [solicitar una cotización sin crear cuenta](https://jaza-gestion-restaurantes.onrender.com/solicitar). Para consultar o aceptar una propuesta, abre el enlace privado que te envió el equipo.

## Recorrido que cubre

```mermaid
flowchart LR
    A[Cliente envía solicitud] --> B[Equipo JAZA revisa y agrega notas privadas]
    B --> R[Primera reunión gratuita]
    R --> C[JAZA prepara y comparte propuesta]
    C --> D{Decisión del cliente}
    D -->|Pide ajustes| C
    D -->|Acepta versión vigente| E[Se registra una asesoría]
    E --> F[Panel muestra alcance y entregables acordados]
```

### Para clientes

- Conocen los servicios y envían una solicitud de cotización sin crear una cuenta.
- Consultan la propuesta mediante un enlace privado.
- Aceptan la versión vigente o solicitan ajustes.
- No pueden aceptar una propuesta vencida o reemplazada.

### Para el equipo de JAZA

- Inicia sesión en el panel para filtrar solicitudes y actualizar su estado.
- Guarda notas internas que solo se muestran en el espacio del equipo.
- Define manualmente alcance, entregables, plazo, precio, moneda y vigencia para cada propuesta.
- Copia el enlace privado para enviarlo por WhatsApp o correo. Si modifica una propuesta compartida, el portal conserva las versiones anteriores.
- Consulta las asesorías iniciadas y los entregables que fueron aceptados.

La aceptación registra la fecha, vincula la asesoría con la solicitud y la versión exacta aceptada, y evita crear más de una asesoría para una misma solicitud.

### El portal en imágenes

El **Bistró Arrayán Demo** quiere revisar el costo de tres platos de su menú. Estas capturas reales siguen el mismo caso ficticio: [solicitud del restaurante](.github/assets/solicitud-demo.png), propuesta y [asesoría iniciada](.github/assets/asesoria-demo.png). El importe y los entregables corresponden a este ejemplo.

![Propuesta del Bistró Arrayán Demo con alcance, entregables, plazo, precio y opciones para aceptar o pedir ajustes](.github/assets/decision-demo.png)

### Fuera del alcance de esta versión

Pagos, facturación, agenda, notificaciones automáticas y seguimiento detallado de las asesorías quedan para versiones posteriores.

## Arquitectura

```mermaid
flowchart TB
    C[Cliente / equipo JAZA<br>Angular + TypeScript] -->|API REST / JSON| A[Spring Boot<br>Spring Security · JPA]
    A -->|JDBC| D[(PostgreSQL)]
    F[Flyway] -->|Aplica migraciones| D
    T[JUnit + Testcontainers] -. integración .-> A
```

| Parte | Tecnología |
| --- | --- |
| Frontend | Angular y TypeScript |
| API | Java 21, Spring Boot, Spring Security y Spring Data JPA |
| Persistencia | PostgreSQL 16 y Flyway |
| Documentación API | OpenAPI y Swagger UI |
| Entorno local | Docker Compose |
| Pruebas de integración | JUnit y Testcontainers |
| Integración continua | GitHub Actions |

La API publicada se puede consultar en [Swagger UI](https://jaza-gestion-restaurantes.onrender.com/swagger-ui/index.html) o en la [especificación OpenAPI en JSON](https://jaza-gestion-restaurantes.onrender.com/v3/api-docs).

## Ejecutar la demo local

Requisitos: Git, Docker Desktop con Docker Compose y puertos `4200`, `5432` y `8080` disponibles.

```powershell
git clone https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes.git
cd jaza-gestion-restaurantes
Copy-Item .env.example .env
```

Edita `.env` antes de iniciar. Define credenciales locales propias, una contraseña de base de datos igual en `POSTGRES_PASSWORD` y `DB_PASSWORD`, y un `JWT_SECRET` aleatorio de al menos 32 caracteres. No uses credenciales de clientes ni contraseñas reales de producción.

```powershell
docker compose up --build
```

Estas direcciones de `localhost` funcionan en el equipo donde ejecutaste Docker Compose.

| Recurso | Dirección |
| --- | --- |
| Sitio público y formulario | [Inicio](http://localhost:4200) · [Solicitar cotización](http://localhost:4200/solicitar) |
| Panel del equipo | [http://localhost:4200/equipo](http://localhost:4200/equipo) |
| Swagger UI | [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) |
| OpenAPI JSON | [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs) |

El usuario y la contraseña del panel son los valores que configuraste en `JAZA_ADMIN_USERNAME` y `JAZA_ADMIN_PASSWORD` dentro de `.env`. La semilla de demostración es ficticia y no representa clientes reales.

Para apagar los servicios:

```powershell
docker compose down
```

Para borrar también la base de datos local de demostración:

```powershell
docker compose down -v
```

## Verificación

Pruebas de backend, incluidas las pruebas de integración con Testcontainers (requieren Docker):

```powershell
mvn -f backend/pom.xml test
```

La [suite de integración](backend/src/test/java/co/jaza/JazaFlowIntegrationTest.java) comprueba que dos aceptaciones simultáneas crean una sola asesoría, que las propuestas vencidas o reemplazadas no se pueden aceptar y que las notas del equipo requieren autenticación.

Compilación de producción del frontend:

```powershell
cd frontend
npm ci
npm run build
```

El workflow de GitHub Actions ejecuta ambas verificaciones en cambios a `main`, `develop` y ramas `feature/**`, y en pull requests hacia las ramas principales.

## Desplegar una copia en Render

En Render, el [Dockerfile de la raíz](Dockerfile) compila Angular y lo incluye en el servidor Spring Boot. El portal, la API REST y Swagger comparten la misma dirección HTTPS. El [Blueprint](render.yaml) conecta el servicio con PostgreSQL 16 por la red privada.

1. En el panel de Render, abre **New → Blueprint**, conecta este repositorio y selecciona la rama `main`.
2. Revisa que el plan muestre un servicio web Docker y una base PostgreSQL, ambos con plan `free`. Pulsa **Deploy Blueprint**.
3. Cuando el servicio esté `Live`, abre su URL. Para ingresar en `/equipo`, el administrador del despliegue puede consultar `JAZA_ADMIN_USERNAME` y `JAZA_ADMIN_PASSWORD` en **Environment**.

El servicio gratuito puede tardar en responder después de un período de inactividad. La base PostgreSQL gratuita vence a los 30 días. Para guardar solicitudes reales, elige una base duradera con copias de seguridad. [Condiciones del plan gratuito de Render](https://render.com/docs/free)

## Estructura de ramas y versión

- `main`: versión estable publicada.
- `develop`: integración del trabajo siguiente.
- `feature/*`: ramas de funcionalidades creadas desde `develop`.
- [`v1.0.0`](https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes/tree/v1.0.0): etiqueta de la primera versión del flujo completo. La configuración de Render está en `main`.

## Antes de usarlo con clientes reales

La empresa debe validar el catálogo y la descripción de servicios, los entregables y plazos habituales, las monedas y condiciones comerciales, el texto de privacidad y tratamiento de datos, y quiénes tendrán acceso al panel. Los ejemplos que trae la demo son datos ficticios; configuren el catálogo real antes de compartir el portal.

## Seguridad y datos

`.env` está excluido de Git; usa `.env.example` como plantilla y protege también copias de la base de datos. No ingreses información personal real en una demo compartida. Los enlaces de propuesta son privados: compártelos únicamente con el cliente correspondiente.

## Licencia

Proyecto privado de JAZA. Todos los derechos reservados, salvo que la empresa indique otra licencia.
