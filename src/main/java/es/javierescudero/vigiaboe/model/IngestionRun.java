package es.javierescudero.vigiaboe.model;
import jakarta.persistence.*;
import java.time.*;
@Entity @Table(name="ingestion_runs")
public class IngestionRun {
  public enum Status { RUNNING, OK, ERROR }
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @Column(nullable=false,length=40) private String source;
  @Column(nullable=false) private LocalDate summaryDate;
  @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private Status status=Status.RUNNING;
  private int fetched; private int created; private int updated; private int unchanged; private int alertsCreated;
  @Column(length=1000) private String error;
  @Column(nullable=false) private Instant startedAt=Instant.now();
  private Instant finishedAt;
  protected IngestionRun(){}
  public IngestionRun(String source,LocalDate date){this.source=source;summaryDate=date;}
  public void finish(int f,int c,int u,int un,int a){fetched=f;created=c;updated=u;unchanged=un;alertsCreated=a;status=Status.OK;finishedAt=Instant.now();}
  public void fail(String e){status=Status.ERROR;error=e==null?null:e.substring(0,Math.min(1000,e.length()));finishedAt=Instant.now();}
  public Long getId(){return id;} public String getSource(){return source;} public LocalDate getSummaryDate(){return summaryDate;}
  public Status getStatus(){return status;} public int getFetched(){return fetched;} public int getCreated(){return created;}
  public int getUpdated(){return updated;} public int getUnchanged(){return unchanged;} public int getAlertsCreated(){return alertsCreated;}
  public String getError(){return error;} public Instant getStartedAt(){return startedAt;} public Instant getFinishedAt(){return finishedAt;}
}
