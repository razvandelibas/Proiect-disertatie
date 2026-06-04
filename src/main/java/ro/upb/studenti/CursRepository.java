package ro.upb.studenti;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CursRepository extends JpaRepository<Curs, Long> {

    List<Curs> findByProfesor(Profesor profesor);
}
