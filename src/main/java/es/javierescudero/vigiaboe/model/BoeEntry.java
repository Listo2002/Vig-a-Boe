package es.javierescudero.vigiaboe.model;
import jakarta.persistence.*;
import java.time.*;
@Entity @Table(name="boe_entries", uniqueConstraints=@UniqueConstraint(columnNames="boe_id"),
 indexes={@Index(name="idx_entry_date",columnList="published_date"),@Index(name="idx_entry_last_seen",columnList="last_seen_at")})
public class BoeEntry {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @Column(name="boe_id",nullable=false,length=40) private String boeId;
  @Column(nullable=false,length=2000) private String title;
  @Column(length=300) private String section;
  @Column(length=500) private String department;
  @Column(length=500) private String epigraph;
  @Column(name="published_date",nullable=false) private LocalDate publishedDate;
  @Column(length=500) private String urlHtml;
  @Column(length=500) private String urlPdf;
  @Column(length=500) private String urlXml;
  @Column(nullable=false) private int currentVersion=1;
  @Column(nullable=false,length=64) private String contentHash;
  @Column(nullable=false) private boolean demo;
  @Column(nullable=false) private Instant firstSeenAt=Instant.now();
  @Column(name="last_seen_at",nullable=false) private Instant lastSeenAt=Instant.now();
  protected BoeEntry(){}
  public BoeEntry(String boeId,String title,String section,String department,String epigraph,LocalDate publishedDate,
      String urlHtml,String urlPdf,String urlXml,String contentHash,boolean demo){
    this.boeId=boeId;this.title=title;this.section=section;this.department=department;this.epigraph=epigraph;
    this.publishedDate=publishedDate;this.urlHtml=urlHtml;this.urlPdf=urlPdf;this.urlXml=urlXml;
    this.contentHash=contentHash;this.demo=demo;}
  public void applyChange(String title,String section,String department,String epigraph,String urlHtml,String urlPdf,String urlXml,String hash){
    this.title=title;this.section=section;this.department=department;this.epigraph=epigraph;
    this.urlHtml=urlHtml;this.urlPdf=urlPdf;this.urlXml=urlXml;this.contentHash=hash;
    this.currentVersion++;this.lastSeenAt=Instant.now();}
  public void touch(){lastSeenAt=Instant.now();}
  public Long getId(){return id;} public String getBoeId(){return boeId;} public String getTitle(){return title;}
  public String getSection(){return section;} public String getDepartment(){return department;}
  public String getEpigraph(){return epigraph;} public LocalDate getPublishedDate(){return publishedDate;}
  public String getUrlHtml(){return urlHtml;} public String getUrlPdf(){return urlPdf;} public String getUrlXml(){return urlXml;}
  public int getCurrentVersion(){return currentVersion;} public String getContentHash(){return contentHash;}
  public boolean isDemo(){return demo;} public Instant getFirstSeenAt(){return firstSeenAt;} public Instant getLastSeenAt(){return lastSeenAt;}
}
