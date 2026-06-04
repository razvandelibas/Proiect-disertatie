package ro.upb.studenti;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PrezentaRepository extends JpaRepository<Prezenta, Long> {

    List<Prezenta> findByStudent(Student student);

    List<Prezenta> findByCurs(Curs curs);
}
