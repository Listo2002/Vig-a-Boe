package es.javierescudero.vigiaboe.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="entry_versions", uniqueConstraints=@UniqueConstraint(columnNames={"entry_id","version_number"}))
public class EntryVersion {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="entry_id") private BoeEntry entry;
  @Column(name="version_number",nullable=false) private int versionNumber;
  @Column(nullable=false,length=8000) private String snapshot;
  @Column(nullable=false,length=64) private String contentHash;
  @Column(length=500) private String changeSummary;
  @Column(nullable=false) private Instant capturedAt=Instant.now();
  protected EntryVersion(){}
  public EntryVersion(BoeEntry e,int v,String snapshot,String hash,String summary){
    entry=e;versionNumber=v;this.snapshot=snapshot;contentHash=hash;changeSummary=summary;}
  public Long getId(){return id;} public BoeEntry getEntry(){return entry;}
  public int getVersionNumber(){return versionNumber;} public String getSnapshot(){return snapshot;}
  public String getContentHash(){return contentHash;} public String getChangeSummary(){return changeSummary;}
  public Instant getCapturedAt(){return capturedAt;}
}
