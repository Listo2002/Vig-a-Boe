package es.javierescudero.vigiaboe.service;
import java.time.LocalDate;
public record BoeItem(String boeId,String title,String section,String department,String epigraph,
    LocalDate publishedDate,String urlHtml,String urlPdf,String urlXml){
  public String snapshot(){
    return String.join("\n",
      "Título: "+nz(title),"Sección: "+nz(section),"Departamento: "+nz(department),
      "Epígrafe: "+nz(epigraph),
      "HTML: "+nz(urlHtml),"PDF: "+nz(urlPdf),"XML: "+nz(urlXml));
  }
  private static String nz(String s){return s==null?"":s;}
}
