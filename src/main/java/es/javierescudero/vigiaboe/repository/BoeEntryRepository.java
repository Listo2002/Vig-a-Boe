package es.javierescudero.vigiaboe.repository;
import es.javierescudero.vigiaboe.model.BoeEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface BoeEntryRepository extends JpaRepository<BoeEntry,Long>{
  Optional<BoeEntry> findByBoeId(String boeId);
  List<BoeEntry> findTop50ByOrderByLastSeenAtDesc();
  boolean existsByDemoTrue();
}
