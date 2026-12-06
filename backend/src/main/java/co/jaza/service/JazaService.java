package co.jaza.service;
import co.jaza.api.ApiDtos.*;
import co.jaza.domain.*;
import co.jaza.repo.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.util.*;

@Service
public class JazaService {
 private final QuoteRequestRepository requests; private final InternalNoteRepository notes; private final ProposalRepository proposals; private final AdvisoryRepository advisories;
 public JazaService(QuoteRequestRepository requests,InternalNoteRepository notes,ProposalRepository proposals,AdvisoryRepository advisories){this.requests=requests;this.notes=notes;this.proposals=proposals;this.advisories=advisories;}
 @Transactional
 public RequestView createRequest(CreateRequest input, UUID submissionKey) {
  UUID key = submissionKey == null ? UUID.randomUUID() : submissionKey;
  int inserted = requests.insertSubmission(key, input);
  QuoteRequest stored = requests.findBySubmissionKey(key).orElseThrow();
  if (inserted == 0 && (!"FORMULARIO".equals(stored.getSource()) || !input.equals(CreateRequest.from(stored)))) {
   throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta solicitud ya se registró con otros datos.");
  }
  // El comprobante público refleja la recepción, incluso si el equipo cambió el estado después.
  return new RequestView(stored, RequestStatus.NUEVA);
 }
 @Transactional
 public RequestView registerWhatsApp(WhatsAppInquiry input, UUID key) {
  int inserted = requests.insertWhatsApp(key, input);
  QuoteRequest stored = requests.findBySubmissionKey(key).orElseThrow();
  if (inserted == 0 && !input.matches(stored)) {
   throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta consulta ya se registró con otros datos.");
  }
  return RequestView.from(stored);
 }
 @Transactional(readOnly=true) public List<RequestView> listRequests(RequestStatus status){return requests.findAllByOrderByCreatedAtDesc().stream().filter(r->status==null||r.getStatus()==status).map(RequestView::from).toList();}
 @Transactional public RequestView setStatus(UUID id,StatusChange input){var r=requests.findById(id).orElseThrow(()->new EntityNotFoundException("Solicitud no encontrada"));r.setStatus(input.status());return RequestView.from(r);}
 @Transactional(readOnly=true) public List<NoteView> listNotes(UUID id){if(!requests.existsById(id))throw new EntityNotFoundException("Solicitud no encontrada");return notes.findAllByRequest_IdOrderByCreatedAtDesc(id).stream().map(NoteView::from).toList();}
 @Transactional public NoteView addNote(UUID id,NoteInput input,String author){var r=requests.findById(id).orElseThrow(()->new EntityNotFoundException("Solicitud no encontrada"));return NoteView.from(notes.save(new InternalNote(r,input.body().trim(),author)));}
 @Transactional public ProposalView createProposal(UUID requestId,ProposalInput input){
  var r=requests.findById(requestId).orElseThrow(()->new EntityNotFoundException("Solicitud no encontrada"));
  if(advisories.findByRequest_Id(requestId).isPresent())throw new ResponseStatusException(HttpStatus.CONFLICT,"La asesoría ya fue aceptada; no se pueden crear nuevas versiones");
  int version=proposals.findFirstByRequest_IdOrderByVersionDesc(requestId).map(p->p.getVersion()+1).orElse(1);
  var p=new Proposal(r,version,input.scope().trim(),input.deliverables().trim(),input.timeline().trim(),input.price(),input.currency(),input.validUntil());
  r.setStatus(RequestStatus.PROPUESTA_ENVIADA);
  return ProposalView.from(proposals.save(p));
 }
 @Transactional(readOnly=true) public List<ProposalView> listProposals(UUID requestId){if(!requests.existsById(requestId))throw new EntityNotFoundException("Solicitud no encontrada");return proposals.findAllByRequest_IdOrderByVersionDesc(requestId).stream().map(ProposalView::from).toList();}
 @Transactional public ProposalView shareProposal(UUID proposalId){var p=proposals.findById(proposalId).orElseThrow(()->new EntityNotFoundException("Propuesta no encontrada"));
  var latest=proposals.findFirstByRequest_IdOrderByVersionDesc(p.getRequest().getId()).orElseThrow();
  if(!latest.getId().equals(p.getId()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Solo se puede compartir la versión vigente");
  if(advisories.findByRequest_Id(p.getRequest().getId()).isPresent())throw new ResponseStatusException(HttpStatus.CONFLICT,"La asesoría ya fue aceptada");
  p.share();return ProposalView.from(p);}
 @Transactional public String requestChanges(UUID token,String message){
  var p=proposals.findByShareToken(token).orElseThrow(()->new EntityNotFoundException("Enlace de propuesta no válido"));
  var r=requests.lockById(p.getRequest().getId()).orElseThrow(()->new EntityNotFoundException("Solicitud no encontrada"));
  var latest=proposals.findFirstByRequest_IdOrderByVersionDesc(r.getId()).orElseThrow();
  if(!latest.getId().equals(p.getId()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Esta versión fue reemplazada. Solicita el enlace vigente a JAZA.");
  if(advisories.findByRequest_Id(r.getId()).isPresent())throw new ResponseStatusException(HttpStatus.CONFLICT,"La asesoría ya fue aceptada");
  String detail=(message==null||message.isBlank())?"Sin detalle adicional":message.trim();
  notes.save(new InternalNote(r,"Cliente pidió ajustes a la propuesta: "+detail,"Cliente · enlace privado"));
  r.setStatus(RequestStatus.EN_REVISION);
  return "Recibimos tu solicitud de ajustes. El equipo de JAZA revisará tus comentarios y se pondrá en contacto contigo.";
 }
 @Transactional(readOnly=true) public ClientProposal publicProposal(UUID token){var p=proposals.findByShareToken(token).orElseThrow(()->new EntityNotFoundException("Enlace de propuesta no válido"));
  boolean current=proposals.findFirstByRequest_IdOrderByVersionDesc(p.getRequest().getId()).map(latest->latest.getId().equals(p.getId())).orElse(false);
  return new ClientProposal(p.getId(),p.getVersion(),p.getScope(),p.getDeliverables(),p.getTimeline(),p.getPrice(),p.getCurrency(),p.getValidUntil(),p.getRequest().getFullName(),p.getRequest().getCompany(),current,p.getValidUntil().isBefore(LocalDate.now(ZoneId.of("America/Bogota"))),advisories.findByRequest_Id(p.getRequest().getId()).isPresent());
 }
 @Transactional public AdvisoryView accept(UUID token){
  var found=proposals.findByShareToken(token).orElseThrow(()->new EntityNotFoundException("Enlace de propuesta no válido"));
  var r=requests.lockById(found.getRequest().getId()).orElseThrow(()->new EntityNotFoundException("Solicitud no encontrada"));
  if(advisories.findByRequest_Id(r.getId()).isPresent())throw new ResponseStatusException(HttpStatus.CONFLICT,"Esta propuesta ya fue aceptada");
  var latest=proposals.findFirstByRequest_IdOrderByVersionDesc(r.getId()).orElseThrow();
  if(!latest.getId().equals(found.getId()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Esta versión fue reemplazada. Solicita el enlace vigente a JAZA.");
  if(found.getSharedAt()==null)throw new ResponseStatusException(HttpStatus.CONFLICT,"La propuesta todavía no ha sido compartida por JAZA");
  if(found.getValidUntil().isBefore(LocalDate.now(ZoneId.of("America/Bogota"))))throw new ResponseStatusException(HttpStatus.GONE,"La vigencia de esta propuesta terminó");
  var advisory=advisories.save(new Advisory(r,found));r.setStatus(RequestStatus.ASESORIA_INICIADA);return AdvisoryView.from(advisory);
 }
 @Transactional(readOnly=true) public List<AdvisoryView> listAdvisories(){return advisories.findAllByOrderByAcceptedAtDesc().stream().map(AdvisoryView::from).toList();}
}
