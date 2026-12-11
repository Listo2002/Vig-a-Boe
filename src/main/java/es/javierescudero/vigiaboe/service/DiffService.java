package es.javierescudero.vigiaboe.service;
import org.springframework.stereotype.Service;
import java.util.*;
@Service
public class DiffService {
  public record DiffLine(String type,String text){}
  /** Line diff based on longest common subsequence; snapshots are short, so O(n*m) is fine. */
  public List<DiffLine> diff(String before,String after){
    List<String> a=lines(before), b=lines(after);
    int n=a.size(), m=b.size();
    int[][] dp=new int[n+1][m+1];
    for(int i=n-1;i>=0;i--) for(int j=m-1;j>=0;j--)
      dp[i][j]=a.get(i).equals(b.get(j))?dp[i+1][j+1]+1:Math.max(dp[i+1][j],dp[i][j+1]);
    List<DiffLine> out=new ArrayList<>(); int i=0,j=0;
    while(i<n&&j<m){
      if(a.get(i).equals(b.get(j))){out.add(new DiffLine("context",a.get(i)));i++;j++;}
      else if(dp[i+1][j]>=dp[i][j+1]){out.add(new DiffLine("removed",a.get(i)));i++;}
      else{out.add(new DiffLine("added",b.get(j)));j++;}
    }
    while(i<n) out.add(new DiffLine("removed",a.get(i++)));
    while(j<m) out.add(new DiffLine("added",b.get(j++)));
    return out;
  }
  public String summarize(String before,String after){
    List<DiffLine> d=diff(before,after);
    long added=d.stream().filter(l->l.type().equals("added")).count();
    long removed=d.stream().filter(l->l.type().equals("removed")).count();
    return "+"+added+" líneas / -"+removed+" líneas";
  }
  private List<String> lines(String s){return s==null||s.isBlank()?List.of():Arrays.asList(s.split("\n"));}
}
