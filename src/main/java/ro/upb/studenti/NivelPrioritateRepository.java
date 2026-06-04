package ro.upb.studenti;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NivelPrioritateRepository extends JpaRepository<NivelPrioritate, Long> {

    List<NivelPrioritate> findAllByOrderByValoareAsc();
}
