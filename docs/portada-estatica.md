# Publicación de la portada de JAZA

La [portada estática](https://jaza-consultoria-restaurantes.netlify.app/) está publicada como sitio público en el plan Free de Netlify. Solo se sirven los archivos de [`sitio-estatico/`](../sitio-estatico/). La fotografía, la tipografía y el CSS se descargan del mismo dominio. El HTML abre `wa.me` directamente y funciona con JavaScript desactivado. La solicitud se registra en el panel cuando un cliente usa el formulario de Render. El contacto directo desde esta portada abre una conversación en WhatsApp.

### Publicar una actualización

1. Crea una rama `feature/*` desde `develop`, modifica `sitio-estatico/` y abre un PR a `develop`. Con CI en verde, promueve la entrega a `main` por PR.
2. Desde la raíz del repositorio, empaqueta únicamente los archivos de la portada de `main`. El ZIP se crea en la carpeta temporal.
   ```powershell
   git fetch origin
   $paquete = Join-Path $env:TEMP 'jaza-portada.zip'
   git archive --format=zip --output="$paquete" origin/main:sitio-estatico
   ```
3. Abre el proyecto existente **jaza-consultoria-restaurantes** en Netlify. En sus despliegues, carga el ZIP como actualización manual de producción. Mantén el acceso **Public** y el plan **Free**. [Administrar el sitio](https://app.netlify.com/projects/jaza-consultoria-restaurantes).
4. En GitHub Actions, ejecuta **Portada estática** con **Run workflow**, elige la rama `main` e introduce el número comercial confirmado. La ejecución comprueba el repositorio y la URL pública en móvil y escritorio. [Abrir la comprobación](https://github.com/MiguelArbelaez0/jaza-gestion-restaurantes/actions/workflows/portada.yml).

### Actualizar el número comercial

Confirma con JAZA el número destinado a clientes. En [index.html](../sitio-estatico/index.html), cambia los dígitos que siguen a `https://wa.me/` en el enlace **Cotizar por WhatsApp**. Usa el prefijo internacional, sin espacios ni signo `+`. Si cambias el mensaje, codifica el texto del parámetro `text` para una URL y ajusta el mensaje esperado en [la prueba](../pruebas/portada.py).

El formulario del portal utiliza su propia variable `JAZA_WHATSAPP_NUMBER`. Si cambia la línea de la empresa, actualízala también en Render y confirma el valor en el [contacto público de la aplicación](https://jaza-gestion-restaurantes.onrender.com/api/public/contact). La portada usa el número incluido en el HTML y nunca consulta ese servicio al abrirse. Publica la actualización y verifica ambos enlaces.

### Probar en el equipo

```powershell
python -m pip install playwright==1.65.2
python -m playwright install chromium
python pruebas/portada.py
```

Para probar producción, añade `--url https://jaza-consultoria-restaurantes.netlify.app/` y `--telefono` seguido del número confirmado. La prueba bloquea todas las peticiones ajenas al origen de la página, incluida la navegación a WhatsApp al pulsar Enter. Verifica el destino del formulario, la carga de los recursos locales, la ausencia de desbordamiento horizontal y el foco del teclado a 320, 390 y 1280 píxeles.

La fotografía se generó para la portada. DM Sans se distribuye bajo la [licencia SIL Open Font License](../sitio-estatico/OFL-DM-Sans.txt).
