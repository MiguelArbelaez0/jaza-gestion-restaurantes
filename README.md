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

**La primera reunión es gratuita.** En el formulario puedes elegir si la prefieres virtual o presencial, o dejarlo por definir. Al pulsar **Continuar en WhatsApp**, tu solicitud queda registrada en el panel privado del equipo. Después se abre el chat con tu mensaje listo para revisar y enviar.

La demo está publicada en Render y utiliza servicios y registros de ejemplo. Para explorar el formulario, usa datos ficticios.

## Entrar a JAZA en línea

| Recurso | Dirección en Render |
| --- | --- |
| Sitio público | [jaza-gestion-restaurantes.onrender.com](https://jaza-gestion-restaurantes.onrender.com/) |
| Solicitar cotización | [jaza-gestion-restaurantes.onrender.com/solicitar](https://jaza-gestion-restaurantes.onrender.com/solicitar) |
| **Iniciar sesión como equipo de JAZA** | [jaza-gestion-restaurantes.onrender.com/equipo](https://jaza-gestion-restaurantes.onrender.com/equipo) |
| Panel de solicitudes y asesorías (sesión iniciada) | [jaza-gestion-restaurantes.onrender.com/panel](https://jaza-gestion-restaurantes.onrender.com/panel) |
| Swagger UI | [jaza-gestion-restaurantes.onrender.com/swagger-ui/index.html](https://jaza-gestion-restaurantes.onrender.com/swagger-ui/index.html) |
| OpenAPI JSON | [jaza-gestion-restaurantes.onrender.com/v3/api-docs](https://jaza-gestion-restaurantes.onrender.com/v3/api-docs) |

Para ingresar al panel, usa el usuario `equipo` y la contraseña del equipo. Si administras el despliegue y necesitas la contraseña, abre el servicio `jaza-gestion-restaurantes` en Render, entra en **Environment** y pulsa **Copy value** junto a `JAZA_ADMIN_PASSWORD`. Pega ese valor en el campo **Contraseña** del acceso del equipo.

## Recorrido que cubre

```mermaid
flowchart LR
    A[Cliente confirma el formulario] --> B[Solicitud nueva en el panel del equipo]
    B --> W[Cliente revisa y envía su mensaje por WhatsApp]
    W --> R[El cliente y JAZA acuerdan la primera reunión gratuita]
    B --> C[JAZA prepara y comparte propuesta]
    C --> D{Decisión del cliente}
    D -->|Pide ajustes| C
    D -->|Acepta versión vigente| E[Se registra una asesoría]
    E --> F[Panel muestra alcance y entregables acordados]
```

### Para clientes

- Solicitan una cotización sin crear una cuenta. JAZA registra los datos antes de abrir WhatsApp. Si el cliente cierra el chat, el equipo puede atender la solicitud desde el panel.
- Consultan la propuesta mediante un enlace privado.
- Aceptan la versión vigente o solicitan ajustes.
- No pueden aceptar una propuesta vencida o reemplazada.

### Para el equipo de JAZA

- Entra por **Acceso del equipo → Solicitudes → Nuevas** para consultar los datos de contacto, el negocio, la necesidad y la preferencia de reunión. Si el panel ya estaba abierto, pulsa **Actualizar**.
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

## Ejecutar la demo local

Requisitos: Git, Docker Desktop con Docker Compose y puertos `4200`, `5432` y `8080` disponibles.

```powershell
git clone https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes.git
cd jaza-gestion-restaurantes
Copy-Item .env.example .env
```

Edita `.env` antes de iniciar. Define credenciales locales propias, una contraseña de base de datos igual en `POSTGRES_PASSWORD` y `DB_PASSWORD`, y un `JWT_SECRET` aleatorio de al menos 32 caracteres. No uses credenciales de clientes ni contraseñas reales de producción.

Configura `JAZA_WHATSAPP_NUMBER` con el número que recibirá las consultas, incluido el código de país y escrito solo con dígitos. Para cambiar el destinatario en el sitio publicado, actualiza la misma variable en **Environment** del servicio web de Render y aplica el cambio con un despliegue. El número de contacto es visible para quien abra el chat.

```powershell
docker compose up --build
```

Docker expone el portal en el puerto `4200` de tu equipo y la API en el `8080`. Para entrar al panel de tu instalación local, usa los valores de `JAZA_ADMIN_USERNAME` y `JAZA_ADMIN_PASSWORD` de tu archivo `.env`.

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

GitHub Actions prueba el backend y compila el frontend en cada push a `develop` o `main` y en los pull requests dirigidos a cualquiera de las dos ramas.

## Desplegar una copia en Render

Render aloja el portal y la API en un único servicio Docker. Las solicitudes, notas, propuestas, aceptaciones y asesorías se guardan en PostgreSQL 16 de Neon. El plan Free de Neon cuesta cero y no tiene un vencimiento fijo de 30 días. Tiene límites de almacenamiento y de cómputo. [Planes de Neon](https://neon.com/pricing)

1. Crea un proyecto Free en tu cuenta de Neon con PostgreSQL 16. En **Connect**, elige la conexión directa de la base y el rol que usará Flyway.
2. En Render, abre **New → Blueprint**, conecta este repositorio y selecciona `main`. El [Blueprint](render.yaml) crea un servicio web Docker gratuito.
3. Configura `JAZA_EXTERNAL_JDBC_URL` como `jdbc:postgresql://HOST/BASE?sslmode=verify-full&sslrootcert=/etc/ssl/certs/ca-certificates.crt`. Sustituye `HOST` y `BASE` por los de Neon. Guarda el usuario y la contraseña por separado en `JAZA_EXTERNAL_DB_USERNAME` y `JAZA_EXTERNAL_DB_PASSWORD`, y define `JAZA_WHATSAPP_NUMBER`.
4. Despliega y abre el sitio cuando Render muestre **Live**. Para entrar al panel del equipo, consulta las variables `JAZA_ADMIN_USERNAME` y `JAZA_ADMIN_PASSWORD` en **Environment**.

Render y Neon pueden suspender el cómputo cuando hay poca actividad. La primera consulta puede tardar mientras se reactiva el servicio. Para conservar un respaldo independiente, usa `pg_dump` en formato personalizado sobre la conexión directa, guarda el archivo cifrado fuera de Git y prueba su restauración con `pg_restore` en una base vacía.

## Ramas y versiones

- [`main`](https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes/tree/main) contiene la versión estable. Render despliega el portal desde esta rama.
- [`develop`](https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes/tree/develop) reúne los cambios de la próxima versión. Cada funcionalidad se trabaja en una rama `feature/*` creada desde `develop` y se integra mediante un pull request a `develop`.

Cuando la próxima versión esté probada, se integra `develop` en `main` y se etiqueta la entrega. La etiqueta [`v1.0.0`](https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes/tree/v1.0.0) identifica la primera versión del flujo completo.

## Antes de usarlo con clientes reales

La empresa debe validar el catálogo y la descripción de servicios, los entregables y plazos habituales, las monedas y condiciones comerciales, el texto de privacidad y tratamiento de datos, y quiénes tendrán acceso al panel. Los ejemplos que trae la demo son datos ficticios; configuren el catálogo real antes de compartir el portal.

## Seguridad y datos

`.env` está excluido de Git; usa `.env.example` como plantilla y protege también copias de la base de datos. No ingreses información personal real en una demo compartida. Los enlaces de propuesta son privados: compártelos únicamente con el cliente correspondiente.

## Licencia

Proyecto privado de JAZA. Todos los derechos reservados, salvo que la empresa indique otra licencia.
