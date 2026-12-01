package co.jaza.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;
@Entity @Table(name="proposals",uniqueConstraints=@UniqueConstraint(columnNames={"request_id","version"}))
public class Proposal {
 @Id private UUID id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="request_id") private QuoteRequest request;
 @Column(nullable=false) private int version;
 @Column(nullable=false,columnDefinition="text") private String scope;
 @Column(nullable=false,columnDefinition="text") private String deliverables;
 @Column(nullable=false) private String timeline;
 @Column(nullable=false,precision=14,scale=2) private BigDecimal price;
 @Column(nullable=false,length=3) private String currency;
 @Column(name="valid_until",nullable=false) private LocalDate validUntil;
 @Column(name="share_token",nullable=false,unique=true) private UUID shareToken;
 @Column(name="shared_at") private Instant sharedAt;
 @Column(name="created_at",nullable=false) private Instant createdAt;
 @PrePersist void create(){if(id==null)id=UUID.randomUUID();createdAt=Instant.now();}
 protected Proposal(){}
 public Proposal(QuoteRequest request,int version,String scope,String deliverables,String timeline,BigDecimal price,String currency,LocalDate validUntil){
  this.request=request;this.version=version;this.scope=scope;this.deliverables=deliverables;this.timeline=timeline;this.price=price;this.currency=currency;this.validUntil=validUntil;this.shareToken=UUID.randomUUID();
 }
 public void share(){if(sharedAt==null)sharedAt=Instant.now();}
 public UUID getId(){return id;} public QuoteRequest getRequest(){return request;} public int getVersion(){return version;}
 public String getScope(){return scope;} public String getDeliverables(){return deliverables;} public String getTimeline(){return timeline;}
 public BigDecimal getPrice(){return price;} public String getCurrency(){return currency;} public LocalDate getValidUntil(){return validUntil;}
 public UUID getShareToken(){return shareToken;} public Instant getSharedAt(){return sharedAt;} public Instant getCreatedAt(){return createdAt;}
}
