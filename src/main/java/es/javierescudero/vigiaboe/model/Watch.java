package es.javierescudero.vigiaboe.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="watches", uniqueConstraints=@UniqueConstraint(columnNames="normalized_term"))
public class Watch {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @Column(nullable=false,length=120) private String term;
  @Column(name="normalized_term",nullable=false,length=120) private String normalizedTerm;
  @Column(nullable=false) private boolean active=true;
  @Column(nullable=false) private Instant createdAt=Instant.now();
  protected Watch(){}
  public Watch(String term,String normalizedTerm){this.term=term;this.normalizedTerm=normalizedTerm;}
  public Long getId(){return id;} public String getTerm(){return term;}
  public String getNormalizedTerm(){return normalizedTerm;}
  public boolean isActive(){return active;} public void setActive(boolean a){active=a;}
  public Instant getCreatedAt(){return createdAt;}
}
