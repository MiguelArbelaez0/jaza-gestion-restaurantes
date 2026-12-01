package co.jaza.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="quote_requests")
public class QuoteRequest {
 @Id private UUID id;
 @Column(name="full_name", nullable=false) private String fullName;
 @Column(nullable=false) private String company;
 @Column(name="business_type", nullable=false) private String businessType;
 @Column(nullable=false) private String city;
 @Column(nullable=false) private int locations;
 @Column(nullable=false) private String email;
 @Column(nullable=false) private String phone;
 @Column(nullable=false, columnDefinition="text") private String need;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private RequestStatus status = RequestStatus.NUEVA;
 @Column(name="created_at", nullable=false) private Instant createdAt;
 @Column(name="updated_at", nullable=false) private Instant updatedAt;
 @PrePersist void create() { if (id == null) id=UUID.randomUUID(); createdAt=Instant.now(); updatedAt=createdAt; }
 @PreUpdate void update() { updatedAt=Instant.now(); }
 protected QuoteRequest() {}
 public QuoteRequest(String fullName,String company,String businessType,String city,int locations,String email,String phone,String need) {
  this.fullName=fullName; this.company=company; this.businessType=businessType; this.city=city; this.locations=locations; this.email=email; this.phone=phone; this.need=need;
 }
 public UUID getId(){return id;} public String getFullName(){return fullName;} public String getCompany(){return company;}
 public String getBusinessType(){return businessType;} public String getCity(){return city;} public int getLocations(){return locations;}
 public String getEmail(){return email;} public String getPhone(){return phone;} public String getNeed(){return need;}
 public RequestStatus getStatus(){return status;} public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
 public void setStatus(RequestStatus status){this.status=status;}
}
