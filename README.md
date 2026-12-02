<p align="center">
  <img src=".github/assets/jaza-banner.svg" alt="JAZA | Consultoría para Restaurantes" width="100%">
</p>

<p align="center">
  <strong>Del primer contacto a una asesoría en marcha.</strong><br>
  Un portal para organizar solicitudes, presentar propuestas y comenzar cada acompañamiento con claridad.
</p>

<p align="center">
  <a href="https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes/actions/workflows/ci.yml/badge.svg?branch=main"></a>
  <img alt="Java 21" src="https://img.shields.io/badge/Java-21-53765b?logo=openjdk&logoColor=white">
  <img alt="Angular" src="https://img.shields.io/badge/Angular-20-b34b48?logo=angular&logoColor=white">
  <img alt="PostgreSQL" src="https://img.shields.io/badge/PostgreSQL-16-526d91?logo=postgresql&logoColor=white">
  <img alt="Versión" src="https://img.shields.io/badge/versi%C3%B3n-1.0.0-b08062">
</p>

JAZA | Consultoría para Restaurantes es un portal de gestión para acompañar el proceso comercial de una consultoría gastronómica: desde una solicitud pública, pasando por la propuesta y su aceptación, hasta el registro del inicio de la asesoría.

> **Estado:** versión 1.0.0. El código está publicado en GitHub; la demo se ejecuta localmente y no está desplegada en internet. Los servicios y registros incluidos son ejemplos ficticios para demostración.

## Recorrido que cubre

```mermaid
flowchart LR
    A[Cliente envía solicitud] --> B[Equipo JAZA revisa y agrega notas privadas]
    B --> C[JAZA prepara y comparte propuesta]
    C --> D{Decisión del cliente}
    D -->|Pide ajustes| B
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
- Comparte un enlace privado y conserva las versiones anteriores cuando modifica una propuesta compartida.
- Consulta las asesorías iniciadas y los entregables que fueron aceptados.

La aceptación registra la fecha, vincula la asesoría con la solicitud y la versión exacta aceptada, y evita crear más de una asesoría para una misma solicitud.

### Fuera del alcance de esta versión

Pagos, facturación, agenda, notificaciones automáticas y seguimiento detallado de las asesorías quedan para versiones posteriores.

## Arquitectura

```mermaid
flowchart TB
    C[Cliente / equipo JAZA<br>Angular + TypeScript] -->|API REST / JSON| A[Spring Boot<br>Spring Security · JPA]
    A -->|JDBC| D[(PostgreSQL)]
    D -. migraciones .-> F[Flyway]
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

Cuando los servicios estén listos:

| Recurso | Dirección |
| --- | --- |
| Sitio público y formulario | [http://localhost:4200](http://localhost:4200) |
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

Compilación de producción del frontend:

```powershell
cd frontend
npm ci
npm run build
```

El workflow de GitHub Actions ejecuta ambas verificaciones en cambios a `main`, `develop` y ramas `feature/**`, y en pull requests hacia las ramas principales.

## Demo en Render

En Render, el Dockerfile de la raíz compila Angular y lo incluye en el servidor Spring Boot. El portal, la API REST y Swagger comparten la misma dirección HTTPS. PostgreSQL se ejecuta como una base administrada en la misma región.

1. En el panel de Render, abre **New → Blueprint**, conecta este repositorio y selecciona la rama `main`.
2. Revisa que el plan muestre un servicio web Docker y una base PostgreSQL, ambos con plan `free`. Pulsa **Deploy Blueprint**.
3. Cuando el servicio esté `Live`, abre su URL. En `/equipo`, usa el usuario `equipo` y la contraseña generada en **Environment → JAZA_ADMIN_PASSWORD**. Swagger está disponible en `/swagger-ui.html`.

El plan gratuito de PostgreSQL vence a los 30 días. Para guardar solicitudes reales, elige una base duradera con copias de seguridad.

## Estructura de ramas y versión

- `main`: versión estable publicada.
- `develop`: integración del trabajo siguiente.
- `feature/*`: ramas de funcionalidades creadas desde `develop`.
- `v1.0.0`: etiqueta local de la primera versión del flujo completo.

## Antes de usarlo con clientes reales

La empresa debe validar el catálogo y la descripción de servicios, los entregables y plazos habituales, las monedas y condiciones comerciales, el texto de privacidad y tratamiento de datos, y quiénes tendrán acceso al panel. Los ejemplos que trae la demo son datos ficticios; configuren el catálogo real antes de compartir el portal.

## Seguridad y datos

`.env` está excluido de Git; usa `.env.example` como plantilla y protege también copias de la base de datos. No ingreses información personal real en una demo compartida. Los enlaces de propuesta son privados: compártelos únicamente con el cliente correspondiente.

## Licencia

Proyecto privado de JAZA. Todos los derechos reservados, salvo que la empresa indique otra licencia.
