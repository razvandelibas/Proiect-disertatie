package ro.upb.studenti;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaterialRepository extends JpaRepository<Material, Long> {

    List<Material> findByCursOrderByDataIncarcareDesc(Curs curs);
}
