package ro.upb.studenti;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnuntRepository extends JpaRepository<Anunt, Long> {

    List<Anunt> findByCursOrderByDataDesc(Curs curs);
}
