package ro.upb.studenti;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/admin/statistici")
public class AdminStatisticiController {

    private final SalaRepository salaRepository;
    private final EvenimentRepository evenimentRepository;

    public AdminStatisticiController(SalaRepository salaRepository, EvenimentRepository evenimentRepository) {
        this.salaRepository = salaRepository;
        this.evenimentRepository = evenimentRepository;
    }

    @GetMapping
    public String statistici(@RequestParam(required = false) Integer saptamana, Model model) {
        int sapt = saptamana == null ? LocalDate.now().get(WeekFields.ISO.weekOfWeekBasedYear()) : saptamana;
        int totalOre = 5 * (22 - 8);
        List<Eveniment> evenimente = evenimentRepository.findBySaptamanaAndAnulatFalse(sapt);

        List<StatSala> statistici = new ArrayList<>();
        for (Sala sala : salaRepository.findAll()) {
            int ocupate = 0;
            for (Eveniment e : evenimente) {
                if (e.getSala() != null && e.getSala().getId().equals(sala.getId())) {
                    ocupate += e.getOraSfarsit() - e.getOraInceput();
                }
            }
            int procent = totalOre == 0 ? 0 : ocupate * 100 / totalOre;
            statistici.add(new StatSala(sala.getDenumire(), ocupate, totalOre - ocupate, procent));
        }
        model.addAttribute("statistici", statistici);
        model.addAttribute("saptamana", sapt);
        model.addAttribute("totalOre", totalOre);
        return "statistici";
    }
}
