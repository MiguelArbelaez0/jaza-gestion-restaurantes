<p align="center">
  <img src=".github/assets/jaza-banner.svg" alt="JAZA | Consultoría para Restaurantes" width="100%">
</p>

# JAZA | Consultoría para Restaurantes

JAZA asesora a restaurantes y empresas del sector gastronómico. Con **v1.1.0**, el restaurante puede solicitar una cotización, continuar la conversación por WhatsApp y aceptar una propuesta desde su enlace privado. JAZA atiende las solicitudes y consulta las asesorías en un panel. El portal está en Render y los datos se guardan en PostgreSQL de Neon. [Ver la release v1.1.0](https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes/releases/tag/v1.1.0).

**Accesos en línea** · [Sitio de JAZA](https://jaza-gestion-restaurantes.onrender.com/) · [Solicitar cotización](https://jaza-gestion-restaurantes.onrender.com/solicitar) · [Acceso del equipo](https://jaza-gestion-restaurantes.onrender.com/equipo) · [Swagger UI](https://jaza-gestion-restaurantes.onrender.com/swagger-ui/index.html)

## Recorrido de v1.1.0 en imágenes

Las cinco capturas muestran el mismo caso en una instalación local de esta versión. **Fogón de Muestra** es un restaurante ficticio de Medellín que quiere conocer el costo por porción de tres platos. Los datos de contacto y el precio son de ejemplo.

### 1. El restaurante envía su solicitud

El restaurante elige una primera reunión gratuita virtual o presencial, o deja la modalidad por definir. Al pulsar **Continuar en WhatsApp**, el portal guarda la solicitud y abre un mensaje que el cliente puede revisar y enviar. Si cierra el chat, el equipo ya tiene la información en el panel.

![Formulario de Fogón de Muestra con la reunión virtual seleccionada y el botón Continuar en WhatsApp](.github/assets/solicitud-demo.png)

### 2. El equipo recibe la solicitud

En **Solicitudes**, JAZA puede filtrar por estado, ver la modalidad de reunión elegida y guardar una nota interna. En el ejemplo, el equipo pide las recetas y una factura de compra para preparar la reunión virtual.

![Panel de solicitudes con la ficha de Fogón de Muestra y una nota visible solo para JAZA](.github/assets/panel-demo.png)

### 3. JAZA prepara una propuesta

El equipo define alcance, entregables, plazo, precio, moneda y vigencia. Al compartir la propuesta obtiene un enlace privado para el cliente. Si cambia las condiciones, guarda una nueva versión y conserva el historial.

<img src=".github/assets/propuesta-equipo-demo.png" alt="Formulario de propuesta con tres entregables, un plazo de tres semanas y un precio de ejemplo de 850.000 COP" width="597">

### 4. El cliente revisa el precio y decide

El enlace privado muestra el precio en pesos colombianos y la fecha de vigencia en español. En este caso son **850.000 COP por tres semanas**. El cliente puede pulsar **Pedir ajustes** o **Aceptar propuesta** mientras la versión compartida siga vigente.

![Propuesta privada con precio de 850.000 COP, vigencia y botones Aceptar propuesta y Pedir ajustes](.github/assets/decision-demo.png)

### 5. El equipo inicia la asesoría

Al aceptar desde el enlace se registra la fecha y se crea una sola asesoría, incluso si dos aceptaciones llegan al mismo tiempo. En **Asesorías iniciadas** quedan la versión exacta de la propuesta, el alcance, el plazo y los entregables acordados.

![Asesoría iniciada para Fogón de Muestra con la propuesta 1, el plazo y los tres entregables aceptados](.github/assets/asesoria-demo.png)

## Ejecutar la release en tu equipo

Necesitas Git y Docker con Docker Compose. Para reproducir estas pantallas, clona la etiqueta publicada.

```powershell
git clone --branch v1.1.0 https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes.git
cd jaza-gestion-restaurantes
Copy-Item .env.example .env
```

En `.env`, configura `POSTGRES_USER` y `POSTGRES_PASSWORD`, define el acceso del equipo con `JAZA_ADMIN_USERNAME` y `JAZA_ADMIN_PASSWORD` y genera un `JWT_SECRET` aleatorio de al menos 32 bytes. Para probar el chat, configura `JAZA_WHATSAPP_NUMBER` con el número de destino, incluido el código de país, solo con dígitos. Usa credenciales propias del entorno local.

```powershell
docker compose up --build -d
```

Docker sirve el portal en el puerto `4200` y la API en el `8080`. En esa instalación, el acceso del equipo está en `/equipo`, Swagger en `/swagger-ui.html` de la API y la especificación en `/v3/api-docs`. Para detener los servicios y conservar los datos del volumen, ejecuta `docker compose down`.

## Arquitectura y pruebas

Angular 20 y TypeScript sirven la interfaz en español. La API REST usa Java 21, Spring Boot 3.4, Spring Security y Spring Data JPA. Flyway gestiona el esquema en PostgreSQL 16. En producción, Render sirve la web y la API desde una imagen Docker y se conecta a Neon por TLS. En desarrollo, Docker Compose levanta una base local. [Guía del portal y del despliegue](docs/portal-en-linea.md).

Con Java 21, Maven y Docker en ejecución, comprueba el flujo y las reglas de aceptación con JUnit y Testcontainers.

```powershell
mvn -f backend/pom.xml test
```

La suite comprueba el registro único de una solicitud al reenviar el formulario, la aceptación simultánea, el rechazo de propuestas vencidas o reemplazadas y la privacidad de las notas y de las peticiones de ajuste. [Pruebas de integración](backend/src/test/java/co/jaza/JazaFlowIntegrationTest.java).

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
