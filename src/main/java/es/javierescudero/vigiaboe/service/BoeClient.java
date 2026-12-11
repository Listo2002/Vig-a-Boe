package es.javierescudero.vigiaboe.service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
@Component
public class BoeClient {
  private final RestClient client;
  public BoeClient(@Value("${vigia.boe.base-url}") String baseUrl){
    this.client=RestClient.builder().baseUrl(baseUrl).build();
  }
  public String fetchSummaryJson(LocalDate date){
    String fecha=date.format(DateTimeFormatter.BASIC_ISO_DATE);
    String body=client.get().uri("/boe/sumario/{fecha}",fecha)
      .accept(MediaType.APPLICATION_JSON).retrieve().body(String.class);
    if(body==null||body.isBlank()) throw new IllegalStateException("BOE devolvió respuesta vacía para "+fecha);
    return body;
  }
}
