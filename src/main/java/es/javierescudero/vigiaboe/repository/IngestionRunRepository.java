package es.javierescudero.vigiaboe.repository;
import es.javierescudero.vigiaboe.model.IngestionRun;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface IngestionRunRepository extends JpaRepository<IngestionRun,Long>{
  List<IngestionRun> findTop20ByOrderByStartedAtDesc();
}
