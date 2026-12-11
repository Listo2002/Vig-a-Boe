package es.javierescudero.vigiaboe.service;
import es.javierescudero.vigiaboe.model.Watch;
import es.javierescudero.vigiaboe.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
/** Seeds clearly-labelled fictional demo data so the UI shows versions, diffs and alerts immediately. */
@Component
public class DemoDataService implements ApplicationRunner {
  private final WatchRepository watches; private final BoeEntryRepository entries;
  private final IngestionService ingestion; private final boolean seedDemo;
  public DemoDataService(WatchRepository w,BoeEntryRepository e,IngestionService i,
      @Value("${vigia.seed-demo:true}") boolean seedDemo){
    watches=w;entries=e;ingestion=i;this.seedDemo=seedDemo;}
  @Override public void run(ApplicationArguments args){ if(seedDemo) seed(); }
  public Map<String,Object> seed(){
    for(String term:List.of("subvenciones","vivienda","oposiciones")){
      String norm=TextNormalizer.normalize(term);
      watches.findByNormalizedTerm(norm).orElseGet(()->watches.save(new Watch(term,norm)));
    }
    if(entries.existsByDemoTrue()) return Map.of("seeded",false,"message","Los datos de demostración ya existían");
    var r1=ingestion.ingestJson(read("demo/demo-sumario-v1.json"),"DEMO",true,LocalDate.of(2026,12,10));
    var r2=ingestion.ingestJson(read("demo/demo-sumario-v2.json"),"DEMO",true,LocalDate.of(2026,12,11));
    return Map.of("seeded",true,"primeraIngesta",r1,"segundaIngesta",r2,
      "nota","Datos ficticios de demostración, no son disposiciones reales del BOE");
  }
  private String read(String path){
    try{return new ClassPathResource(path).getContentAsString(StandardCharsets.UTF_8);}
    catch(Exception e){throw new IllegalStateException("Falta recurso demo "+path,e);}
  }
}
