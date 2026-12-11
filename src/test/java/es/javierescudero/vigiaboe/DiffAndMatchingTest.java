package es.javierescudero.vigiaboe;
import es.javierescudero.vigiaboe.service.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class DiffAndMatchingTest {
  private final DiffService diff=new DiffService();
  @Test void diffMarksAddedRemovedAndContext(){
    var lines=diff.diff("Título: Ayudas\nPlazo: 30 días\nFin","Título: Ayudas\nPlazo: 45 días\nFin");
    assertTrue(lines.stream().anyMatch(l->l.type().equals("removed")&&l.text().contains("30")));
    assertTrue(lines.stream().anyMatch(l->l.type().equals("added")&&l.text().contains("45")));
    assertTrue(lines.stream().anyMatch(l->l.type().equals("context")&&l.text().equals("Fin")));
    assertEquals("+1 líneas / -1 líneas",diff.summarize("a\nb","a\nc"));
  }
  @Test void matchingIsAccentAndCaseInsensitive(){
    assertTrue(TextNormalizer.matches("vivienda","SUBVENCIONES PARA VIVIENDA"));
    assertTrue(TextNormalizer.matches("oposiciones","Oposiciones y concursos"));
    assertTrue(TextNormalizer.matches("funcion publica","MINISTERIO DE FUNCIÓN PÚBLICA"));
    assertFalse(TextNormalizer.matches("vivienda","Ayudas al transporte"));
  }
}
