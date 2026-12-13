"""Recorrido comercial en contenedores efímeros. No recibe direcciones externas."""
from contextlib import contextmanager
from datetime import date, timedelta
import secrets
import subprocess
import time
from urllib.request import urlopen

from playwright.sync_api import expect, sync_playwright


def docker(*args):
    return subprocess.check_output(["docker", *args], text=True).strip()


@contextmanager
def entorno_local():
    sufijo = secrets.token_hex(5)
    red = "jaza-prueba-" + sufijo
    db = "pg-" + sufijo
    clave = secrets.token_urlsafe(26)
    contenedores = []
    docker("network", "create", red)
    try:
        contenedores.append(docker(
            "run", "-d", "--network", red, "--name", db,
            "--tmpfs", "/var/lib/postgresql/data", "-e", f"POSTGRES_PASSWORD={clave}",
            "postgres:16-alpine"))
        for _ in range(60):
            if subprocess.run(["docker", "exec", db, "pg_isready", "-h", "127.0.0.1", "-U", "postgres"],
                              stdout=subprocess.DEVNULL).returncode == 0:
                break
            time.sleep(1)
        app = docker(
            "run", "-d", "--network", red, "-p", "127.0.0.1::8080",
            "-e", f"DATABASE_URL=jdbc:postgresql://{db}:5432/postgres",
            "-e", "DB_USERNAME=postgres", "-e", f"DB_PASSWORD={clave}",
            "-e", "JAZA_ADMIN_USERNAME=equipo", "-e", f"JAZA_ADMIN_PASSWORD={clave}",
            "-e", f"JWT_SECRET={secrets.token_urlsafe(40)}", "jaza:pruebas")
        contenedores.append(app)
        origen = "http://" + docker("port", app, "8080")
        assert origen.startswith("http://127.0.0.1:")
        for _ in range(90):
            try:
                with urlopen(origen + "/equipo", timeout=2) as res:
                    if res.status == 200:
                        break
            except OSError:
                time.sleep(1)
        else:
            raise RuntimeError("El portal local no inició en el tiempo previsto")
        yield origen, clave
    finally:
        if contenedores:
            docker("rm", "-fv", *reversed(contenedores))
        docker("network", "rm", red)


def verificar_pdf(pagina):
    with pagina.expect_download() as archivo:
        pagina.get_by_role("button", name="Descargar PDF").click()
    assert archivo.value.suggested_filename.endswith("-v1.pdf")
    assert archivo.value.path().read_bytes().startswith(b"%PDF-")


def verificar_ancho(pagina):
    assert pagina.evaluate("document.documentElement.scrollWidth <= window.innerWidth"), pagina.url


def recorrido(browser, origen, clave):
    def sesion():
        contexto = browser.new_context(locale="es-CO", timezone_id="America/Bogota")
        contexto.route("**/*", lambda r: r.continue_() if r.request.url.startswith(origen + "/") else r.abort())
        return contexto.new_page()

    equipo = sesion()
    equipo.goto(origen + "/equipo")
    equipo.get_by_label("Usuario").fill("equipo")
    equipo.get_by_label("Contraseña").fill(clave)
    equipo.get_by_role("button", name="Ingresar al panel").click()
    expect(equipo.locator(".metrics b")).to_have_count(4)
    assert equipo.locator(".metrics .featured").evaluate(
        "el => getComputedStyle(el).backgroundColor !== getComputedStyle(el.previousElementSibling).backgroundColor")
    empresa = "Fogón de Muestra"
    equipo.get_by_role("button", name="Registrar consulta de WhatsApp").click()
    equipo.get_by_label("Nombre del contacto").fill("Lucía Demo")
    equipo.get_by_label("Restaurante o empresa").fill(empresa)
    equipo.get_by_label("Teléfono de WhatsApp").fill("+1 202 555 0147")
    equipo.get_by_label("¿Qué necesita el cliente?").fill("Revisar los costos de tres platos.")
    equipo.get_by_role("button", name="Guardar consulta").click()
    expect(equipo.locator(".detail-heading")).to_contain_text(empresa)

    def abrir(nombre):
        equipo.locator("nav").get_by_role("button", name=nombre).click()
        expect(equipo.locator(".refresh-button")).to_be_enabled()

    abrir("Kanban")
    tarjeta = equipo.locator(".board article").filter(has_text=empresa)
    tarjeta.locator("select").select_option("PROPUESTA_ENVIADA")
    expect(equipo.locator(".admin-toast")).to_contain_text("comparte")
    expect(tarjeta.locator("select")).to_be_enabled()
    expect(tarjeta.locator("select")).to_have_value("NUEVA")
    tarjeta.drag_to(equipo.locator('[data-stage="EN_REVISION"] h2'))
    expect(tarjeta.locator("select")).to_have_value("EN_REVISION")
    equipo.reload()
    expect(equipo.locator(".metrics b")).to_have_count(4)
    for ancho in (320, 390):
        equipo.set_viewport_size({"width": ancho, "height": 800})
        for nombre in ("Resumen", "Solicitudes", "Clientes", "Asesorías", "Kanban"):
            abrir(nombre)
            verificar_ancho(equipo)
    expect(tarjeta.locator("select")).to_have_value("EN_REVISION")
    tarjeta.locator("select").select_option("DESCARTADA")
    expect(tarjeta.locator("select")).to_have_value("DESCARTADA")
    tarjeta.locator("select").select_option("EN_REVISION")
    expect(tarjeta.locator("select")).to_have_value("EN_REVISION")
    abrir("Clientes")
    buscar = equipo.get_by_role("searchbox")
    for consulta in ("fogon", "Lucia", "(202) 555-0147"):
        buscar.fill(consulta)
        expect(equipo.locator(".client")).to_have_count(1)
        expect(equipo.locator(".client")).to_contain_text(empresa)
    equipo.locator(".client button").click()
    expect(equipo.locator(".detail-status select")).to_have_value("EN_REVISION")
    verificar_ancho(equipo)
    equipo.get_by_role("button", name="Nueva versión").click()
    equipo.get_by_label("Alcance").fill("Calcular los costos por porción.")
    equipo.get_by_label("Entregables").fill("Tres fichas técnicas")
    equipo.get_by_label("Plazo").fill("3 semanas")
    equipo.get_by_label("Vigente hasta").fill(str(date.today() + timedelta(days=21)))
    equipo.get_by_label("Precio").fill("850000")
    equipo.get_by_role("button", name="Guardar nueva versión").click()
    expect(equipo.locator(".history-top")).to_contain_text("Borrador")
    verificar_pdf(equipo)
    equipo.get_by_role("button", name="Compartir propuesta").click()
    url = equipo.locator(".share-link code").inner_text()
    assert url.startswith(origen + "/p/")
    expect(equipo.locator(".detail-status select")).to_have_value("PROPUESTA_ENVIADA")
    verificar_ancho(equipo)
    cliente = sesion()
    cliente.set_viewport_size({"width": 320, "height": 740})
    cliente.goto(url)
    verificar_pdf(cliente)
    verificar_ancho(cliente)
    cliente.get_by_role("button", name="Aceptar propuesta").click()
    expect(cliente.get_by_text("Esta propuesta ya fue aceptada.")).to_be_visible()
    abrir("Kanban")
    expect(tarjeta.locator("select")).to_have_count(0)
    expect(tarjeta).to_contain_text("Propuesta aceptada")
    abrir("Asesorías")
    expect(equipo.locator(".advisory-card").filter(has_text=empresa)).to_have_count(1)
    abrir("Resumen")
    expect(equipo.locator(".metrics b").nth(2)).to_have_text("1")
    expect(equipo.locator(".totals")).to_contain_text("850.000")
    print("Panel, búsqueda, Kanban, PDF, aceptación y resumen verificados en escritorio y móvil.")


if __name__ == "__main__":
    with entorno_local() as datos, sync_playwright() as pw:
        navegador = pw.chromium.launch()
        try:
            recorrido(navegador, *datos)
        finally:
            navegador.close()
