package es.javierescudero.vigiaboe.repository;
import es.javierescudero.vigiaboe.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface AlertRepository extends JpaRepository<Alert,Long>{
  List<Alert> findTop100ByOrderByCreatedAtDesc();
  long countByReadFalse();
  boolean existsByWatchAndEntryAndEntryVersion(Watch w,BoeEntry e,int v);
}
