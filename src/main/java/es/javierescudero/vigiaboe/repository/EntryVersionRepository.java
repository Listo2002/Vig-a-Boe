package es.javierescudero.vigiaboe.repository;
import es.javierescudero.vigiaboe.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface EntryVersionRepository extends JpaRepository<EntryVersion,Long>{
  List<EntryVersion> findByEntryOrderByVersionNumberAsc(BoeEntry entry);
  Optional<EntryVersion> findByEntryAndVersionNumber(BoeEntry entry,int versionNumber);
}
