package es.javierescudero.vigiaboe.service;
import es.javierescudero.vigiaboe.model.*;
import es.javierescudero.vigiaboe.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.*;
@Service
public class IngestionService {
  private final BoeClient client; private final BoeSumarioParser parser;
  private final BoeEntryRepository entries; private final EntryVersionRepository versions;
  private final WatchRepository watches; private final AlertRepository alerts;
  private final IngestionRunRepository runs; private final DiffService diff; private final AlertNotifier notifier;
  public IngestionService(BoeClient c,BoeSumarioParser p,BoeEntryRepository e,EntryVersionRepository v,
      WatchRepository w,AlertRepository a,IngestionRunRepository r,DiffService d,AlertNotifier n){
    client=c;parser=p;entries=e;versions=v;watches=w;alerts=a;runs=r;diff=d;notifier=n;}
  public record Result(Long runId,String source,LocalDate date,int fetched,int created,int updated,int unchanged,int alertsCreated){}

  @Transactional
  public Result ingestFromBoe(LocalDate date){
    IngestionRun run=runs.save(new IngestionRun("BOE",date));
    try{
      Result r=ingestItems(parser.parse(client.fetchSummaryJson(date)),false,"BOE",date,run);
      return r;
    }catch(RuntimeException e){ run.fail(e.getMessage()); runs.save(run); throw e; }
  }
  @Transactional
  public Result ingestJson(String json,String source,boolean demo,LocalDate date){
    IngestionRun run=runs.save(new IngestionRun(source,date));
    try{ return ingestItems(parser.parse(json),demo,source,date,run); }
    catch(RuntimeException e){ run.fail(e.getMessage()); runs.save(run); throw e; }
  }
  private Result ingestItems(List<BoeItem> items,boolean demo,String source,LocalDate date,IngestionRun run){
    int created=0,updated=0,unchanged=0,alertsCreated=0;
    List<Watch> active=watches.findByActiveTrueOrderByTermAsc();
    // De-duplicate within the same summary by BOE id, keeping the first occurrence.
    Map<String,BoeItem> byId=new LinkedHashMap<>();
    for(BoeItem i:items) if(i.boeId()!=null&&!i.boeId().isBlank()) byId.putIfAbsent(i.boeId(),i);
    for(BoeItem item:byId.values()){
      String snapshot=item.snapshot(); String hash=sha256(snapshot);
      Optional<BoeEntry> existing=entries.findByBoeId(item.boeId());
      if(existing.isEmpty()){
        BoeEntry e=entries.save(new BoeEntry(item.boeId(),item.title(),item.section(),item.department(),
          item.epigraph(),item.publishedDate(),item.urlHtml(),item.urlPdf(),item.urlXml(),hash,demo));
        versions.save(new EntryVersion(e,1,snapshot,hash,"Primera captura"));
        created++;
        alertsCreated+=raiseAlerts(active,e,1,Alert.Type.NEW,item);
      }else{
        BoeEntry e=existing.get();
        if(e.getContentHash().equals(hash)){ e.touch(); entries.save(e); unchanged++; }
        else{
          String before=versions.findByEntryAndVersionNumber(e,e.getCurrentVersion())
            .map(EntryVersion::getSnapshot).orElse("");
          e.applyChange(item.title(),item.section(),item.department(),item.epigraph(),
            item.urlHtml(),item.urlPdf(),item.urlXml(),hash);
          entries.save(e);
          versions.save(new EntryVersion(e,e.getCurrentVersion(),snapshot,hash,diff.summarize(before,snapshot)));
          updated++;
          alertsCreated+=raiseAlerts(active,e,e.getCurrentVersion(),Alert.Type.CHANGED,item);
        }
      }
    }
    run.finish(byId.size(),created,updated,unchanged,alertsCreated); runs.save(run);
    return new Result(run.getId(),source,date,byId.size(),created,updated,unchanged,alertsCreated);
  }
  private int raiseAlerts(List<Watch> active,BoeEntry e,int version,Alert.Type type,BoeItem item){
    int n=0;
    for(Watch w:active){
      if(TextNormalizer.matches(w.getTerm(),item.title(),item.department(),item.epigraph(),item.section())
          && !alerts.existsByWatchAndEntryAndEntryVersion(w,e,version)){
        String msg=(type==Alert.Type.NEW?"Nueva disposición":"Disposición modificada")
          +" que coincide con '"+w.getTerm()+"': "+item.title();
        Alert a=alerts.save(new Alert(w,e,version,type,msg));
        notifier.notify(a); n++;
      }
    }
    return n;
  }
  static String sha256(String s){
    try{
      byte[] d=MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(d);
    }catch(Exception e){throw new IllegalStateException(e);}
  }
}
