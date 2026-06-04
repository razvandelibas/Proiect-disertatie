package ro.upb.studenti;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/profesori")
public class AdminProfesorController {

    private final ProfesorRepository profesorRepository;
    private final UserRepository userRepository;
    private final CursRepository cursRepository;
    private final EvenimentRepository evenimentRepository;
    private final TwoFactorService twoFactorService;

    public AdminProfesorController(ProfesorRepository profesorRepository, UserRepository userRepository,
                                   CursRepository cursRepository, EvenimentRepository evenimentRepository,
                                   TwoFactorService twoFactorService) {
        this.profesorRepository = profesorRepository;
        this.userRepository = userRepository;
        this.cursRepository = cursRepository;
        this.evenimentRepository = evenimentRepository;
        this.twoFactorService = twoFactorService;
    }

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("profesori", profesorRepository.findAll());
        return "profesori/lista";
    }

    @GetMapping("/nou")
    public String formNou(Model model) {
        Profesor profesor = new Profesor();
        profesor.setUser(new User());
        model.addAttribute("profesor", profesor);
        return "profesori/form";
    }

    @GetMapping("/{id}/editare")
    public String formEditare(@PathVariable Long id, Model model) {
        model.addAttribute("profesor", profesorRepository.findById(id).orElse(null));
        return "profesori/form";
    }

    @PostMapping
    public String salveaza(@RequestParam(required = false) Long id, @RequestParam(required = false) String email,
                           @RequestParam String nume, @RequestParam(required = false) String parola,
                           @RequestParam String departament) {
        if (id == null) {
            User user = new User();
            user.setEmail(email);
            user.setNume(nume);
            user.setParola(BCrypt.hashpw(parola, BCrypt.gensalt()));
            user.setRol("PROFESOR");
            user.setSecret(twoFactorService.genereazaSecret());
            user.setTwoFactorActiv(false);
            userRepository.save(user);

            Profesor profesor = new Profesor();
            profesor.setUser(user);
            profesor.setDepartament(departament);
            profesorRepository.save(profesor);
        } else {
            Profesor profesor = profesorRepository.findById(id).orElse(null);
            if (profesor != null) {
                profesor.getUser().setNume(nume);
                profesor.setDepartament(departament);
                userRepository.save(profesor.getUser());
                profesorRepository.save(profesor);
            }
        }
        return "redirect:/admin/profesori";
    }

    @PostMapping("/{id}/stergere")
    public String sterge(@PathVariable Long id) {
        Profesor profesor = profesorRepository.findById(id).orElse(null);
        if (profesor != null) {
            User user = profesor.getUser();

            for (Curs curs : cursRepository.findByProfesor(profesor)) {
                curs.setProfesor(null);
                cursRepository.save(curs);
            }

            if (user != null) {
                for (Eveniment ev : evenimentRepository.findByOwner(user)) {
                    evenimentRepository.delete(ev);
                }
            }

            profesorRepository.delete(profesor);
            if (user != null) {
                userRepository.delete(user);
            }
        }
        return "redirect:/admin/profesori";
    }
}
