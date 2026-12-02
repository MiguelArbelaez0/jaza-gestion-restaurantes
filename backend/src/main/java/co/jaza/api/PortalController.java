package co.jaza.api;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PortalController {
    @GetMapping({"/solicitar", "/equipo", "/panel", "/p/{token}"})
    public String portal() {
        return "forward:/index.html";
    }
}
