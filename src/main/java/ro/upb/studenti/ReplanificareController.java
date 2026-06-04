package ro.upb.studenti;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
public class ReplanificareController {

    private final UserRepository userRepository;
    private final EvenimentRepository evenimentRepository;
    private final SchedulingService schedulingService;

    public ReplanificareController(UserRepository userRepository, EvenimentRepository evenimentRepository,
                                   SchedulingService schedulingService) {
        this.userRepository = userRepository;
        this.evenimentRepository = evenimentRepository;
        this.schedulingService = schedulingService;
    }

    @GetMapping("/replanificare")
    public String lista(HttpSession session, Model model) {
        User user = current(session);
        List<Sugestie> sugestii = new ArrayList<>();
        for (Eveniment anulat : evenimentRepository.findByOwnerAndAnulatTrue(user)) {
            sugestii.add(schedulingService.sugestie(anulat));
        }
        model.addAttribute("sugestii", sugestii);
        return "replanificare";
    }

    @PostMapping("/replanificare/{id}/accepta")
    public String accepta(@PathVariable Long id, HttpSession session, RedirectAttributes redirect) {
        User user = current(session);
        Eveniment ev = evenimentRepository.findById(id).orElse(null);
        if (ev != null && ev.getOwner().getId().equals(user.getId()) && ev.isAnulat()) {
            try {
                schedulingService.accepta(ev);
                redirect.addFlashAttribute("mesaj", "Evenimentul a fost replanificat.");
            } catch (IllegalStateException e) {
                redirect.addFlashAttribute("eroare", e.getMessage());
            }
        }
        return "redirect:/replanificare";
    }

    @PostMapping("/replanificare/{id}/refuza")
    public String refuza(@PathVariable Long id, HttpSession session) {
        User user = current(session);
        Eveniment ev = evenimentRepository.findById(id).orElse(null);
        if (ev != null && ev.getOwner().getId().equals(user.getId()) && ev.isAnulat()) {
            evenimentRepository.delete(ev);
        }
        return "redirect:/replanificare";
    }

    private User current(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        return userRepository.findById(userId).orElse(null);
    }
}
