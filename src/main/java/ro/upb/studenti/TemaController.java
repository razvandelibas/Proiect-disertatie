package ro.upb.studenti;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class TemaController {

    private final TemaRepository temaRepository;
    private final PredareRepository predareRepository;
    private final CursRepository cursRepository;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;

    public TemaController(TemaRepository temaRepository, PredareRepository predareRepository,
                          CursRepository cursRepository, UserRepository userRepository,
                          StudentRepository studentRepository) {
        this.temaRepository = temaRepository;
        this.predareRepository = predareRepository;
        this.cursRepository = cursRepository;
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
    }

    private Student currentStudent(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        User user = userRepository.findById(userId).orElse(null);
        return user == null ? null : studentRepository.findByUser(user);
    }

    @GetMapping("/profesor/cursuri/{id}/teme")
    public String temeProfesor(@PathVariable Long id, Model model) {
        Curs curs = cursRepository.findById(id).orElse(null);
        model.addAttribute("curs", curs);
        model.addAttribute("teme", curs == null ? List.of() : temaRepository.findByCurs(curs));
        return "profesor/teme";
    }

    @PostMapping("/profesor/cursuri/{id}/teme")
    public String creeaza(@PathVariable Long id, @RequestParam String titlu,
                          @RequestParam(required = false) String descriere, @RequestParam String termen) {
        Curs curs = cursRepository.findById(id).orElse(null);
        if (curs != null) {
            Tema t = new Tema();
            t.setCurs(curs);
            t.setTitlu(titlu);
            t.setDescriere(descriere);
            t.setTermen(LocalDate.parse(termen));
            temaRepository.save(t);
        }
        return "redirect:/profesor/cursuri/" + id + "/teme";
    }

    @PostMapping("/profesor/teme/{tid}/stergere")
    public String stergeTema(@PathVariable Long tid, @RequestParam Long cursId) {
        Tema t = temaRepository.findById(tid).orElse(null);
        if (t != null) {
            for (Predare p : predareRepository.findByTema(t)) {
                predareRepository.delete(p);
            }
            temaRepository.delete(t);
        }
        return "redirect:/profesor/cursuri/" + cursId + "/teme";
    }

    @GetMapping("/profesor/teme/{tid}/predari")
    public String predari(@PathVariable Long tid, Model model) {
        Tema t = temaRepository.findById(tid).orElse(null);
        model.addAttribute("tema", t);
        model.addAttribute("predari", t == null ? List.of() : predareRepository.findByTema(t));
        return "profesor/tema-predari";
    }

    @PostMapping("/profesor/predari/{pid}/nota")
    public String puneNota(@PathVariable Long pid, @RequestParam Double nota, @RequestParam Long temaId) {
        Predare p = predareRepository.findById(pid).orElse(null);
        if (p != null) {
            p.setNota(nota);
            predareRepository.save(p);
        }
        return "redirect:/profesor/teme/" + temaId + "/predari";
    }

    @GetMapping("/student/cursuri/{id}/teme")
    public String temeStudent(@PathVariable Long id, HttpSession session, Model model) {
        Curs curs = cursRepository.findById(id).orElse(null);
        Student student = currentStudent(session);
        List<Tema> teme = curs == null ? List.of() : temaRepository.findByCurs(curs);
        Map<Long, Predare> predariMap = new HashMap<>();
        if (student != null) {
            for (Tema t : teme) {
                Predare p = predareRepository.findByTemaAndStudent(t, student);
                if (p != null) {
                    predariMap.put(t.getId(), p);
                }
            }
        }
        model.addAttribute("curs", curs);
        model.addAttribute("teme", teme);
        model.addAttribute("predari", predariMap);
        return "student/teme";
    }

    @GetMapping("/student/teme/{tid}")
    public String temaDetaliu(@PathVariable Long tid, HttpSession session, Model model) {
        Tema t = temaRepository.findById(tid).orElse(null);
        Student student = currentStudent(session);
        Predare predare = (t != null && student != null) ? predareRepository.findByTemaAndStudent(t, student) : null;
        model.addAttribute("tema", t);
        model.addAttribute("predare", predare);
        return "student/tema-detaliu";
    }

    @PostMapping("/student/teme/{tid}/predare")
    public String preda(@PathVariable Long tid, @RequestParam("fisier") MultipartFile fisier,
                        HttpSession session) throws Exception {
        Tema t = temaRepository.findById(tid).orElse(null);
        Student student = currentStudent(session);
        if (t != null && student != null && fisier != null && !fisier.isEmpty()) {
            Predare existent = predareRepository.findByTemaAndStudent(t, student);
            Predare p = existent != null ? existent : new Predare();
            p.setTema(t);
            p.setStudent(student);
            p.setDenumireFisier(fisier.getOriginalFilename());
            p.setTipMime(fisier.getContentType());
            p.setContinut(fisier.getBytes());
            p.setDataPredare(LocalDateTime.now());
            predareRepository.save(p);
        }
        return "redirect:/student/teme/" + tid;
    }

    @GetMapping("/predari/{pid}/descarca")
    public ResponseEntity<byte[]> descarca(@PathVariable Long pid) {
        Predare p = predareRepository.findById(pid).orElse(null);
        if (p == null) {
            return ResponseEntity.notFound().build();
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(p.getTipMime() != null ? MediaType.parseMediaType(p.getTipMime()) : MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", p.getDenumireFisier());
        return new ResponseEntity<>(p.getContinut(), headers, HttpStatus.OK);
    }
}
