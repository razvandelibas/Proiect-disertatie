package ro.upb.studenti;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/sali")
public class AdminSalaController {

    private final SalaRepository salaRepository;

    public AdminSalaController(SalaRepository salaRepository) {
        this.salaRepository = salaRepository;
    }

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("sali", salaRepository.findAll());
        return "sali/lista";
    }

    @GetMapping("/nou")
    public String formNou(Model model) {
        Sala sala = new Sala();
        sala.setActiv(true);
        model.addAttribute("sala", sala);
        return "sali/form";
    }

    @GetMapping("/{id}/editare")
    public String formEditare(@PathVariable Long id, Model model) {
        model.addAttribute("sala", salaRepository.findById(id).orElse(null));
        return "sali/form";
    }

    @PostMapping
    public String salveaza(@RequestParam(required = false) Long id, @RequestParam String denumire,
                           @RequestParam int capacitate, @RequestParam String tip,
                           @RequestParam(required = false) Boolean activ) {
        Sala sala = id == null ? new Sala() : salaRepository.findById(id).orElse(new Sala());
        sala.setDenumire(denumire);
        sala.setCapacitate(capacitate);
        sala.setTip(tip);
        sala.setActiv(activ != null);
        salaRepository.save(sala);
        return "redirect:/admin/sali";
    }

    @PostMapping("/{id}/stergere")
    public String sterge(@PathVariable Long id) {
        salaRepository.deleteById(id);
        return "redirect:/admin/sali";
    }
}
