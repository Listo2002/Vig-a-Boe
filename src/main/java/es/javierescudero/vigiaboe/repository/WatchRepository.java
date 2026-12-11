package es.javierescudero.vigiaboe.repository;
import es.javierescudero.vigiaboe.model.Watch;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface WatchRepository extends JpaRepository<Watch,Long>{
  Optional<Watch> findByNormalizedTerm(String normalizedTerm);
  List<Watch> findByActiveTrueOrderByTermAsc();
}
