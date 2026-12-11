package es.javierescudero.vigiaboe.service;
import java.text.Normalizer;
import java.util.Locale;
public final class TextNormalizer {
  private TextNormalizer(){}
  public static String normalize(String s){
    if(s==null) return "";
    String n=Normalizer.normalize(s,Normalizer.Form.NFD).replaceAll("\\p{M}","");
    return n.toLowerCase(Locale.ROOT).replaceAll("\\s+"," ").trim();
  }
  public static boolean matches(String term,String... fields){
    String t=normalize(term); if(t.isBlank()) return false;
    for(String f:fields) if(normalize(f).contains(t)) return true;
    return false;
  }
}
