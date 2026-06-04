package ro.upb.studenti;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PredareRepository extends JpaRepository<Predare, Long> {

    List<Predare> findByTema(Tema tema);

    Predare findByTemaAndStudent(Tema tema, Student student);
}
