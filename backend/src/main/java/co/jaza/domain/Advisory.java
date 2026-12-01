package co.jaza.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="advisories",uniqueConstraints=@UniqueConstraint(columnNames="request_id"))
public class Advisory {
 @Id private UUID id;
 @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="request_id",unique=true) private QuoteRequest request;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="proposal_id") private Proposal proposal;
 @Column(name="accepted_at",nullable=false) private Instant acceptedAt;
 @Column(nullable=false) private String status="INICIADA";
 @Column(name="created_at",nullable=false) private Instant createdAt;
 @PrePersist void create(){if(id==null)id=UUID.randomUUID();createdAt=Instant.now();}
 protected Advisory(){}
 public Advisory(QuoteRequest request,Proposal proposal){this.request=request;this.proposal=proposal;this.acceptedAt=Instant.now();}
 public UUID getId(){return id;} public QuoteRequest getRequest(){return request;} public Proposal getProposal(){return proposal;} public Instant getAcceptedAt(){return acceptedAt;} public String getStatus(){return status;}
}
