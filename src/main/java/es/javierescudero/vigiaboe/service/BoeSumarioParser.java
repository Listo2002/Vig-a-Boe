package es.javierescudero.vigiaboe.service;
import com.fasterxml.jackson.databind.*;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
/**
 * Parser for the BOE open-data summary JSON:
 * GET https://www.boe.es/datosabiertos/api/boe/sumario/{AAAAMMDD} with Accept: application/json.
 * Shape: data.sumario.diario[].seccion[].departamento[].epigrafe[].item (object or array);
 * items may also hang directly from departamento in some sections.
 */
@Component
public class BoeSumarioParser {
  private final ObjectMapper mapper=new ObjectMapper();
  public List<BoeItem> parse(String json){
    try{
      JsonNode root=mapper.readTree(json);
      JsonNode sumario=root.path("data").path("sumario");
      if(sumario.isMissingNode()) throw new IllegalArgumentException("Respuesta BOE sin data.sumario");
      String fecha=sumario.path("metadatos").path("fecha_publicacion").asText("");
      LocalDate date=fecha.matches("\\d{8}")
        ? LocalDate.parse(fecha,DateTimeFormatter.BASIC_ISO_DATE) : LocalDate.now();
      List<BoeItem> items=new ArrayList<>();
      for(JsonNode diario: array(sumario.path("diario")))
        for(JsonNode seccion: array(diario.path("seccion"))){
          String secName=text(seccion,"nombre");
          for(JsonNode dep: array(seccion.path("departamento"))){
            String depName=text(dep,"nombre");
            for(JsonNode item: array(dep.path("item"))) items.add(toItem(item,secName,depName,null,date));
            for(JsonNode epi: array(dep.path("epigrafe"))){
              String epiName=text(epi,"nombre");
              for(JsonNode item: array(epi.path("item"))) items.add(toItem(item,secName,depName,epiName,date));
            }
          }
        }
      return items;
    }catch(IllegalArgumentException e){throw e;}
    catch(Exception e){throw new IllegalArgumentException("No se pudo parsear el sumario BOE: "+e.getMessage(),e);}
  }
  private BoeItem toItem(JsonNode n,String section,String department,String epigraph,LocalDate date){
    return new BoeItem(text(n,"identificador"),text(n,"titulo"),section,department,epigraph,date,
      text(n,"url_html"),urlText(n.path("url_pdf")),text(n,"url_xml"));
  }
  private String urlText(JsonNode n){
    if(n.isMissingNode()||n.isNull()) return null;
    return n.isObject()?text(n,"texto"):n.asText(null);
  }
  private String text(JsonNode n,String field){
    JsonNode v=n.path(field);
    return v.isMissingNode()||v.isNull()?null:v.asText();
  }
  private List<JsonNode> array(JsonNode n){
    if(n.isMissingNode()||n.isNull()) return List.of();
    if(n.isArray()){List<JsonNode> l=new ArrayList<>();n.forEach(l::add);return l;}
    return List.of(n);
  }
}
