# El portal de JAZA en línea

El portal publicado desde `main` corresponde a [JAZA v1.4.0](https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes/releases/tag/v1.4.0). El [recorrido ilustrado](../README.md#recorrido-del-portal-en-imágenes) sigue una solicitud desde la consulta de WhatsApp hasta la asesoría iniciada. Los clientes también pueden [abrir la portada independiente y cotizar directamente por WhatsApp](https://jaza-consultoria-restaurantes.netlify.app/).

## Solicitar una cotización

La primera reunión es gratuita. El cliente indica si la prefiere virtual, presencial o si quiere dejarlo por definir. Al pulsar **Continuar en WhatsApp**, JAZA guarda primero la solicitud y la preferencia en el panel. Luego se abre el chat con un mensaje que el cliente puede revisar y enviar. Si cierra el chat, el equipo conserva la solicitud. [Abrir el formulario](https://jaza-gestion-restaurantes.onrender.com/solicitar).

![Captura del formulario público en Render con la preferencia para la primera reunión y el botón Continuar en WhatsApp](../.github/assets/formulario-en-linea.png)

## Acceso del equipo

Entra con tus credenciales de JAZA, abre **Solicitudes** y selecciona **Nueva**. Si tenías el panel abierto, pulsa **Actualizar**. La ficha reúne los datos de contacto, la necesidad y la modalidad de reunión elegida. Desde allí puedes registrar notas internas y preparar una propuesta. [Iniciar sesión](https://jaza-gestion-restaurantes.onrender.com/equipo) · [Abrir el panel con la sesión iniciada](https://jaza-gestion-restaurantes.onrender.com/panel).

## Gestión comercial

**Resumen** muestra los indicadores acumulados y las entradas de los últimos seis meses en la zona horaria de Bogotá. Las solicitudes de una misma empresa con el mismo teléfono forman un historial en **Clientes**. Se ignoran tildes, mayúsculas, espacios repetidos y el formato del teléfono. Un indicativo distinto puede crear otro grupo. Los registros originales se conservan por separado.

En **Kanban**, abre la tarjeta para revisar la ficha. Arrástrala o usa el selector para cambiar su etapa. Si alguien la modificó mientras estaba abierta, el panel recupera el estado más reciente. Para pasar a **Propuesta enviada**, primero usa **Compartir propuesta** en la ficha. El enlace se entrega manualmente al cliente. Marcar una solicitud como **Descartada** organiza el tablero y mantiene vigente cualquier enlace compartido hasta su vencimiento o reemplazo.

**Descargar PDF** guarda una copia del estado de esa versión en el momento de la descarga. El equipo dispone también del borrador. Al preparar una nueva versión, el enlace anterior permite consultar la versión reemplazada y descargar su PDF, pero queda bloqueada su aceptación. Comparte el enlace privado vigente exclusivamente con el destinatario.

## Decisión del cliente

El cliente abre su enlace privado, revisa el precio, la vigencia y los entregables y puede **Descargar PDF**. Para decidir, elige **Aceptar propuesta** o **Pedir ajustes**. Esta captura se tomó con el código del portal actual en una instalación local para mostrar un caso ficticio.

![Vista del cliente con la propuesta para Fogón de Muestra, precio de ejemplo de 850.000 COP, vigencia y botones de decisión](../.github/assets/recorrido-whatsapp-decision.webp)

## Alojamiento y API

Render sirve Angular y la API de Spring Boot en un único servicio Docker. Las solicitudes, las notas, las propuestas y las asesorías se almacenan en PostgreSQL 16 de Neon. [Sitio público](https://jaza-gestion-restaurantes.onrender.com/) · [Swagger UI](https://jaza-gestion-restaurantes.onrender.com/swagger-ui/index.html) · [OpenAPI JSON](https://jaza-gestion-restaurantes.onrender.com/v3/api-docs).

Para desplegar una copia desde `main`:

1. Crea la base en Neon y obtén la conexión directa y el rol de PostgreSQL que usará Flyway.
2. En Render, crea un Blueprint a partir del repositorio y selecciona `main`. [Configuración del servicio](../render.yaml).
3. Define `JAZA_EXTERNAL_JDBC_URL` como `jdbc:postgresql://HOST/BASE?sslmode=verify-full&sslrootcert=/etc/ssl/certs/ca-certificates.crt`. Sustituye `HOST` y `BASE` por los de tu conexión. Configura `JAZA_EXTERNAL_DB_USERNAME` y `JAZA_EXTERNAL_DB_PASSWORD` en el entorno privado del servicio.
4. Configura el acceso del equipo con `JAZA_ADMIN_USERNAME` y `JAZA_ADMIN_PASSWORD`, y el destinatario con `JAZA_WHATSAPP_NUMBER` en formato internacional, solo con dígitos. Cuando Render indique **Live**, abre el formulario y el acceso del equipo desde tu dominio.

Para conservar una copia independiente, usa `pg_dump` en formato personalizado, guarda el archivo cifrado fuera del repositorio y prueba la recuperación con `pg_restore` en una base vacía.
