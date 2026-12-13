package co.jaza.api;
import co.jaza.api.ApiDtos.*;
import co.jaza.domain.RequestStatus;
import co.jaza.security.JwtService;
import co.jaza.service.JazaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
@RestController
public class ApiController {
 private final JazaService service;private final JwtService jwt;private final String username,password;
 private final String whatsappNumber;

 public ApiController(JazaService service, JwtService jwt, @Value("${app.admin-username}") String username,
                      @Value("${app.admin-password}") String password, @Value("${app.whatsapp-number}") String whatsappNumber) {
  this.service = service;
  this.jwt = jwt;
  this.username = username;
  this.password = password;
  this.whatsappNumber = whatsappNumber.strip();
 }

 @GetMapping("/api/public/contact")
 public ResponseEntity<PublicContact> contact() {
  if (!whatsappNumber.matches("[1-9][0-9]{7,14}")) {
   return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
  }
  return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(new PublicContact(whatsappNumber));
 }
 @PostMapping("/api/auth/login") public AuthView login(@Valid @RequestBody AuthInput input){
  boolean userOk=MessageDigest.isEqual(username.getBytes(StandardCharsets.UTF_8),input.username().getBytes(StandardCharsets.UTF_8));
  boolean passOk=MessageDigest.isEqual(password.getBytes(StandardCharsets.UTF_8),input.password().getBytes(StandardCharsets.UTF_8));
  if(!userOk||!passOk)throw new org.springframework.web.server.ResponseStatusException(HttpStatus.UNAUTHORIZED,"Usuario o contraseña incorrectos");return new AuthView(jwt.issue(username),username);
 }
 @PostMapping("/api/public/requests")
 @ResponseStatus(HttpStatus.CREATED)
 public RequestView request(@Valid @RequestBody CreateRequest input,
                            @RequestHeader(name="Idempotency-Key", required=false) UUID submissionKey) {
  return service.createRequest(input, submissionKey);
 }
 @GetMapping("/api/public/proposals/{token}") public ClientProposal proposal(@PathVariable UUID token){return service.publicProposal(token);}
 @PostMapping("/api/public/proposals/{token}/accept") @ResponseStatus(HttpStatus.CREATED) public AdvisoryView accept(@PathVariable UUID token){return service.accept(token);}
 @PostMapping("/api/public/proposals/{token}/changes") public Map<String,String> changes(@PathVariable UUID token,@RequestBody(required=false) Map<String,String> input){return Map.of("message",service.requestChanges(token,input==null?null:input.get("message")));}
 @GetMapping("/api/admin/dashboard")
 public Dashboard dashboard() { return service.dashboard(); }
 @GetMapping("/api/admin/requests") public List<RequestView> requests(@RequestParam(required=false) RequestStatus status){return service.listRequests(status);}
 @PostMapping("/api/admin/requests/whatsapp")
 @ResponseStatus(HttpStatus.CREATED)
 public RequestView registerWhatsApp(@Valid @RequestBody WhatsAppInquiry input,
                                     @RequestHeader("Idempotency-Key") UUID submissionKey) {
  return service.registerWhatsApp(input, submissionKey);
 }
 @PutMapping("/api/admin/requests/{id}/status") public RequestView status(@PathVariable UUID id,@Valid @RequestBody StatusChange input){return service.setStatus(id,input);}
 @GetMapping("/api/admin/requests/{id}/notes") public List<NoteView> notes(@PathVariable UUID id){return service.listNotes(id);}
 @PostMapping("/api/admin/requests/{id}/notes") @ResponseStatus(HttpStatus.CREATED) public NoteView note(@PathVariable UUID id,@Valid @RequestBody NoteInput input,Authentication auth){return service.addNote(id,input,auth.getName());}
 @GetMapping("/api/admin/requests/{id}/proposals") public List<ProposalView> proposals(@PathVariable UUID id){return service.listProposals(id);}
 @PostMapping("/api/admin/requests/{id}/proposals") @ResponseStatus(HttpStatus.CREATED) public ProposalView proposal(@PathVariable UUID id,@Valid @RequestBody ProposalInput input){return service.createProposal(id,input);}
 @PostMapping("/api/admin/proposals/{id}/share") public ProposalView share(@PathVariable UUID id){return service.shareProposal(id);}
 @GetMapping("/api/admin/advisories") public List<AdvisoryView> advisories(){return service.listAdvisories();}
}
