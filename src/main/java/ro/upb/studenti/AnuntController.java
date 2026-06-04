package ro.upb.studenti;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;

@Controller
public class AnuntController {

    private final AnuntRepository anuntRepository;
    private final CursRepository cursRepository;

    public AnuntController(AnuntRepository anuntRepository, CursRepository cursRepository) {
        this.anuntRepository = anuntRepository;
        this.cursRepository = cursRepository;
    }

    @GetMapping("/profesor/cursuri/{id}/anunturi")
    public String anunturiProfesor(@PathVariable Long id, Model model) {
        Curs curs = cursRepository.findById(id).orElse(null);
        model.addAttribute("curs", curs);
        model.addAttribute("anunturi", curs == null ? java.util.List.of() : anuntRepository.findByCursOrderByDataDesc(curs));
        return "profesor/anunturi";
    }

    @PostMapping("/profesor/cursuri/{id}/anunturi")
    public String adauga(@PathVariable Long id, @RequestParam String titlu, @RequestParam String mesaj) {
        Curs curs = cursRepository.findById(id).orElse(null);
        if (curs != null) {
            Anunt a = new Anunt();
            a.setCurs(curs);
            a.setTitlu(titlu);
            a.setMesaj(mesaj);
            a.setData(LocalDateTime.now());
            anuntRepository.save(a);
        }
        return "redirect:/profesor/cursuri/" + id + "/anunturi";
    }

    @PostMapping("/profesor/anunturi/{aid}/stergere")
    public String sterge(@PathVariable Long aid, @RequestParam Long cursId) {
        anuntRepository.deleteById(aid);
        return "redirect:/profesor/cursuri/" + cursId + "/anunturi";
    }

    @GetMapping("/student/cursuri/{id}/anunturi")
    public String anunturiStudent(@PathVariable Long id, Model model) {
        Curs curs = cursRepository.findById(id).orElse(null);
        model.addAttribute("curs", curs);
        model.addAttribute("anunturi", curs == null ? java.util.List.of() : anuntRepository.findByCursOrderByDataDesc(curs));
        return "student/anunturi";
    }
}
