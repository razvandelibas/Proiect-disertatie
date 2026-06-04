package ro.upb.studenti;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final CursRepository cursRepository;
    private final InscriereRepository inscriereRepository;
    private final NotaRepository notaRepository;
    private final PrezentaRepository prezentaRepository;

    public StudentController(UserRepository userRepository, StudentRepository studentRepository,
                             CursRepository cursRepository, InscriereRepository inscriereRepository,
                             NotaRepository notaRepository, PrezentaRepository prezentaRepository) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.cursRepository = cursRepository;
        this.inscriereRepository = inscriereRepository;
        this.notaRepository = notaRepository;
        this.prezentaRepository = prezentaRepository;
    }

    private Student current(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        User user = userRepository.findById(userId).orElse(null);
        return user == null ? null : studentRepository.findByUser(user);
    }

    @GetMapping("/cursuri")
    public String cursuri(HttpSession session, Model model) {
        Student student = current(session);
        if (student == null) {
            return "redirect:/student";
        }
        List<Long> inscrisLa = new ArrayList<>();
        for (Inscriere i : inscriereRepository.findByStudent(student)) {
            inscrisLa.add(i.getCurs().getId());
        }
        model.addAttribute("cursuri", cursRepository.findAll());
        model.addAttribute("inscrisLa", inscrisLa);
        return "student/cursuri";
    }

    @GetMapping("/cursuri/{id}")
    public String cursDetaliu(@PathVariable Long id, HttpSession session, Model model) {
        Student student = current(session);
        if (student == null) {
            return "redirect:/student";
        }
        Curs curs = cursRepository.findById(id).orElse(null);
        if (curs == null) {
            return "redirect:/student/cursuri";
        }
        model.addAttribute("curs", curs);
        model.addAttribute("inscris", inscriereRepository.findByStudentAndCurs(student, curs) != null);
        return "student/curs-detaliu";
    }

    @PostMapping("/cursuri/{cursId}/inscriere")
    public String inscriere(@PathVariable Long cursId, HttpSession session) {
        Student student = current(session);
        Curs curs = cursRepository.findById(cursId).orElse(null);
        if (student != null && curs != null && inscriereRepository.findByStudentAndCurs(student, curs) == null) {
            Inscriere inscriere = new Inscriere();
            inscriere.setStudent(student);
            inscriere.setCurs(curs);
            inscriereRepository.save(inscriere);
        }
        return "redirect:/student/cursuri";
    }

    @PostMapping("/cursuri/{cursId}/retragere")
    public String retragere(@PathVariable Long cursId, HttpSession session) {
        Student student = current(session);
        Curs curs = cursRepository.findById(cursId).orElse(null);
        if (student != null && curs != null) {
            Inscriere inscriere = inscriereRepository.findByStudentAndCurs(student, curs);
            if (inscriere != null) {
                inscriereRepository.delete(inscriere);
            }
        }
        return "redirect:/student/cursuri";
    }

    @GetMapping("/note")
    public String note(HttpSession session, Model model) {
        Student student = current(session);
        if (student == null) {
            return "redirect:/student";
        }
        model.addAttribute("note", notaRepository.findByStudent(student));
        return "student/note";
    }

    @GetMapping("/prezenta")
    public String prezenta(HttpSession session, Model model) {
        Student student = current(session);
        if (student == null) {
            return "redirect:/student";
        }
        model.addAttribute("prezente", prezentaRepository.findByStudent(student));
        return "student/prezenta";
    }
}
