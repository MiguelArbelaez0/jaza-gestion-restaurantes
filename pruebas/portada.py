"""Comprueba la portada sin contactar a WhatsApp, Render ni Neon."""
import argparse
import functools
import re
import threading
from contextlib import contextmanager
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from urllib.parse import parse_qs, urlsplit

from playwright.sync_api import expect, sync_playwright

SITIO = Path(__file__).resolve().parents[1] / "sitio-estatico"
FORMULARIO = "https://jaza-gestion-restaurantes.onrender.com/solicitar"
MENSAJE = "Hola, me interesa cotizar una asesoría para mi restaurante"


@contextmanager
def servidor_local():
    handler = functools.partial(SimpleHTTPRequestHandler, directory=str(SITIO))
    with ThreadingHTTPServer(("127.0.0.1", 0), handler) as servidor:
        hilo = threading.Thread(target=servidor.serve_forever, daemon=True)
        hilo.start()
        try:
            yield f"http://127.0.0.1:{servidor.server_port}/"
        finally:
            servidor.shutdown()
            hilo.join()


def comprobar(navegador, url, ancho, telefono):
    probados = []
    bloqueados = []
    origen = urlsplit(url)
    contexto = navegador.new_context(viewport={"width": ancho, "height": 850},
                                     java_script_enabled=False, service_workers="block")
    pagina = contexto.new_page()

    def solo_origen(ruta):
        peticion = ruta.request
        destino = urlsplit(peticion.url)
        if peticion.method != "GET" or (destino.scheme, destino.netloc) != (origen.scheme, origen.netloc):
            bloqueados.append(peticion.url)
            ruta.abort()
        else:
            probados.append(destino.path)
            ruta.continue_()

    contexto.route("**/*", solo_origen)
    try:
        respuesta = pagina.goto(url, wait_until="networkidle", timeout=45000)
        assert respuesta and respuesta.status == 200, "La portada debe devolver HTTP 200"
        expect(pagina).to_have_title("JAZA | Consultoría para Restaurantes")
        expect(pagina.get_by_role("heading", level=1)).to_be_visible()
        principal = pagina.get_by_role("link", name="Cotizar por WhatsApp", exact=True)
        flotante = pagina.get_by_role("link", name="Escríbenos por WhatsApp", exact=True)
        formulario = pagina.get_by_role("link", name="Abrir formulario de cotización", exact=True)
        expect(formulario).to_have_attribute("href", FORMULARIO)
        expect(pagina.get_by_text(re.compile("puede tardar en cargar"))).to_be_visible()
        href = principal.get_attribute("href")
        expect(flotante).to_have_attribute("href", href)
        enlace = urlsplit(href)
        assert enlace.scheme == "https" and enlace.netloc == "wa.me"
        assert re.fullmatch(r"/[1-9][0-9]{7,14}", enlace.path)
        if telefono:
            assert enlace.path == "/" + telefono, "El número difiere del contacto comercial confirmado"
        assert parse_qs(enlace.query) == {"text": [MENSAJE]}
        assert pagina.locator("html").evaluate("(e) => e.scrollWidth <= innerWidth"), "Desbordamiento horizontal"
        expect(pagina.locator("main img, main picture")).to_have_count(0)
        assert not any(path.endswith("/mesa.webp") for path in probados)
        for recurso in ("estilos.css", "dm-sans.woff2"):
            assert any(path.endswith("/" + recurso) for path in probados), recurso
        expect(flotante).to_be_in_viewport(ratio=1)
        posicion = flotante.bounding_box()
        pagina.evaluate("window.scrollTo(0, document.documentElement.scrollHeight)")
        expect(flotante).to_be_in_viewport(ratio=1)
        assert flotante.bounding_box() == posicion
        pagina.evaluate("window.scrollTo(0, 0)")
        for link in (principal, formulario, flotante):
            for _ in range(10):
                pagina.keyboard.press("Tab")
                if link.evaluate("(e) => e === document.activeElement"):
                    break
            expect(link).to_be_focused()
            assert link.evaluate("(e) => getComputedStyle(e).outlineStyle !== 'none'")
            assert link.bounding_box()["height"] >= 44
            link.evaluate("e => e.scrollIntoView({block: 'center'})")
            assert link.evaluate("""e => {
                const r = e.getBoundingClientRect();
                return e.contains(document.elementFromPoint(r.x + r.width / 2, r.y + r.height / 2));
            }"""), "Otro elemento cubre el enlace"
        assert not bloqueados, f"La página intentó contactar dominios externos: {bloqueados}"
        # Interceptamos el destino antes de la red, también al activar con Enter.
        expect(flotante).to_be_focused()
        with pagina.expect_event("requestfailed", predicate=lambda r: r.url == href, timeout=8000):
            pagina.keyboard.press("Enter")
        assert bloqueados == [href], "El botón debe abrir directamente el enlace verificado"
        print(f"{ancho}px: HTTP 200, recursos propios, teclado, teléfono, mensaje y formulario correctos.")
    finally:
        contexto.close()


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--url", help="URL publicada; por defecto usa un servidor local.")
    parser.add_argument("--telefono", help="Contacto comercial esperado, con prefijo internacional.")
    args = parser.parse_args()
    with sync_playwright() as pw, servidor_local() as local:
        browser = pw.chromium.launch()
        try:
            for ancho in (320, 390, 1280):
                comprobar(browser, args.url or local, ancho, args.telefono)
        finally:
            browser.close()
