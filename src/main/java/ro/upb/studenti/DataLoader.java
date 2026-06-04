package ro.upb.studenti;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final ProfesorRepository profesorRepository;
    private final CursRepository cursRepository;
    private final SalaRepository salaRepository;
    private final NivelPrioritateRepository nivelRepository;
    private final TwoFactorService twoFactorService;

    public DataLoader(UserRepository userRepository, StudentRepository studentRepository,
                      ProfesorRepository profesorRepository, CursRepository cursRepository,
                      SalaRepository salaRepository, NivelPrioritateRepository nivelRepository,
                      TwoFactorService twoFactorService) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.profesorRepository = profesorRepository;
        this.cursRepository = cursRepository;
        this.salaRepository = salaRepository;
        this.nivelRepository = nivelRepository;
        this.twoFactorService = twoFactorService;
    }

    @Override
    public void run(String... args) {
        if (userRepository.findByEmail("admin@upb.ro") == null) {
            creeazaUser("admin@upb.ro", "admin123", "Administrator", "ADMIN");
        }

        User profesorUser = userRepository.findByEmail("profesor@upb.ro");
        if (profesorUser == null) {
            profesorUser = creeazaUser("profesor@upb.ro", "profesor123", "Irina Badralexi", "PROFESOR");
        }
        Profesor profesor = profesorRepository.findByUser(profesorUser);
        if (profesor == null) {
            profesor = creeazaProfesor(profesorUser, "Informatica");
        }

        User studentUser = userRepository.findByEmail("student@upb.ro");
        if (studentUser == null) {
            studentUser = creeazaUser("student@upb.ro", "student123", "Razvan Delibas", "STUDENT");
        }
        if (studentRepository.findByUser(studentUser) == null) {
            Student student = new Student();
            student.setUser(studentUser);
            student.setGrupa("1234A");
            student.setAn(1);
            studentRepository.save(student);
        }

        for (User u : userRepository.findByRol("USER")) {
            u.setRol("PROFESOR");
            userRepository.save(u);
            if (profesorRepository.findByUser(u) == null) {
                creeazaProfesor(u, "Organizator");
            }
        }

        if (nivelRepository.count() == 0) {
            creeazaNivel("Normala", 1);
            creeazaNivel("Ridicata", 2);
            creeazaNivel("Urgenta", 3);
        }

        if (salaRepository.count() == 0) {
            creeazaSala("EC101", 30, "curs");
            creeazaSala("EC102", 28, "curs");
            creeazaSala("Amfiteatru A1", 150, "amfiteatru");
            creeazaSala("Lab1", 24, "laborator");
            creeazaSala("Lab2", 20, "laborator");
        }

        if (cursRepository.count() == 0) {
            creeazaCurs("Programare orientata pe obiecte", "POO", 6, 1, profesor);
            creeazaCurs("Baze de date", "BD", 5, 2, profesor);
        }
    }

    private User creeazaUser(String email, String parola, String nume, String rol) {
        User u = new User();
        u.setEmail(email);
        u.setParola(BCrypt.hashpw(parola, BCrypt.gensalt()));
        u.setNume(nume);
        u.setRol(rol);
        u.setSecret(twoFactorService.genereazaSecret());
        u.setTwoFactorActiv(false);
        return userRepository.save(u);
    }

    private Profesor creeazaProfesor(User user, String departament) {
        Profesor p = new Profesor();
        p.setUser(user);
        p.setDepartament(departament);
        return profesorRepository.save(p);
    }

    private void creeazaNivel(String denumire, int valoare) {
        NivelPrioritate n = new NivelPrioritate();
        n.setDenumire(denumire);
        n.setValoare(valoare);
        nivelRepository.save(n);
    }

    private void creeazaSala(String denumire, int capacitate, String tip) {
        Sala s = new Sala();
        s.setDenumire(denumire);
        s.setCapacitate(capacitate);
        s.setTip(tip);
        s.setActiv(true);
        salaRepository.save(s);
    }

    private void creeazaCurs(String nume, String cod, int credite, int semestru, Profesor profesor) {
        Curs c = new Curs();
        c.setNume(nume);
        c.setCod(cod);
        c.setCredite(credite);
        c.setSemestru(semestru);
        c.setProfesor(profesor);
        cursRepository.save(c);
    }
}
