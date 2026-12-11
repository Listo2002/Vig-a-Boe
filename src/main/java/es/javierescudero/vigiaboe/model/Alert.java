package es.javierescudero.vigiaboe.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="alerts", indexes=@Index(name="idx_alert_created",columnList="created_at"))
public class Alert {
  public enum Type { NEW, CHANGED }
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @ManyToOne(fetch=FetchType.LAZY,optional=false) private Watch watch;
  @ManyToOne(fetch=FetchType.LAZY,optional=false) private BoeEntry entry;
  @Column(nullable=false) private int entryVersion;
  @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private Type type;
  @Column(nullable=false,length=1000) private String message;
  @Column(name="is_read",nullable=false) private boolean read;
  @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
  protected Alert(){}
  public Alert(Watch w,BoeEntry e,int v,Type t,String m){watch=w;entry=e;entryVersion=v;type=t;message=m;}
  public Long getId(){return id;} public Watch getWatch(){return watch;} public BoeEntry getEntry(){return entry;}
  public int getEntryVersion(){return entryVersion;} public Type getType(){return type;}
  public String getMessage(){return message;} public boolean isRead(){return read;}
  public void markRead(){read=true;} public Instant getCreatedAt(){return createdAt;}
}
