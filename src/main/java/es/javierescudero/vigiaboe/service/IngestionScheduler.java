package es.javierescudero.vigiaboe.service;
import org.slf4j.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.*;
@Component
public class IngestionScheduler {
  private static final Logger log=LoggerFactory.getLogger(IngestionScheduler.class);
  private final IngestionService ingestion; private final boolean enabled;
  public IngestionScheduler(IngestionService i,@Value("${vigia.scheduler.enabled:true}") boolean enabled){
    ingestion=i;this.enabled=enabled;}
  @Scheduled(cron="${vigia.scheduler.cron}",zone="Europe/Madrid")
  public void daily(){
    if(!enabled) return;
    LocalDate today=LocalDate.now(ZoneId.of("Europe/Madrid"));
    try{ log.info("Ingesta programada BOE {}: {}",today,ingestion.ingestFromBoe(today)); }
    catch(RuntimeException e){ log.warn("Ingesta programada falló (¿festivo/sin BOE?): {}",e.getMessage()); }
  }
}
