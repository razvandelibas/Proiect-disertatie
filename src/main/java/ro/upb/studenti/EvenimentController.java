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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class EvenimentController {

    private static final List<String> ZILE = List.of("luni", "marti", "miercuri", "joi", "vineri");

    private final UserRepository userRepository;
    private final EvenimentRepository evenimentRepository;
    private final NivelPrioritateRepository nivelRepository;
    private final SchedulingService schedulingService;
    private final PdfService pdfService;

    public EvenimentController(UserRepository userRepository, EvenimentRepository evenimentRepository,
                               NivelPrioritateRepository nivelRepository, SchedulingService schedulingService,
                               PdfService pdfService) {
        this.userRepository = userRepository;
        this.evenimentRepository = evenimentRepository;
        this.nivelRepository = nivelRepository;
        this.schedulingService = schedulingService;
        this.pdfService = pdfService;
    }

    @GetMapping("/programare")
    public String formProgramare(Model model) {
        model.addAttribute("nivele", nivelRepository.findAllByOrderByValoareAsc());
        model.addAttribute("zile", ZILE);
        model.addAttribute("saptamanaCurenta", saptamanaCurenta());
        return "programare";
    }

    @PostMapping("/programare")
    public String programeaza(@RequestParam String denumire, @RequestParam String tip, @RequestParam String ziua,
                              @RequestParam int saptamana, @RequestParam int numarParticipanti,
                              @RequestParam int durata, @RequestParam Long nivelId,
                              @RequestParam(defaultValue = "1") int repeta, HttpSession session,
                              RedirectAttributes redirect) {
        User owner = current(session);
        NivelPrioritate nivel = nivelRepository.findById(nivelId).orElse(null);
        int reusite = 0;
        List<String> erori = new ArrayList<>();
        for (int s = saptamana; s < saptamana + repeta; s++) {
            try {
                schedulingService.programeaza(owner, denumire, tip, ziua, s, numarParticipanti, durata, nivel);
                reusite++;
            } catch (IllegalStateException e) {
                erori.add("Saptamana " + s + ": " + e.getMessage());
            }
        }
        if (reusite > 0) {
            redirect.addFlashAttribute("mesaj", "Evenimentul a fost planificat pentru " + reusite + " saptamana(i).");
        }
        if (!erori.isEmpty()) {
            redirect.addFlashAttribute("eroare", String.join(" ", erori));
        }
        redirect.addAttribute("saptamana", saptamana);
        return "redirect:/orar";
    }

    @GetMapping("/orar")
    public String orar(@RequestParam(required = false) Integer saptamana, Model model) {
        int sapt = saptamana == null ? saptamanaCurenta() : saptamana;
        List<Eveniment> evenimente = evenimentRepository.findBySaptamanaAndAnulatFalse(sapt);

        Map<String, Map<Integer, Eveniment>> orar = new HashMap<>();
        for (String zi : ZILE) {
            orar.put(zi, new HashMap<>());
        }
        for (Eveniment e : evenimente) {
            Map<Integer, Eveniment> ziua = orar.get(e.getZiua());
            if (ziua != null) {
                for (int h = e.getOraInceput(); h < e.getOraSfarsit(); h++) {
                    ziua.put(h, e);
                }
            }
        }

        List<Integer> ore = new ArrayList<>();
        for (int h = 8; h < 22; h++) {
            ore.add(h);
        }
        model.addAttribute("zile", ZILE);
        model.addAttribute("ore", ore);
        model.addAttribute("orar", orar);
        model.addAttribute("saptamana", sapt);
        model.addAttribute("saptamanaInainte", sapt - 1);
        model.addAttribute("saptamanaDupa", sapt + 1);
        return "orar";
    }

    @GetMapping("/orar/pdf")
    public ResponseEntity<byte[]> orarPdf(@RequestParam(required = false) Integer saptamana) {
        int sapt = saptamana == null ? saptamanaCurenta() : saptamana;
        List<Eveniment> evenimente = evenimentRepository.findBySaptamanaAndAnulatFalse(sapt);
        evenimente.sort(Comparator.comparingInt((Eveniment e) -> ZILE.indexOf(e.getZiua()))
                .thenComparingInt(Eveniment::getOraInceput));
        byte[] pdf = pdfService.orarPdf(sapt, evenimente);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "orar-saptamana-" + sapt + ".pdf");
        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }

    @GetMapping("/evenimente")
    public String evenimente(HttpSession session, Model model) {
        model.addAttribute("evenimente", evenimentRepository.findByOwnerAndAnulatFalse(current(session)));
        return "evenimente";
    }

    @PostMapping("/evenimente/{id}/anulare")
    public String anuleaza(@PathVariable Long id, HttpSession session) {
        User owner = current(session);
        Eveniment ev = evenimentRepository.findById(id).orElse(null);
        if (ev != null && ev.getOwner().getId().equals(owner.getId())) {
            ev.setAnulat(true);
            evenimentRepository.save(ev);
        }
        return "redirect:/evenimente";
    }

    private User current(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        return userRepository.findById(userId).orElse(null);
    }

    private int saptamanaCurenta() {
        return LocalDate.now().get(WeekFields.ISO.weekOfWeekBasedYear());
    }
}
