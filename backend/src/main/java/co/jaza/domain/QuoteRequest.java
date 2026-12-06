package co.jaza.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="quote_requests")
public class QuoteRequest {
 @Id private UUID id;
 @Column(name="full_name", nullable=false) private String fullName;
 @Column(nullable=false) private String company;
 @Column(name="business_type") private String businessType;
 private String city;
 private Integer locations;
 private String email;
 @Column(nullable=false) private String source;
 @Column(nullable=false) private String phone;
 @Column(nullable=false, columnDefinition="text") private String need;
 @Column(nullable=false) private String meeting;
 @Column(name="submission_key") private UUID submissionKey;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private RequestStatus status = RequestStatus.NUEVA;
 @Column(name="created_at", nullable=false) private Instant createdAt;
 @Column(name="updated_at", nullable=false) private Instant updatedAt;
 @PreUpdate void update() { updatedAt=Instant.now(); }
 protected QuoteRequest() {}
 public String getMeeting(){return meeting;}
 public UUID getId(){return id;} public String getFullName(){return fullName;} public String getCompany(){return company;}
 public String getBusinessType(){return businessType;} public String getCity(){return city;} public Integer getLocations(){return locations;}
 public String getSource(){return source;}
 public String getEmail(){return email;} public String getPhone(){return phone;} public String getNeed(){return need;}
 public RequestStatus getStatus(){return status;} public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
 public void setStatus(RequestStatus status){this.status=status;}
}
