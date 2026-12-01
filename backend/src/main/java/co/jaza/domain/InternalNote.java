package co.jaza.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="internal_notes")
public class InternalNote {
 @Id private UUID id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="request_id") private QuoteRequest request;
 @Column(nullable=false,columnDefinition="text") private String body;
 @Column(nullable=false) private String author;
 @Column(name="created_at",nullable=false) private Instant createdAt;
 @PrePersist void create(){if(id==null)id=UUID.randomUUID();createdAt=Instant.now();}
 protected InternalNote(){}
 public InternalNote(QuoteRequest request,String body,String author){this.request=request;this.body=body;this.author=author;}
 public UUID getId(){return id;} public String getBody(){return body;} public String getAuthor(){return author;} public Instant getCreatedAt(){return createdAt;}
}
