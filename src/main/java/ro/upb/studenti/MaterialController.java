package ro.upb.studenti;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@Controller
public class MaterialController {

    private final MaterialRepository materialRepository;
    private final CursRepository cursRepository;

    public MaterialController(MaterialRepository materialRepository, CursRepository cursRepository) {
        this.materialRepository = materialRepository;
        this.cursRepository = cursRepository;
    }

    @GetMapping("/profesor/cursuri/{id}/materiale")
    public String materialeProfesor(@PathVariable Long id, Model model) {
        Curs curs = cursRepository.findById(id).orElse(null);
        model.addAttribute("curs", curs);
        model.addAttribute("materiale", curs == null ? java.util.List.of() : materialRepository.findByCursOrderByDataIncarcareDesc(curs));
        return "profesor/materiale";
    }

    @PostMapping("/profesor/cursuri/{id}/materiale")
    public String incarca(@PathVariable Long id, @RequestParam("fisier") MultipartFile fisier) throws Exception {
        Curs curs = cursRepository.findById(id).orElse(null);
        if (curs != null && fisier != null && !fisier.isEmpty()) {
            Material m = new Material();
            m.setCurs(curs);
            m.setDenumire(fisier.getOriginalFilename());
            m.setTipMime(fisier.getContentType());
            m.setContinut(fisier.getBytes());
            m.setDataIncarcare(LocalDateTime.now());
            materialRepository.save(m);
        }
        return "redirect:/profesor/cursuri/" + id + "/materiale";
    }

    @PostMapping("/profesor/materiale/{mid}/stergere")
    public String sterge(@PathVariable Long mid, @RequestParam Long cursId) {
        materialRepository.deleteById(mid);
        return "redirect:/profesor/cursuri/" + cursId + "/materiale";
    }

    @GetMapping("/student/cursuri/{id}/materiale")
    public String materialeStudent(@PathVariable Long id, Model model) {
        Curs curs = cursRepository.findById(id).orElse(null);
        model.addAttribute("curs", curs);
        model.addAttribute("materiale", curs == null ? java.util.List.of() : materialRepository.findByCursOrderByDataIncarcareDesc(curs));
        return "student/materiale";
    }

    @GetMapping("/materiale/{mid}/descarca")
    public ResponseEntity<byte[]> descarca(@PathVariable Long mid) {
        Material m = materialRepository.findById(mid).orElse(null);
        if (m == null) {
            return ResponseEntity.notFound().build();
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(m.getTipMime() != null ? MediaType.parseMediaType(m.getTipMime()) : MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", m.getDenumire());
        return new ResponseEntity<>(m.getContinut(), headers, org.springframework.http.HttpStatus.OK);
    }
}
