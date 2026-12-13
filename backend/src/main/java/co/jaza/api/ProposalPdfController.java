package co.jaza.api;

import co.jaza.api.ApiDtos.ClientProposal;
import co.jaza.service.JazaService;
import co.jaza.service.ProposalPdf;
import java.io.IOException;
import java.util.UUID;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProposalPdfController {
    private final JazaService service;

    public ProposalPdfController(JazaService service) {
        this.service = service;
    }

    @GetMapping(value = "/api/admin/proposals/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> teamCopy(@PathVariable UUID id) throws IOException {
        return download(service.teamProposal(id));
    }

    @GetMapping(value = "/api/public/proposals/{token}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> clientCopy(@PathVariable UUID token) throws IOException {
        return download(service.publicProposal(token));
    }

    private ResponseEntity<byte[]> download(ClientProposal proposal) throws IOException {
        String name = "JAZA-propuesta-v" + proposal.version() + ".pdf";
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + name + "\"")
                .body(ProposalPdf.render(proposal));
    }
}
