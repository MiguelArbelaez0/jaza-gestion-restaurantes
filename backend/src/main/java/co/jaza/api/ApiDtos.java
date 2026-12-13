package co.jaza.api;

import co.jaza.domain.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public final class ApiDtos {
 private ApiDtos(){}
 public record PublicContact(String whatsappNumber) {}
 public record CreateRequest(@NotBlank @Size(max=120) String fullName,@NotBlank @Size(max=160) String company,
   @NotBlank @Size(max=100) String businessType,@NotBlank @Size(max=100) String city,
   @Min(1) @Max(1000) int locations,@NotBlank @Email @Size(max=180) String email,
   @NotBlank @Size(max=40) String phone,@NotBlank @Size(max=5000) String need,
   @Pattern(regexp="Virtual|Presencial|Por definir") String meeting) {
  public CreateRequest {
   fullName = clean(fullName); company = clean(company); businessType = clean(businessType);
   city = clean(city); email = clean(email); phone = clean(phone); need = clean(need);
   meeting = meeting == null ? "Por definir" : meeting;
  }
  private static String clean(String value) { return value == null ? null : value.strip(); }

  public static CreateRequest from(QuoteRequest r) {
   return new CreateRequest(r.getFullName(), r.getCompany(), r.getBusinessType(), r.getCity(),
       r.getLocations(), r.getEmail(), r.getPhone(), r.getNeed(), r.getMeeting());
  }
 }
 public record WhatsAppInquiry(@NotBlank @Size(max=120) String fullName, @NotBlank @Size(max=160) String company,
   @NotBlank @Size(max=40) @Pattern(regexp="[+]?(?:[ ()-]*[0-9]){7,15}[ ()-]*") String phone,
   @NotBlank @Size(max=5000) String need) {
  public WhatsAppInquiry {
   fullName = CreateRequest.clean(fullName); company = CreateRequest.clean(company);
   phone = CreateRequest.clean(phone); need = CreateRequest.clean(need);
  }
  public boolean matches(QuoteRequest r) {
   return "WHATSAPP".equals(r.getSource()) && fullName.equals(r.getFullName()) && company.equals(r.getCompany())
       && phone.equals(r.getPhone()) && need.equals(r.getNeed());
  }
 }
 public record RequestView(UUID id,String fullName,String company,String businessType,String city,Integer locations,String email,String phone,String need,String meeting,String source,RequestStatus status,Instant createdAt) {
  public static RequestView from(QuoteRequest r){return new RequestView(r,r.getStatus());}
  public RequestView(QuoteRequest r, RequestStatus status) {
   this(r.getId(), r.getFullName(), r.getCompany(), r.getBusinessType(), r.getCity(), r.getLocations(),
       r.getEmail(), r.getPhone(), r.getNeed(), r.getMeeting(), r.getSource(), status, r.getCreatedAt());
  }
 }
 public record StatusChange(@NotNull RequestStatus status, RequestStatus previousStatus){}
 public record Dashboard(long sharedRequests, long acceptedRequests, Map<String, BigDecimal> acceptedTotals) {}
 public record NoteInput(@NotBlank @Size(max=3000) String body){}
 public record NoteView(UUID id,String body,String author,Instant createdAt){public static NoteView from(InternalNote n){return new NoteView(n.getId(),n.getBody(),n.getAuthor(),n.getCreatedAt());}}
 public record ProposalInput(@NotBlank @Size(max=5000) String scope,@NotBlank @Size(max=5000) String deliverables,
   @NotBlank @Size(max=180) String timeline,@NotNull @DecimalMin("0.01") @Digits(integer=12, fraction=2) BigDecimal price,
   @NotBlank @Pattern(regexp="COP|USD|EUR") String currency,@NotNull LocalDate validUntil){}
 public record ProposalView(UUID id,UUID requestId,int version,String scope,String deliverables,String timeline,BigDecimal price,String currency,LocalDate validUntil,UUID shareToken,Instant sharedAt,Instant createdAt,String clientName,String company) {
  public static ProposalView from(Proposal p){return new ProposalView(p.getId(),p.getRequest().getId(),p.getVersion(),p.getScope(),p.getDeliverables(),p.getTimeline(),p.getPrice(),p.getCurrency(),p.getValidUntil(),p.getShareToken(),p.getSharedAt(),p.getCreatedAt(),p.getRequest().getFullName(),p.getRequest().getCompany());}
 }
 public record ClientProposal(UUID id,int version,String scope,String deliverables,String timeline,BigDecimal price,String currency,LocalDate validUntil,String clientName,String company,boolean current,boolean expired,boolean accepted,boolean shared){}
 public record AdvisoryView(UUID id,UUID requestId,UUID proposalId,int proposalVersion,Instant acceptedAt,String status,String clientName,String company,String deliverables,String scope,String timeline) {
  public static AdvisoryView from(Advisory a){var p=a.getProposal();var r=a.getRequest();return new AdvisoryView(a.getId(),r.getId(),p.getId(),p.getVersion(),a.getAcceptedAt(),a.getStatus(),r.getFullName(),r.getCompany(),p.getDeliverables(),p.getScope(),p.getTimeline());}
 }
 public record AuthInput(@NotBlank String username,@NotBlank String password){}
 public record AuthView(String token,String username){}
}
