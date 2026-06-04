package ro.upb.studenti;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
@RequestMapping("/profesor")
public class ProfesorController {

    private final UserRepository userRepository;
    private final ProfesorRepository profesorRepository;
    private final StudentRepository studentRepository;
    private final CursRepository cursRepository;
    private final InscriereRepository inscriereRepository;
    private final NotaRepository notaRepository;
    private final PrezentaRepository prezentaRepository;

    public ProfesorController(UserRepository userRepository, ProfesorRepository profesorRepository,
                              StudentRepository studentRepository, CursRepository cursRepository,
                              InscriereRepository inscriereRepository, NotaRepository notaRepository,
                              PrezentaRepository prezentaRepository) {
        this.userRepository = userRepository;
        this.profesorRepository = profesorRepository;
        this.studentRepository = studentRepository;
        this.cursRepository = cursRepository;
        this.inscriereRepository = inscriereRepository;
        this.notaRepository = notaRepository;
        this.prezentaRepository = prezentaRepository;
    }

    private Profesor current(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        User user = userRepository.findById(userId).orElse(null);
        return user == null ? null : profesorRepository.findByUser(user);
    }

    @GetMapping("/cursuri")
    public String cursuri(HttpSession session, Model model) {
        Profesor profesor = current(session);
        if (profesor == null) {
            return "redirect:/profesor";
        }
        model.addAttribute("cursuri", cursRepository.findByProfesor(profesor));
        return "profesor/cursuri";
    }

    @GetMapping("/cursuri/{id}")
    public String cursDetaliu(@PathVariable Long id, Model model) {
        model.addAttribute("curs", cursRepository.findById(id).orElse(null));
        return "profesor/curs-detaliu";
    }

    @GetMapping("/cursuri/{id}/descriere")
    public String formDescriere(@PathVariable Long id, Model model) {
        model.addAttribute("curs", cursRepository.findById(id).orElse(null));
        return "profesor/curs-descriere";
    }

    @PostMapping("/cursuri/{id}/descriere")
    public String salveazaDescriere(@PathVariable Long id, @RequestParam(required = false) String descriere,
                                    HttpSession session) {
        Curs curs = cursRepository.findById(id).orElse(null);
        Profesor profesor = current(session);
        if (curs != null && profesor != null && curs.getProfesor() != null
                && curs.getProfesor().getId().equals(profesor.getId())) {
            curs.setDescriere(descriere);
            cursRepository.save(curs);
        }
        return "redirect:/profesor/cursuri/" + id;
    }

    @GetMapping("/cursuri/{id}/studenti")
    public String studenti(@PathVariable Long id, Model model) {
        Curs curs = cursRepository.findById(id).orElse(null);
        model.addAttribute("curs", curs);
        model.addAttribute("inscrieri", inscriereRepository.findByCurs(curs));
        return "profesor/studenti";
    }

    @GetMapping("/cursuri/{id}/note")
    public String note(@PathVariable Long id, Model model) {
        Curs curs = cursRepository.findById(id).orElse(null);
        model.addAttribute("curs", curs);
        model.addAttribute("inscrieri", inscriereRepository.findByCurs(curs));
        model.addAttribute("note", notaRepository.findByCurs(curs));
        return "profesor/note";
    }

    @PostMapping("/cursuri/{id}/note")
    public String adaugaNota(@PathVariable Long id, @RequestParam Long studentId,
                             @RequestParam double valoare, @RequestParam String data) {
        Curs curs = cursRepository.findById(id).orElse(null);
        Student student = studentRepository.findById(studentId).orElse(null);
        if (curs != null && student != null) {
            Nota nota = new Nota();
            nota.setCurs(curs);
            nota.setStudent(student);
            nota.setValoare(valoare);
            nota.setData(LocalDate.parse(data));
            notaRepository.save(nota);
        }
        return "redirect:/profesor/cursuri/" + id + "/note";
    }

    @PostMapping("/note/{notaId}/stergere")
    public String stergeNota(@PathVariable Long notaId, @RequestParam Long cursId) {
        notaRepository.deleteById(notaId);
        return "redirect:/profesor/cursuri/" + cursId + "/note";
    }

    @GetMapping("/cursuri/{id}/prezenta")
    public String prezenta(@PathVariable Long id, Model model) {
        Curs curs = cursRepository.findById(id).orElse(null);
        model.addAttribute("curs", curs);
        model.addAttribute("inscrieri", inscriereRepository.findByCurs(curs));
        model.addAttribute("prezente", prezentaRepository.findByCurs(curs));
        return "profesor/prezenta";
    }

    @PostMapping("/cursuri/{id}/prezenta")
    public String adaugaPrezenta(@PathVariable Long id, @RequestParam Long studentId,
                                 @RequestParam String data, @RequestParam(required = false) Boolean prezent) {
        Curs curs = cursRepository.findById(id).orElse(null);
        Student student = studentRepository.findById(studentId).orElse(null);
        if (curs != null && student != null) {
            Prezenta prezenta = new Prezenta();
            prezenta.setCurs(curs);
            prezenta.setStudent(student);
            prezenta.setData(LocalDate.parse(data));
            prezenta.setPrezent(prezent != null && prezent);
            prezentaRepository.save(prezenta);
        }
        return "redirect:/profesor/cursuri/" + id + "/prezenta";
    }

    @PostMapping("/prezenta/{prezentaId}/stergere")
    public String stergePrezenta(@PathVariable Long prezentaId, @RequestParam Long cursId) {
        prezentaRepository.deleteById(prezentaId);
        return "redirect:/profesor/cursuri/" + cursId + "/prezenta";
    }
}
