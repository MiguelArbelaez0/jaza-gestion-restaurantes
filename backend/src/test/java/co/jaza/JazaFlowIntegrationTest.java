package co.jaza;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.env.Environment;
import org.springframework.http.*;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.*;
import org.openpdf.text.pdf.PdfReader;
import org.openpdf.text.pdf.parser.PdfTextExtractor;
import static org.junit.jupiter.api.Assertions.*;

@Testcontainers(disabledWithoutDocker=true)
@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT, properties="app.whatsapp-number=12025550142")
class JazaFlowIntegrationTest {
 private static final ZoneId JAZA_ZONE = ZoneId.of("America/Bogota");
 @Container static final PostgreSQLContainer<?> postgres=new PostgreSQLContainer<>("postgres:16-alpine").withDatabaseName("jaza_test").withUsername("test").withPassword("test");
 @DynamicPropertySource static void db(DynamicPropertyRegistry registry){registry.add("spring.datasource.url",postgres::getJdbcUrl);registry.add("spring.datasource.username",postgres::getUsername);registry.add("spring.datasource.password",postgres::getPassword);registry.add("app.jwt-secret",()->"integration-test-secret-key-with-at-least-32-bytes");registry.add("app.admin-username",()->"equipo");registry.add("app.admin-password",()->"clave-test-segura");}
 @LocalServerPort int port;
 @Autowired TestRestTemplate rest;

 private String base(){return "http://localhost:"+port;}
 @Test void publicContactReturnsOnlyTheConfiguredWhatsAppNumber() {
  var response = rest.getForEntity(base() + "/api/public/contact", Map.class);
  assertEquals(HttpStatus.OK, response.getStatusCode());
  assertEquals(Map.of("whatsappNumber", "12025550142"), response.getBody());
 }
 private String adminToken(){var response=rest.postForEntity(base()+"/api/auth/login",Map.of("username","equipo","password","clave-test-segura"),Map.class);assertEquals(200,response.getStatusCode().value());return (String)response.getBody().get("token");}
 private HttpHeaders auth(){var h=new HttpHeaders();h.setBearerAuth(adminToken());h.setContentType(MediaType.APPLICATION_JSON);return h;}
 private Map<String,Object> requestBody(){String id=UUID.randomUUID().toString();return Map.of("fullName","Cliente Prueba","company","Restaurante Prueba","businessType","Restaurante","city","Bogotá","locations",1,"email","prueba-"+id+"@example.com","phone","+57 300 000 0000","need","Mejorar operación y revisar costos");}
 private Map<String,Object> createRequest(){var r=rest.postForEntity(base()+"/api/public/requests",requestBody(),Map.class);assertEquals(201,r.getStatusCode().value());return r.getBody();}
 private Map<String,Object> proposalBody(LocalDate validUntil){return Map.of("scope","Diagnóstico de operación y menú","deliverables","Informe de diagnóstico\nPlan de trabajo","timeline","6 semanas","price",3200000,"currency","COP","validUntil",validUntil.toString());}
 private Map<String,Object> createProposal(Map<String,Object> request,LocalDate expiry){String token=adminToken();var headers=new HttpHeaders();headers.setBearerAuth(token);headers.setContentType(MediaType.APPLICATION_JSON);var entity=new HttpEntity<>(proposalBody(expiry),headers);var response=rest.postForEntity(base()+"/api/admin/requests/"+request.get("id")+"/proposals",entity,Map.class);assertEquals(201,response.getStatusCode().value());return response.getBody();}
 private Map<String,Object> share(Map<String,Object> proposal){var headers=new HttpHeaders();headers.setBearerAuth(adminToken());var r=rest.postForEntity(base()+"/api/admin/proposals/"+proposal.get("id")+"/share",new HttpEntity<>(headers),Map.class);assertEquals(200,r.getStatusCode().value());return r.getBody();}
 private ResponseEntity<Map> accept(String shareToken){return rest.postForEntity(base()+"/api/public/proposals/"+shareToken+"/accept",Map.of(),Map.class);}

 private Map<?,?> dashboard() {
  return rest.exchange(base()+"/api/admin/dashboard", HttpMethod.GET, new HttpEntity<>(auth()), Map.class).getBody();
 }

 private HttpStatusCode move(Map<?,?> request, String before, String after) {
  var data = Map.of("previousStatus", before, "status", after);
  return rest.exchange(base()+"/api/admin/requests/"+request.get("id")+"/status", HttpMethod.PUT,
      new HttpEntity<>(data, auth()), String.class).getStatusCode();
 }

 @Test void boardAndDashboardUseSharedRequestsAndExactAcceptedAmounts() {
  var initial = dashboard();
  var request = createRequest();
  assertEquals(HttpStatus.OK, move(request, "NUEVA", "EN_REVISION"));
  assertEquals(HttpStatus.CONFLICT, move(request, "NUEVA", "DESCARTADA"));
  assertEquals(HttpStatus.CONFLICT, move(request, "EN_REVISION", "ASESORIA_INICIADA"));
  var first = createProposal(request, LocalDate.now(JAZA_ZONE).plusDays(7));
  assertEquals(HttpStatus.CONFLICT, move(request, "EN_REVISION", "PROPUESTA_ENVIADA"));
  assertEquals(initial, dashboard());
  share(first);
  var next = new HashMap<>(proposalBody(LocalDate.now(JAZA_ZONE).plusDays(9)));
  next.put("currency", "EUR");
  next.put("price", 1850.75);
  var second = rest.postForEntity(base()+"/api/admin/requests/"+request.get("id")+"/proposals",
      new HttpEntity<>(next, auth()), Map.class).getBody();
  share(second);
  assertEquals(HttpStatus.CREATED, accept((String)second.get("shareToken")).getStatusCode());
  assertEquals(HttpStatus.CONFLICT, move(request, "ASESORIA_INICIADA", "DESCARTADA"));
  var updated = dashboard();
  assertEquals(((Number)initial.get("sharedRequests")).intValue()+1, updated.get("sharedRequests"));
  assertEquals(((Number)initial.get("acceptedRequests")).intValue()+1, updated.get("acceptedRequests"));
  var totals = (Map<?,?>)updated.get("acceptedTotals");
  assertEquals(1850.75, totals.get("EUR"));
  assertEquals(((Map<?,?>)initial.get("acceptedTotals")).get("COP"), totals.get("COP"));
  assertFalse((boolean)rest.getForObject(base()+"/api/public/proposals/"+first.get("shareToken"),Map.class).get("accepted"));
 }

 @Test void pdfIsPrivateUntilSharedAndExcludesInternalData() throws Exception {
  var request = createRequest();
  String path = base()+"/api/admin/requests/"+request.get("id");
  rest.postForEntity(path+"/notes", new HttpEntity<>(Map.of("body", "Texto reservado del equipo"), auth()), Map.class);
  var proposal = createProposal(request, LocalDate.now(JAZA_ZONE).plusDays(15));
  String team = base()+"/api/admin/proposals/"+proposal.get("id")+"/pdf";
  String client = base()+"/api/public/proposals/"+proposal.get("shareToken")+"/pdf";
  for (String restricted : List.of(team, base()+"/api/admin/dashboard")) {
   assertTrue(Set.of(401,403).contains(rest.getForEntity(restricted,byte[].class).getStatusCode().value()));
  }
  assertEquals(HttpStatus.NOT_FOUND, rest.getForEntity(client,byte[].class).getStatusCode());
  assertEquals(HttpStatus.NOT_FOUND, rest.getForEntity(base()+"/api/public/proposals/"+proposal.get("id")+"/pdf",byte[].class).getStatusCode());
  var draft = rest.exchange(team, HttpMethod.GET, new HttpEntity<>(auth()), byte[].class);
  assertEquals(HttpStatus.OK, draft.getStatusCode());
  try (var pdf = new PdfReader(draft.getBody())) {
   assertTrue(new PdfTextExtractor(pdf).getTextFromPage(1).contains("Borrador"));
  }
  share(proposal);
  var response = rest.getForEntity(client,byte[].class);
  assertEquals(MediaType.APPLICATION_PDF, response.getHeaders().getContentType());
  assertEquals("JAZA-propuesta-v1.pdf", response.getHeaders().getContentDisposition().getFilename());
  assertTrue(response.getHeaders().getCacheControl().contains("no-store"));
  try (var pdf = new PdfReader(response.getBody())) {
   String content = new PdfTextExtractor(pdf).getTextFromPage(1);
   for (var value : List.of("Restaurante Prueba", "Diagnóstico", "Plan de trabajo", "COP", "3.200.000", "6 semanas", "Compartida")) {
    assertTrue(content.contains(value), value);
   }
   assertFalse(content.contains("Texto reservado"));
   assertFalse(content.contains((String)proposal.get("shareToken")));
   assertFalse(content.contains((String)request.get("email")));
  }
 }

 @Test void simultaneousSubmissionsProduceOneCompleteRequestInTheTeamPanel() throws Exception {
  var form = new HashMap<>(requestBody());
  form.put("meeting", "Presencial");
  var headers = new HttpHeaders();
  headers.set("Idempotency-Key", UUID.randomUUID().toString());
  var entity = new HttpEntity<>(form, headers);
  var gate = new CountDownLatch(1);
  String url = base() + "/api/public/requests";
  Callable<ResponseEntity<Map>> submit = () -> {
   gate.await();
   return rest.postForEntity(url, entity, Map.class);
  };
  try (var pool = Executors.newFixedThreadPool(2)) {
   var first = pool.submit(submit);
   var second = pool.submit(submit);
   gate.countDown();
   var receipt = first.get(15, TimeUnit.SECONDS);
   var retry = second.get(15, TimeUnit.SECONDS);
   assertEquals(HttpStatus.CREATED, receipt.getStatusCode());
   assertEquals(HttpStatus.CREATED, retry.getStatusCode());
   assertEquals(receipt.getBody(), retry.getBody());
   var team = rest.exchange(base()+"/api/admin/requests?status=NUEVA", HttpMethod.GET,
       new HttpEntity<>(auth()), List.class);
   assertEquals(HttpStatus.OK, team.getStatusCode());
   var rows = ((List<?>) team.getBody()).stream().map(row -> (Map<?,?>) row)
       .filter(row -> form.get("email").equals(row.get("email"))).toList();
   assertEquals(List.of(receipt.getBody()), rows);
   form.forEach((field, value) -> assertEquals(value, receipt.getBody().get(field), field));
   assertEquals("NUEVA", receipt.getBody().get("status"));
  }
  form.put("company", "Otro negocio");
  var conflict = rest.postForEntity(url, entity, Map.class);
  assertEquals(HttpStatus.CONFLICT, conflict.getStatusCode());
  assertFalse(conflict.getBody().containsKey("email"));
 }

 @Test void teamCanRegisterAWhatsAppInquiryAndShareItsProposal() {
  String url = base() + "/api/admin/requests/whatsapp";
  var input = Map.of("fullName", "Contacto Demo", "company", "Restaurante Demo",
      "phone", "+57 300 000 0123", "need", "Revisar costos");
  var anonymous = rest.postForEntity(url, input, Map.class);
  assertTrue(Set.of(401, 403).contains(anonymous.getStatusCode().value()));
  var headers = auth();
  headers.set("Idempotency-Key", UUID.randomUUID().toString());
  var invalid = new HashMap<>(input);
  invalid.put("phone", "sin teléfono");
  assertEquals(HttpStatus.BAD_REQUEST, rest.postForEntity(url, new HttpEntity<>(invalid, headers), Map.class).getStatusCode());
  var entity = new HttpEntity<>(input, headers);
  var response = rest.postForEntity(url, entity, Map.class);
  assertEquals(HttpStatus.CREATED, response.getStatusCode());
  var inquiry = response.getBody();
  assertEquals("WHATSAPP", inquiry.get("source"));
  assertEquals("NUEVA", inquiry.get("status"));
  assertNull(inquiry.get("email"));
  assertNull(inquiry.get("locations"));
  assertEquals(inquiry, rest.postForEntity(url, entity, Map.class).getBody());
  var team = rest.exchange(base()+"/api/admin/requests?status=NUEVA", HttpMethod.GET, new HttpEntity<>(headers), List.class);
  assertEquals(1, Collections.frequency(team.getBody(), inquiry));
  var changed = new HashMap<>(input);
  changed.put("need", "Otra consulta");
  assertEquals(HttpStatus.CONFLICT, rest.postForEntity(url, new HttpEntity<>(changed, headers), Map.class).getStatusCode());
  assertEquals(HttpStatus.CONFLICT, rest.postForEntity(base()+"/api/public/requests", new HttpEntity<>(requestBody(), headers), Map.class).getStatusCode());
  var proposal = share(createProposal(inquiry, LocalDate.now(JAZA_ZONE).plusDays(10)));
  assertEquals(inquiry.get("id"), proposal.get("requestId"));
  var accepted = accept((String) proposal.get("shareToken"));
  assertEquals(HttpStatus.CREATED, accepted.getStatusCode());
  assertEquals(inquiry.get("id"), accepted.getBody().get("requestId"));
 }

 @Test void completeJourneyAndConcurrentAcceptCreatesOneAdvisory() throws Exception {
  var request=createRequest();var proposal=share(createProposal(request,LocalDate.now(JAZA_ZONE).plusDays(10)));
  var publicView=rest.getForEntity(base()+"/api/public/proposals/"+proposal.get("shareToken"),Map.class);
  assertEquals(200,publicView.getStatusCode().value());assertEquals(true,publicView.getBody().get("current"));
  assertFalse(publicView.getBody().containsKey("email"));assertFalse(publicView.getBody().containsKey("need"));assertFalse(publicView.getBody().containsKey("notes"));
  var unauthorized=rest.getForEntity(base()+"/api/admin/requests/"+request.get("id")+"/notes",Map.class);assertTrue(unauthorized.getStatusCode().value()==401||unauthorized.getStatusCode().value()==403);
  var pool=Executors.newFixedThreadPool(2);var gate=new CountDownLatch(1);
  Callable<ResponseEntity<Map>> call=()->{gate.await();return accept((String)proposal.get("shareToken"));};
  var a=pool.submit(call);var b=pool.submit(call);gate.countDown();var one=a.get(20,TimeUnit.SECONDS);var two=b.get(20,TimeUnit.SECONDS);pool.shutdownNow();
  assertEquals(1,List.of(one,two).stream().filter(x->x.getStatusCode().value()==201).count());
  assertEquals(1,List.of(one,two).stream().filter(x->x.getStatusCode().value()==409).count());
  var headers=new HttpHeaders();headers.setBearerAuth(adminToken());var advisories=rest.exchange(base()+"/api/admin/advisories",HttpMethod.GET,new HttpEntity<>(headers),List.class);
  assertEquals(1L,((List<?>)advisories.getBody()).stream().filter(a2->((Map<?,?>)a2).get("requestId").equals(request.get("id"))).count());
  var created=(Map<?,?>)advisories.getBody().stream().filter(a2->((Map<?,?>)a2).get("requestId").equals(request.get("id"))).findFirst().orElseThrow();
  assertEquals(proposal.get("id"),created.get("proposalId"));assertEquals(1,created.get("proposalVersion"));assertNotNull(created.get("acceptedAt"));
 }

 @Test void expiredAndReplacedProposalsCannotBeAccepted() {
  var expiredRequest=createRequest();var expired=share(createProposal(expiredRequest,LocalDate.now(JAZA_ZONE).minusDays(1)));
  assertEquals(410,accept((String)expired.get("shareToken")).getStatusCode().value());
  var revisedRequest=createRequest();var first=share(createProposal(revisedRequest,LocalDate.now(JAZA_ZONE).plusDays(15)));
  createProposal(revisedRequest,LocalDate.now(JAZA_ZONE).plusDays(20));
  var oldView=rest.getForEntity(base()+"/api/public/proposals/"+first.get("shareToken"),Map.class);
  assertEquals(false,oldView.getBody().get("current"));
  assertEquals(409,accept((String)first.get("shareToken")).getStatusCode().value());
 }

 @Test void adjustmentRequestIsPrivateAndVisibleToJaza() {
  var request=createRequest();var proposal=share(createProposal(request,LocalDate.now(JAZA_ZONE).plusDays(10)));
  rest.postForEntity(base()+"/api/public/proposals/"+proposal.get("shareToken")+"/changes",Map.of("message","Revisemos el plazo y el alcance"),Map.class);
  var headers=new HttpHeaders();headers.setBearerAuth(adminToken());var notes=rest.exchange(base()+"/api/admin/requests/"+request.get("id")+"/notes",HttpMethod.GET,new HttpEntity<>(headers),List.class);
  assertEquals(1,notes.getBody().size());assertTrue(((Map<?,?>)notes.getBody().getFirst()).get("body").toString().contains("Revisemos el plazo"));
 }
}
