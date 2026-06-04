package ro.upb.studenti;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EvenimentRepository extends JpaRepository<Eveniment, Long> {

    List<Eveniment> findBySaptamanaAndZiuaAndAnulatFalse(int saptamana, String ziua);

    List<Eveniment> findBySaptamanaAndAnulatFalse(int saptamana);

    List<Eveniment> findByOwnerAndAnulatFalse(User owner);

    List<Eveniment> findByOwnerAndAnulatTrue(User owner);

    List<Eveniment> findByOwner(User owner);

    List<Eveniment> findByAnulatFalse();
}
