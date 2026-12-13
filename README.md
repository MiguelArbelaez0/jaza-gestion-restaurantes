<p align="center">
  <img src=".github/assets/jaza-banner.svg" alt="JAZA | Consultoría para Restaurantes" width="100%">
</p>

# JAZA | Consultoría para Restaurantes

JAZA acompaña a restaurantes desde la primera consulta hasta el inicio de la asesoría. El equipo reúne las conversaciones de WhatsApp y las solicitudes web en un CRM, prepara propuestas personalizadas y consulta los acuerdos aceptados. La primera reunión es gratuita, virtual o presencial.

**[Ver el recorrido en imágenes](#recorrido-del-portal-en-imágenes)** · [Descargar JAZA v1.4.0](https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes/releases/tag/v1.4.0) · [Historial de versiones](CHANGELOG.md)

**Accesos en línea** · [Portada con WhatsApp](https://jaza-consultoria-restaurantes.netlify.app/) · [Portal en Render](https://jaza-gestion-restaurantes.onrender.com/) · [Formulario de cotización](https://jaza-gestion-restaurantes.onrender.com/solicitar) · [Acceso del equipo](https://jaza-gestion-restaurantes.onrender.com/equipo) · [Swagger UI](https://jaza-gestion-restaurantes.onrender.com/swagger-ui/index.html)

## Gestión comercial en v1.4.0

El **Resumen** muestra cuántas solicitudes del formulario y de WhatsApp llegan a JAZA, cuántas reciben una propuesta y cuántas se convierten en asesorías. En el ejemplo ficticio, los clientes aceptaron 6 de 9 propuestas, un 66,7 %. Cada solicitud con propuesta compartida cuenta una sola vez aunque haya varias versiones. El valor aceptado se calcula con la versión que aprobó el cliente y se separa por moneda.

![Resumen comercial de JAZA con las solicitudes de seis meses, el origen por canal y el valor aceptado en pesos colombianos.](.github/assets/recorrido-whatsapp-resumen.webp)

## Contacto directo por WhatsApp

La portada de Netlify sirve su propio HTML, estilos y tipografía. El único botón de WhatsApp, **Cotizar por WhatsApp**, permanece visible al desplazarse y abre un mensaje preparado para la línea comercial. Esta vía permite conversar aun cuando Render o Neon estén inactivos. **Abrir formulario de cotización** lleva al formulario que guarda la solicitud en el panel. [Cómo publicar y cambiar el teléfono comercial](docs/portada-estatica.md).

![Portada pública de JAZA con el acceso directo a WhatsApp, el formulario alternativo y la primera reunión gratuita](.github/assets/portada-estatica.webp)

## Registrar una consulta recibida por WhatsApp

El equipo registra la conversación desde **Resumen → Registrar consulta de WhatsApp** en el [panel privado](https://jaza-gestion-restaurantes.onrender.com/equipo). La ficha conserva el origen **WhatsApp** y reúne las versiones de la propuesta. [Ver el recorrido en imágenes](#recorrido-del-portal-en-imágenes).

## Caso de estudio: disponibilidad del contacto

**Qué pasó.** El 3 de diciembre de 2026, dos rondas de comprobación de la portada, el formulario y el acceso del equipo en Render agotaron el límite de 55 segundos. Los registros revisados por el equipo mostraron un arranque de 118 segundos, durante el cual la aplicación se conectó a PostgreSQL en Neon y validó dos migraciones. Una vez listo el servicio, las tres rutas respondieron con HTTP 200 en menos de 0,6 segundos.

**Diagnóstico.** La suspensión por inactividad de Render Free explica cómo puede aparecer esa espera en la primera visita. La coincidencia exacta entre el arranque y las peticiones fallidas quedó sin confirmar porque el registro de peticiones estaba deshabilitado. [Funcionamiento de Render Free](https://render.com/docs/free#spinning-down-on-idle).

**Cambio.** Se publicó en Netlify Free una portada con HTML, estilos y tipografía propios. El botón **Cotizar por WhatsApp** abre un enlace directo a la línea comercial. La portada se carga sin consultar a Render ni a Neon. El formulario de cotización sigue enlazado al portal y puede tardar si el backend está arrancando. [PR de la portada independiente](https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes/pull/1).

**Verificación.** Las pruebas de la portada publicada abren el sitio con JavaScript desactivado y bloquean las solicitudes a otros dominios. Comprueban que el botón de WhatsApp y el enlace al formulario tengan el destino esperado y que el contacto funcione con teclado en tamaños de móvil y escritorio. La navegación de prueba se intercepta antes de abrir WhatsApp. [Pruebas en producción](https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes/actions/runs/47262193622) · [Portada pública](https://jaza-consultoria-restaurantes.netlify.app/).

## Recorrido del portal en imágenes

**Fogón de Muestra** quiere conocer el costo por porción de sus tres platos más vendidos. Las capturas muestran el portal **v1.4.0** con datos ficticios, desde que el equipo registra la consulta recibida por WhatsApp hasta que el restaurante acepta la propuesta.

### 1. Registrar la conversación

Desde **Resumen** o **Solicitudes**, el equipo abre **Registrar consulta de WhatsApp**. Anota quién escribió, el nombre del restaurante, su teléfono y lo que necesita. Al pulsar **Guardar consulta**, la solicitud aparece en el panel.

<img src=".github/assets/recorrido-whatsapp-registro.webp" alt="Formulario completado con el contacto Lucía Demo, el restaurante Fogón de Muestra y su consulta sobre tres platos, listo para guardar." width="736">

La ficha queda en estado **Nueva**. La indicación **Consulta de WhatsApp** permite reconocer el origen cuando el equipo vuelve a abrirla.

![Fogón de Muestra seleccionado en la lista, con estado Nueva, origen WhatsApp y el motivo de la consulta en su ficha.](.github/assets/recorrido-whatsapp-ficha.webp)

### 2. Preparar y compartir la propuesta

En la ficha, **Nueva versión** abre el editor. Para este restaurante, JAZA ofrece fichas de costo por porción, un comparativo de márgenes y recomendaciones de precios. Define un plazo de **tres semanas**, un precio de **850.000 COP** y la fecha de vigencia.

<img src=".github/assets/recorrido-whatsapp-propuesta.webp" alt="Editor de propuesta con el alcance, los tres entregables, el plazo, la vigencia, el precio y la moneda COP antes de guardar la versión." width="624">

**Guardar nueva versión** crea un borrador y pasa la solicitud a **En revisión**. El equipo puede descargar el PDF para comprobar el contenido. Con **Compartir propuesta**, el equipo obtiene el enlace privado y puede enviárselo al contacto por WhatsApp.

<img src=".github/assets/recorrido-whatsapp-borrador.webp" alt="Versión 1 guardada como borrador, con el precio propuesto y el botón Compartir propuesta." width="624">

### 3. Revisar la propuesta como cliente

Desde su enlace privado, el restaurante ve el alcance, los entregables, la inversión y la vigencia. Puede **Descargar PDF**, **Pedir ajustes** o **Aceptar propuesta**. La aceptación requiere que la versión esté vigente y dentro del plazo.

<img src=".github/assets/recorrido-whatsapp-decision.webp" alt="Vista del cliente de Fogón de Muestra con la propuesta de 850.000 COP y las opciones Aceptar propuesta y Pedir ajustes." width="860">

<details>
<summary>Ver el PDF que descarga el restaurante</summary>

El PDF conserva la versión y su estado cuando se descargó. La decisión se toma en el enlace privado. Las notas internas quedan fuera del documento.

<img src=".github/assets/propuesta-pdf.webp" alt="PDF generado por JAZA para Fogón de Muestra con versión, alcance, inversión, vigencia, tres entregables y plazo." width="620">

</details>

### 4. Consultar la asesoría iniciada

Cuando el restaurante acepta, la asesoría aparece en el panel del equipo. La ficha conserva la fecha de aceptación, la **propuesta 1** y los entregables acordados para las tres semanas.

![Asesoría iniciada de Fogón de Muestra con la fecha de aceptación, la versión aceptada, el plazo y los tres entregables.](.github/assets/recorrido-whatsapp-asesoria.webp)

### 5. Organizar el trabajo en el tablero Kanban

El equipo puede arrastrar tarjetas o elegir la etapa desde el selector, también con teclado o celular. Para pasar a **Propuesta enviada** hay que compartir la versión vigente. **Asesoría iniciada** se reserva para la aceptación del cliente.

![Tablero Kanban de cinco etapas con Fogón de Muestra en Asesoría iniciada tras aceptar su propuesta.](.github/assets/recorrido-whatsapp-kanban.webp)

### 6. Encontrar al cliente cuando vuelve a escribir

El buscador admite empresa, nombre, teléfono, correo y ciudad. Al buscar «fogon», el equipo encuentra la nueva asesoría y una consulta anterior del mismo restaurante. El historial agrupa solicitudes con la misma empresa y teléfono sin alterar las fichas originales.

<img src=".github/assets/recorrido-whatsapp-historial.webp" alt="Historial de Fogón de Muestra con una consulta web anterior y la asesoría que empezó por WhatsApp." width="375">

<details>
<summary>Ver el resumen comercial en el celular</summary>

<img src=".github/assets/recorrido-whatsapp-movil.webp" alt="Resumen comercial a 390 píxeles con los indicadores, el buscador y el acceso al registro de WhatsApp." width="340">

</details>

<details>
<summary>Ver cómo empieza el recorrido desde el formulario público</summary>

El restaurante también puede solicitar la cotización por el formulario y elegir una primera reunión gratuita virtual o presencial. Al pulsar **Continuar en WhatsApp**, el portal guarda sus datos y abre el chat. La solicitud ya queda disponible para que el equipo la revise y prepare una propuesta.

![Formulario público de Fogón de Muestra con la reunión virtual seleccionada.](.github/assets/solicitud-demo.png)

</details>

## Ejecutar la release en tu equipo

Necesitas Git y Docker con Docker Compose. Para reproducir estas pantallas, clona la etiqueta publicada.

```powershell
git clone --branch v1.4.0 https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes.git
cd jaza-gestion-restaurantes
Copy-Item .env.example .env
```

En `.env`, configura `POSTGRES_USER` y `POSTGRES_PASSWORD`, define el acceso del equipo con `JAZA_ADMIN_USERNAME` y `JAZA_ADMIN_PASSWORD` y genera un `JWT_SECRET` aleatorio de al menos 32 bytes. Para probar el chat, configura `JAZA_WHATSAPP_NUMBER` con el número de destino, incluido el código de país, solo con dígitos. Usa credenciales propias del entorno local.

```powershell
docker compose up --build -d
```

Docker sirve el portal en el puerto `4200` y la API en el `8080`. En esa instalación, el acceso del equipo está en `/equipo`, Swagger en `/swagger-ui.html` de la API y la especificación en `/v3/api-docs`. Para detener los servicios y conservar los datos del volumen, ejecuta `docker compose down`.

## Arquitectura y pruebas

Angular 20 y TypeScript sirven la interfaz en español. La API REST usa Java 21, Spring Boot 3.4, Spring Security y Spring Data JPA. OpenPDF genera los documentos en el servidor a partir de cada versión. Flyway gestiona el esquema en PostgreSQL 16. En producción, Render sirve la web y la API desde una imagen Docker y se conecta a Neon por TLS. En desarrollo, Docker Compose levanta una base local. [Guía del portal y del despliegue](docs/portal-en-linea.md).

Con Java 21, Maven y Docker en ejecución, comprueba el flujo y las reglas de aceptación con JUnit y Testcontainers.

```powershell
mvn -f backend/pom.xml test
```

La suite comprueba el cálculo de indicadores, los cambios de etapa, el acceso a los PDF, el registro único de una solicitud al reenviar el formulario, la aceptación simultánea, el rechazo de propuestas vencidas o reemplazadas y la privacidad de las notas y de las peticiones de ajuste. [Pruebas de integración](backend/src/test/java/co/jaza/JazaFlowIntegrationTest.java).

Para compilar el frontend con Node.js 22, ejecuta estos comandos desde la raíz del proyecto.

```powershell
cd frontend
npm ci
npm run build
```

Para probar el panel en Chromium desde la raíz del repositorio, usa Docker y Python 3.12. La prueba crea una base temporal y credenciales aleatorias, bloquea el tráfico externo del navegador y retira los contenedores al terminar.

```powershell
python -m pip install playwright==1.65.2
python -m playwright install chromium
docker build -t jaza:pruebas .
python pruebas/panel.py
python pruebas/portada.py
```

## Ramas y versiones

- [`main`](https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes/tree/main) contiene el código que Render usa para el portal en línea.
- [`develop`](https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes/tree/develop) reúne el trabajo de la próxima versión. Cada funcionalidad parte de esta rama en una `feature/*` y vuelve a `develop` mediante un pull request.
- [Releases](https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes/releases) conserva las entregas publicadas y su código fuente. GitHub Actions comprueba el backend y el frontend en ambas ramas y en sus pull requests.

## Datos de demostración

El catálogo y los registros iniciales son ficticios. Antes de usarlos con clientes, JAZA debe validar los servicios, los entregables y las condiciones comerciales, además del texto de tratamiento de datos y de quién tendrá acceso al panel.

© JAZA. Todos los derechos reservados.
