package ro.upb.studenti;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/cursuri")
public class AdminCursController {

    private final CursRepository cursRepository;
    private final ProfesorRepository profesorRepository;

    public AdminCursController(CursRepository cursRepository, ProfesorRepository profesorRepository) {
        this.cursRepository = cursRepository;
        this.profesorRepository = profesorRepository;
    }

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("cursuri", cursRepository.findAll());
        return "cursuri/lista";
    }

    @GetMapping("/nou")
    public String formNou(Model model) {
        model.addAttribute("curs", new Curs());
        model.addAttribute("profesori", profesorRepository.findAll());
        return "cursuri/form";
    }

    @GetMapping("/{id}/editare")
    public String formEditare(@PathVariable Long id, Model model) {
        model.addAttribute("curs", cursRepository.findById(id).orElse(null));
        model.addAttribute("profesori", profesorRepository.findAll());
        return "cursuri/form";
    }

    @PostMapping
    public String salveaza(@RequestParam(required = false) Long id, @RequestParam String nume,
                           @RequestParam String cod, @RequestParam int credite, @RequestParam int semestru,
                           @RequestParam(required = false) String descriere,
                           @RequestParam(required = false) Long profesorId) {
        Curs curs = id == null ? new Curs() : cursRepository.findById(id).orElse(new Curs());
        curs.setNume(nume);
        curs.setCod(cod);
        curs.setCredite(credite);
        curs.setSemestru(semestru);
        curs.setDescriere(descriere);
        if (profesorId != null) {
            curs.setProfesor(profesorRepository.findById(profesorId).orElse(null));
        } else {
            curs.setProfesor(null);
        }
        cursRepository.save(curs);
        return "redirect:/admin/cursuri";
    }

    @PostMapping("/{id}/stergere")
    public String sterge(@PathVariable Long id) {
        cursRepository.deleteById(id);
        return "redirect:/admin/cursuri";
    }
}
