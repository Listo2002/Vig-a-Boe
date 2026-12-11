package es.javierescudero.vigiaboe;
import es.javierescudero.vigiaboe.model.Watch;
import es.javierescudero.vigiaboe.repository.*;
import es.javierescudero.vigiaboe.service.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
class ParserAndIngestionTest {
  @Autowired BoeSumarioParser parser; @Autowired IngestionService ingestion;
  @Autowired WatchRepository watches; @Autowired BoeEntryRepository entries;
  @Autowired EntryVersionRepository versions; @Autowired AlertRepository alerts;
  String fixture(String name) throws Exception {
    return new ClassPathResource("fixtures/"+name).getContentAsString(StandardCharsets.UTF_8);}
  @BeforeEach void clean(){
    alerts.deleteAll(); versions.deleteAll(); entries.deleteAll(); watches.deleteAll();
    watches.save(new Watch("subvenciones",TextNormalizer.normalize("subvenciones")));
    watches.save(new Watch("oposiciones",TextNormalizer.normalize("oposiciones")));
  }
  @Test void parserHandlesObjectAndArrayItems() throws Exception {
    var items=parser.parse(fixture("sumario-v1.json"));
    assertEquals(3,items.size());
    assertEquals("BOE-DEMO-2026-001",items.get(0).boeId());
    assertTrue(items.get(0).urlPdf().endsWith("001.pdf"));
    assertEquals(LocalDate.of(2026,12,10),items.get(0).publishedDate());
  }
  @Test void ingestionIsIdempotentAndVersionsChangesWithAlerts() throws Exception {
    var r1=ingestion.ingestJson(fixture("sumario-v1.json"),"TEST",true,LocalDate.of(2026,12,10));
    assertEquals(3,r1.created()); assertEquals(0,r1.updated());
    assertTrue(r1.alertsCreated()>=2);
    long alertCount=alerts.count();
    var again=ingestion.ingestJson(fixture("sumario-v1.json"),"TEST",true,LocalDate.of(2026,12,10));
    assertEquals(0,again.created()); assertEquals(0,again.updated()); assertEquals(3,again.unchanged());
    assertEquals(alertCount,alerts.count());
    var r2=ingestion.ingestJson(fixture("sumario-v2.json"),"TEST",true,LocalDate.of(2026,12,11));
    assertEquals(1,r2.created()); assertEquals(1,r2.updated()); assertEquals(1,r2.unchanged());
    var changed=entries.findByBoeId("BOE-DEMO-2026-001").orElseThrow();
    assertEquals(2,changed.getCurrentVersion());
    assertEquals(2,versions.findByEntryOrderByVersionNumberAsc(changed).size());
    assertTrue(alerts.findTop100ByOrderByCreatedAtDesc().stream()
      .anyMatch(a->a.getType().name().equals("CHANGED")));
  }
}
