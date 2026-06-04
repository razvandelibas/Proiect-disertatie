package ro.upb.studenti;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/evenimente")
public class AdminEvenimenteController {

    private final EvenimentRepository evenimentRepository;
    private final MailService mailService;

    public AdminEvenimenteController(EvenimentRepository evenimentRepository, MailService mailService) {
        this.evenimentRepository = evenimentRepository;
        this.mailService = mailService;
    }

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("evenimente", evenimentRepository.findByAnulatFalse());
        return "admin-evenimente-lista";
    }

    @GetMapping("/{id}/anulare")
    public String formAnulare(@PathVariable Long id, Model model) {
        model.addAttribute("eveniment", evenimentRepository.findById(id).orElse(null));
        return "admin-evenimente-anulare";
    }

    @PostMapping("/{id}/anulare")
    public String anuleaza(@PathVariable Long id, @RequestParam String motiv) {
        Eveniment ev = evenimentRepository.findById(id).orElse(null);
        if (ev != null && !ev.isAnulat()) {
            ev.setAnulat(true);
            ev.setMotivAnulare(motiv);
            evenimentRepository.save(ev);
            mailService.trimiteAnulareDeAdmin(ev.getOwner(), ev, motiv);
        }
        return "redirect:/admin/evenimente";
    }
}
