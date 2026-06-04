package ro.upb.studenti;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InscriereRepository extends JpaRepository<Inscriere, Long> {

    List<Inscriere> findByStudent(Student student);

    List<Inscriere> findByCurs(Curs curs);

    Inscriere findByStudentAndCurs(Student student, Curs curs);
}
