package ro.upb.studenti;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/prioritati")
public class AdminPrioritateController {

    private final NivelPrioritateRepository nivelRepository;

    public AdminPrioritateController(NivelPrioritateRepository nivelRepository) {
        this.nivelRepository = nivelRepository;
    }

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("nivele", nivelRepository.findAllByOrderByValoareAsc());
        return "nivele/lista";
    }

    @GetMapping("/nou")
    public String formNou(Model model) {
        model.addAttribute("nivel", new NivelPrioritate());
        return "nivele/form";
    }

    @GetMapping("/{id}/editare")
    public String formEditare(@PathVariable Long id, Model model) {
        model.addAttribute("nivel", nivelRepository.findById(id).orElse(null));
        return "nivele/form";
    }

    @PostMapping
    public String salveaza(@RequestParam(required = false) Long id, @RequestParam String denumire,
                           @RequestParam int valoare) {
        NivelPrioritate nivel = id == null ? new NivelPrioritate() : nivelRepository.findById(id).orElse(new NivelPrioritate());
        nivel.setDenumire(denumire);
        nivel.setValoare(valoare);
        nivelRepository.save(nivel);
        return "redirect:/admin/prioritati";
    }

    @PostMapping("/{id}/stergere")
    public String sterge(@PathVariable Long id) {
        nivelRepository.deleteById(id);
        return "redirect:/admin/prioritati";
    }
}
