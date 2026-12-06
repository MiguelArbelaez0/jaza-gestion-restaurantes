<p align="center">
  <img src=".github/assets/jaza-banner.svg" alt="JAZA | Consultoría para Restaurantes" width="100%">
</p>

# JAZA | Consultoría para Restaurantes

JAZA asesora a restaurantes y empresas del sector gastronómico. Con **v1.3.0**, un restaurante puede abrir la portada y cotizar directamente por WhatsApp, incluso cuando la aplicación de Render está suspendida. La primera reunión es gratuita, virtual o presencial. [Abrir la portada de JAZA](https://jaza-consultoria-restaurantes.netlify.app/) · [Ver la release v1.3.0](https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes/releases/tag/v1.3.0).

**Accesos en línea** · [Portada con WhatsApp](https://jaza-consultoria-restaurantes.netlify.app/) · [Portal en Render](https://jaza-gestion-restaurantes.onrender.com/) · [Formulario de cotización](https://jaza-gestion-restaurantes.onrender.com/solicitar) · [Acceso del equipo](https://jaza-gestion-restaurantes.onrender.com/equipo) · [Swagger UI](https://jaza-gestion-restaurantes.onrender.com/swagger-ui/index.html)

## Contacto directo por WhatsApp

La portada de Netlify sirve su propio HTML, estilos y tipografía. El único botón de WhatsApp, **Cotizar por WhatsApp**, permanece visible al desplazarse y abre un mensaje preparado para la línea comercial. Esta vía permite conversar aun cuando Render o Neon estén inactivos. **Abrir formulario de cotización** lleva al formulario que guarda la solicitud en el panel. [Cómo publicar y cambiar el teléfono comercial](docs/portada-estatica.md) · [Historial de versiones](CHANGELOG.md).

![Portada pública de JAZA con el acceso directo a WhatsApp, el formulario alternativo y la primera reunión gratuita](.github/assets/portada-estatica.webp)

## Registrar una consulta recibida por WhatsApp

En el [panel del equipo](https://jaza-gestion-restaurantes.onrender.com/equipo), abre **Solicitudes → Registrar consulta de WhatsApp**. Escribe el nombre del contacto, el restaurante o empresa, el teléfono y lo que necesita. Al pulsar **Guardar consulta**, la ficha queda seleccionada con estado **Nueva** y origen **WhatsApp**.

En esa misma ficha, abre **Nueva versión**, completa el alcance, los entregables, el plazo, el precio y la vigencia. Pulsa **Guardar nueva versión** y luego **Compartir propuesta** para obtener el enlace privado. El registro es manual y el cliente recibe el enlace cuando el equipo se lo comparte.

## Caso de estudio: disponibilidad del contacto

**Qué pasó.** El 3 de diciembre de 2026, dos rondas de comprobación de la portada, el formulario y el acceso del equipo en Render agotaron el límite de 55 segundos. Los registros revisados por el equipo mostraron un arranque de 118 segundos, durante el cual la aplicación se conectó a PostgreSQL en Neon y validó dos migraciones. Una vez listo el servicio, las tres rutas respondieron con HTTP 200 en menos de 0,6 segundos.

**Diagnóstico.** La suspensión por inactividad de Render Free explica cómo puede aparecer esa espera en la primera visita. La coincidencia exacta entre el arranque y las peticiones fallidas quedó sin confirmar porque el registro de peticiones estaba deshabilitado. [Funcionamiento de Render Free](https://render.com/docs/free#spinning-down-on-idle).

**Cambio.** Se publicó en Netlify Free una portada con HTML, estilos y tipografía propios. El botón **Cotizar por WhatsApp** abre un enlace directo a la línea comercial. La portada se carga sin consultar a Render ni a Neon. El formulario de cotización sigue enlazado al portal y puede tardar si el backend está arrancando. [PR de la portada independiente](https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes/pull/1).

**Verificación.** Las pruebas de la portada publicada abren el sitio con JavaScript desactivado y bloquean las solicitudes a otros dominios. Comprueban que el botón de WhatsApp y el enlace al formulario tengan el destino esperado y que el contacto funcione con teclado en tamaños de móvil y escritorio. La navegación de prueba se intercepta antes de abrir WhatsApp. [Pruebas en producción](https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes/actions/runs/47262193622) · [Portada pública](https://jaza-consultoria-restaurantes.netlify.app/).

## Recorrido del portal en imágenes

Estas cinco capturas ilustran el flujo del formulario y del panel con un caso ficticio. **Fogón de Muestra** es un restaurante de ejemplo de Medellín que quiere conocer el costo por porción de tres platos.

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
git clone --branch v1.3.0 https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes.git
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
