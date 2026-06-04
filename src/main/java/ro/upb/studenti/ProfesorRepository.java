package ro.upb.studenti;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfesorRepository extends JpaRepository<Profesor, Long> {

    Profesor findByUser(User user);
}
