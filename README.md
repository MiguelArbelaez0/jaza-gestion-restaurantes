<p align="center">
  <img src=".github/assets/jaza-banner.svg" alt="JAZA | Consultoría para Restaurantes" width="100%">
</p>

# JAZA | Consultoría para Restaurantes

Un restaurante cuenta qué necesita, JAZA prepara una propuesta a su medida y, cuando el cliente la acepta, el equipo recibe los entregables acordados en su panel. La primera entrega del portal es [JAZA v1.0.0](https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes/releases/tag/v1.0.0).

**Accesos en línea** · [Sitio de JAZA](https://jaza-gestion-restaurantes.onrender.com/) · [Solicitar cotización](https://jaza-gestion-restaurantes.onrender.com/solicitar) · [Acceso del equipo](https://jaza-gestion-restaurantes.onrender.com/equipo) · [Swagger UI](https://jaza-gestion-restaurantes.onrender.com/swagger-ui/index.html)

El sitio en línea incorpora cambios posteriores a la release. La [guía del portal actual](docs/portal-en-linea.md) muestra el formulario con WhatsApp, la primera reunión gratuita y la vista de decisión del cliente.

## Recorrido de v1.0.0 en imágenes

Estas capturas se tomaron ejecutando la etiqueta `v1.0.0` con una base local. **Fogón de Muestra** es un restaurante ficticio de Medellín que quiere conocer el costo por porción de tres platos. Los datos de contacto y el precio son de ejemplo.

### 1. El restaurante envía su solicitud

El cliente indica sus datos de contacto, el tipo de negocio, la ciudad, las sedes y qué necesita resolver. Pulsa **Enviar solicitud** y recibe la confirmación en el formulario. Puede hacerlo sin crear una cuenta.

![Formulario de v1.0.0 con los datos ficticios de Fogón de Muestra y el botón Enviar solicitud](.github/assets/solicitud-demo.png)

### 2. El equipo recibe la solicitud

En **Solicitudes**, JAZA puede filtrar por estado, abrir la ficha del negocio y guardar una nota interna. En el ejemplo, el equipo anota qué documentos pedirá para revisar los costos.

![Panel de solicitudes con la ficha de Fogón de Muestra y una nota visible solo para JAZA](.github/assets/panel-demo.png)

### 3. JAZA prepara una propuesta

El equipo define alcance, entregables, plazo, precio, moneda y vigencia. Al compartir la propuesta obtiene un enlace privado para el cliente. Si cambia las condiciones, guarda una nueva versión y conserva el historial.

<img src=".github/assets/propuesta-equipo-demo.png" alt="Formulario de propuesta con tres entregables, un plazo de tres semanas y un precio de ejemplo de 850.000 COP" width="597">

### 4. La aceptación inicia la asesoría

La API permite pedir ajustes o aceptar la versión compartida y vigente. Registra la fecha de aceptación y crea una sola asesoría para la solicitud, incluso si dos aceptaciones llegan al mismo tiempo. El panel muestra la versión aceptada, el plazo, el alcance y los entregables.

Al reproducir la etiqueta original, la vista del cliente dejó en blanco el precio y la vigencia y omitió el botón **Aceptar propuesta**. Para obtener la captura de abajo se aceptó el caso ficticio a través de la API de esa misma versión. La corrección ya está en el portal en línea. [Ver la pantalla corregida](docs/portal-en-linea.md#decisión-del-cliente) · [Ver el cambio en el código](https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes/commit/02aa6e59915b54c61350ddd461e0074ab402e3aa).

![Asesoría iniciada para Fogón de Muestra con la propuesta 1, el plazo y los tres entregables aceptados](.github/assets/asesoria-demo.png)

## Ejecutar la release en tu equipo

Necesitas Git y Docker con Docker Compose. Para reproducir estas pantallas, clona la etiqueta publicada.

```powershell
git clone --branch v1.0.0 https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes.git
cd jaza-gestion-restaurantes
Copy-Item .env.example .env
```

En `.env`, configura `POSTGRES_USER` y `POSTGRES_PASSWORD`, define el acceso del equipo con `JAZA_ADMIN_USERNAME` y `JAZA_ADMIN_PASSWORD` y genera un `JWT_SECRET` aleatorio de al menos 32 bytes. Usa credenciales propias del entorno local.

```powershell
docker compose up --build -d
```

Docker sirve el portal en el puerto `4200` y la API en el `8080`. En esa instalación, el acceso del equipo está en `/equipo`, Swagger en `/swagger-ui.html` de la API y la especificación en `/v3/api-docs`. Para detener los servicios y conservar los datos del volumen, ejecuta `docker compose down`.

## Arquitectura y pruebas

Angular 20 y TypeScript sirven la interfaz en español. La API REST usa Java 21, Spring Boot 3.4, Spring Security y Spring Data JPA. Flyway crea el esquema en PostgreSQL 16. Docker Compose levanta web, API y base de datos.

Con Java 21, Maven y Docker en ejecución, comprueba el flujo y las reglas de aceptación con JUnit y Testcontainers.

```powershell
mvn -f backend/pom.xml test
```

La suite comprueba la aceptación simultánea, las versiones vencidas o reemplazadas y la privacidad de las notas y de las peticiones de ajuste. [Pruebas de integración de v1.0.0](https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes/blob/v1.0.0/backend/src/test/java/co/jaza/JazaFlowIntegrationTest.java).

Para compilar el frontend con Node.js 22, ejecuta estos comandos desde la raíz del proyecto.

```powershell
cd frontend
npm ci
npm run build
```

## Ramas y versiones

- [`main`](https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes/tree/main) contiene el código que Render usa para el portal en línea.
- [`develop`](https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes/tree/develop) reúne el trabajo de la próxima versión. Cada funcionalidad parte de esta rama en una `feature/*` y vuelve a `develop` mediante un pull request.
- [Releases](https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes/releases) conserva las entregas publicadas y su código fuente. GitHub Actions comprueba el backend y el frontend en ambas ramas y en sus pull requests.

## Datos de demostración

El catálogo y los registros iniciales son ficticios. Antes de usarlos con clientes, JAZA debe validar los servicios, los entregables y las condiciones comerciales, además del texto de tratamiento de datos y de quién tendrá acceso al panel.

© JAZA. Todos los derechos reservados.
