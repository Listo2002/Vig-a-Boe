package es.javierescudero.vigiaboe.web;
import es.javierescudero.vigiaboe.model.*;
import es.javierescudero.vigiaboe.repository.*;
import es.javierescudero.vigiaboe.service.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.util.*;
@RestController
@RequestMapping("/api")
public class ApiController {
  private final WatchRepository watches; private final BoeEntryRepository entries;
  private final EntryVersionRepository versions; private final AlertRepository alerts;
  private final IngestionRunRepository runs; private final IngestionService ingestion;
  private final DemoDataService demo; private final DiffService diff;
  public ApiController(WatchRepository w,BoeEntryRepository e,EntryVersionRepository v,AlertRepository a,
      IngestionRunRepository r,IngestionService i,DemoDataService d,DiffService df){
    watches=w;entries=e;versions=v;alerts=a;runs=r;ingestion=i;demo=d;diff=df;}

  public record WatchRequest(@NotBlank @Size(min=2,max=120) String term){}
  public record WatchDto(Long id,String term,boolean active,Instant createdAt){
    static WatchDto of(Watch w){return new WatchDto(w.getId(),w.getTerm(),w.isActive(),w.getCreatedAt());}}
  public record EntryDto(Long id,String boeId,String title,String section,String department,String epigraph,
      LocalDate publishedDate,String urlHtml,String urlPdf,int currentVersion,boolean demo,Instant lastSeenAt){
    static EntryDto of(BoeEntry e){return new EntryDto(e.getId(),e.getBoeId(),e.getTitle(),e.getSection(),
      e.getDepartment(),e.getEpigraph(),e.getPublishedDate(),e.getUrlHtml(),e.getUrlPdf(),
      e.getCurrentVersion(),e.isDemo(),e.getLastSeenAt());}}
  public record AlertDto(Long id,String watchTerm,Long entryId,String boeId,String entryTitle,int entryVersion,
      String type,String message,boolean read,Instant createdAt){
    static AlertDto of(Alert a){return new AlertDto(a.getId(),a.getWatch().getTerm(),a.getEntry().getId(),
      a.getEntry().getBoeId(),a.getEntry().getTitle(),a.getEntryVersion(),a.getType().name(),
      a.getMessage(),a.isRead(),a.getCreatedAt());}}
  public record RunDto(Long id,String source,LocalDate summaryDate,String status,int fetched,int created,
      int updated,int unchanged,int alertsCreated,String error,Instant startedAt,Instant finishedAt){
    static RunDto of(IngestionRun r){return new RunDto(r.getId(),r.getSource(),r.getSummaryDate(),r.getStatus().name(),
      r.getFetched(),r.getCreated(),r.getUpdated(),r.getUnchanged(),r.getAlertsCreated(),r.getError(),
      r.getStartedAt(),r.getFinishedAt());}}

  @GetMapping("/health")
  public Map<String,Object> health(){
    return Map.of("status","ok","service","vigia-boe","entries",entries.count(),
      "watches",watches.count(),"unreadAlerts",alerts.countByReadFalse());
  }
  @GetMapping("/dashboard")
  @Transactional(readOnly=true)
  public Map<String,Object> dashboard(){
    return Map.of(
      "latestEntries",entries.findTop50ByOrderByLastSeenAtDesc().stream().limit(10).map(EntryDto::of).toList(),
      "alerts",alerts.findTop100ByOrderByCreatedAtDesc().stream().limit(10).map(AlertDto::of).toList(),
      "watches",watches.findAll().stream().map(WatchDto::of).toList(),
      "runs",runs.findTop20ByOrderByStartedAtDesc().stream().limit(5).map(RunDto::of).toList(),
      "unreadAlerts",alerts.countByReadFalse());
  }
  @GetMapping("/watches") public List<WatchDto> listWatches(){
    return watches.findAll().stream().sorted(Comparator.comparing(Watch::getTerm)).map(WatchDto::of).toList();}
  @PostMapping("/watches") public ResponseEntity<WatchDto> createWatch(@Valid @RequestBody WatchRequest req){
    String norm=TextNormalizer.normalize(req.term());
    if(watches.findByNormalizedTerm(norm).isPresent())
      throw new ResponseStatusException(HttpStatus.CONFLICT,"Ya existe una vigilancia para ese término");
    Watch w=watches.save(new Watch(req.term().trim(),norm));
    return ResponseEntity.status(HttpStatus.CREATED).body(WatchDto.of(w));
  }
  @PatchMapping("/watches/{id}/active") public WatchDto setActive(@PathVariable Long id,@RequestParam boolean active){
    Watch w=watches.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Vigilancia no encontrada"));
    w.setActive(active); return WatchDto.of(watches.save(w));
  }
  @DeleteMapping("/watches/{id}") public ResponseEntity<Void> deleteWatch(@PathVariable Long id){
    if(!watches.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Vigilancia no encontrada");
    watches.deleteById(id); return ResponseEntity.noContent().build();
  }
  @GetMapping("/entries") public List<EntryDto> listEntries(@RequestParam(required=false) String q){
    return entries.findTop50ByOrderByLastSeenAtDesc().stream()
      .filter(e->q==null||q.isBlank()||TextNormalizer.matches(q,e.getTitle(),e.getDepartment(),e.getEpigraph(),e.getSection(),e.getBoeId()))
      .map(EntryDto::of).toList();
  }
  @GetMapping("/entries/{id}") @Transactional(readOnly=true)
  public Map<String,Object> entryDetail(@PathVariable Long id){
    BoeEntry e=entries.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Disposición no encontrada"));
    List<EntryVersion> vs=versions.findByEntryOrderByVersionNumberAsc(e);
    List<Map<String,Object>> versionDtos=new ArrayList<>();
    for(int i=0;i<vs.size();i++){
      EntryVersion v=vs.get(i);
      Map<String,Object> m=new LinkedHashMap<>();
      m.put("version",v.getVersionNumber()); m.put("capturedAt",v.getCapturedAt());
      m.put("changeSummary",v.getChangeSummary()); m.put("snapshot",v.getSnapshot());
      m.put("diffFromPrevious",i==0?List.of():diff.diff(vs.get(i-1).getSnapshot(),v.getSnapshot()));
      versionDtos.add(m);
    }
    return Map.of("entry",EntryDto.of(e),"versions",versionDtos);
  }
  @GetMapping("/alerts") @Transactional(readOnly=true) public List<AlertDto> listAlerts(){
    return alerts.findTop100ByOrderByCreatedAtDesc().stream().map(AlertDto::of).toList();}
  @PatchMapping("/alerts/{id}/read") @Transactional public AlertDto markRead(@PathVariable Long id){
    Alert a=alerts.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Alerta no encontrada"));
    a.markRead(); return AlertDto.of(alerts.save(a));
  }
  @PostMapping("/ingestion/boe") public IngestionService.Result ingestBoe(
      @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate date){
    return ingestion.ingestFromBoe(date==null?LocalDate.now(ZoneId.of("Europe/Madrid")):date);
  }
  @GetMapping("/ingestion/runs") public List<RunDto> listRuns(){
    return runs.findTop20ByOrderByStartedAtDesc().stream().map(RunDto::of).toList();}
  @PostMapping("/demo/seed") public Map<String,Object> seedDemo(){ return demo.seed(); }

  @ExceptionHandler(ResponseStatusException.class)
  public ResponseEntity<Map<String,String>> handle(ResponseStatusException e){
    return ResponseEntity.status(e.getStatusCode()).body(Map.of("error",String.valueOf(e.getReason())));
  }
}
