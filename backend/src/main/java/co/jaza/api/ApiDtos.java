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
   @NotBlank @Size(max=40) String phone,@NotBlank @Size(max=5000) String need) {
  public QuoteRequest entity(){return new QuoteRequest(fullName.trim(),company.trim(),businessType.trim(),city.trim(),locations,email.trim(),phone.trim(),need.trim());}
 }
 public record RequestView(UUID id,String fullName,String company,String businessType,String city,int locations,String email,String phone,String need,RequestStatus status,Instant createdAt) {
  public static RequestView from(QuoteRequest r){return new RequestView(r.getId(),r.getFullName(),r.getCompany(),r.getBusinessType(),r.getCity(),r.getLocations(),r.getEmail(),r.getPhone(),r.getNeed(),r.getStatus(),r.getCreatedAt());}
 }
 public record StatusChange(@NotNull RequestStatus status){}
 public record NoteInput(@NotBlank @Size(max=3000) String body){}
 public record NoteView(UUID id,String body,String author,Instant createdAt){public static NoteView from(InternalNote n){return new NoteView(n.getId(),n.getBody(),n.getAuthor(),n.getCreatedAt());}}
 public record ProposalInput(@NotBlank @Size(max=5000) String scope,@NotBlank @Size(max=5000) String deliverables,
   @NotBlank @Size(max=180) String timeline,@NotNull @DecimalMin("0.01") BigDecimal price,
   @NotBlank @Pattern(regexp="COP|USD|EUR") String currency,@NotNull LocalDate validUntil){}
 public record ProposalView(UUID id,UUID requestId,int version,String scope,String deliverables,String timeline,BigDecimal price,String currency,LocalDate validUntil,UUID shareToken,Instant sharedAt,Instant createdAt,String clientName,String company) {
  public static ProposalView from(Proposal p){return new ProposalView(p.getId(),p.getRequest().getId(),p.getVersion(),p.getScope(),p.getDeliverables(),p.getTimeline(),p.getPrice(),p.getCurrency(),p.getValidUntil(),p.getShareToken(),p.getSharedAt(),p.getCreatedAt(),p.getRequest().getFullName(),p.getRequest().getCompany());}
 }
 public record ClientProposal(UUID id,int version,String scope,String deliverables,String timeline,BigDecimal price,String currency,LocalDate validUntil,String clientName,String company,boolean current,boolean expired,boolean accepted){}
 public record AdvisoryView(UUID id,UUID requestId,UUID proposalId,int proposalVersion,Instant acceptedAt,String status,String clientName,String company,String deliverables,String scope,String timeline) {
  public static AdvisoryView from(Advisory a){var p=a.getProposal();var r=a.getRequest();return new AdvisoryView(a.getId(),r.getId(),p.getId(),p.getVersion(),a.getAcceptedAt(),a.getStatus(),r.getFullName(),r.getCompany(),p.getDeliverables(),p.getScope(),p.getTimeline());}
 }
 public record AuthInput(@NotBlank String username,@NotBlank String password){}
 public record AuthView(String token,String username){}
}
