package ro.upb.studenti;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PanouController {

    private final UserRepository userRepository;
    private final EvenimentRepository evenimentRepository;

    public PanouController(UserRepository userRepository, EvenimentRepository evenimentRepository) {
        this.userRepository = userRepository;
        this.evenimentRepository = evenimentRepository;
    }

    @GetMapping("/admin")
    public String admin(HttpSession session, Model model) {
        model.addAttribute("user", getUser(session));
        return "admin";
    }

    @GetMapping("/profesor")
    public String profesor(HttpSession session, Model model) {
        User user = getUser(session);
        model.addAttribute("user", user);
        model.addAttribute("anulate", evenimentRepository.findByOwnerAndAnulatTrue(user));
        return "profesor";
    }

    @GetMapping("/student")
    public String student(HttpSession session, Model model) {
        model.addAttribute("user", getUser(session));
        return "student";
    }

    private User getUser(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        return userRepository.findById(userId).orElse(null);
    }
}
