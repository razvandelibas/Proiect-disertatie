package ro.upb.studenti;

import jakarta.servlet.http.HttpSession;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UserRepository userRepository;
    private final TwoFactorService twoFactorService;

    public AuthController(UserRepository userRepository, TwoFactorService twoFactorService) {
        this.userRepository = userRepository;
        this.twoFactorService = twoFactorService;
    }

    @GetMapping("/")
    public String acasa(HttpSession session) {
        String rol = (String) session.getAttribute("rol");
        if (rol == null) {
            return "redirect:/login";
        }
        if (rol.equals("ADMIN")) {
            return "redirect:/admin";
        }
        if (rol.equals("PROFESOR")) {
            return "redirect:/profesor";
        }
        return "redirect:/student";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @PostMapping("/login")
    public String autentificare(@RequestParam String email, @RequestParam String parola, HttpSession session) {
        User user = userRepository.findByEmail(email);
        if (user == null || !BCrypt.checkpw(parola, user.getParola())) {
            return "redirect:/login?error";
        }
        if (user.isTwoFactorActiv()) {
            session.setAttribute("pendingUserId", user.getId());
            return "redirect:/verify";
        }
        session.setAttribute("setupUserId", user.getId());
        return "redirect:/setup";
    }

    @GetMapping("/setup")
    public String setup(HttpSession session, Model model) {
        Long setupUserId = (Long) session.getAttribute("setupUserId");
        if (setupUserId == null) {
            return "redirect:/login";
        }
        User user = userRepository.findById(setupUserId).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("email", user.getEmail());
        model.addAttribute("secret", user.getSecret());
        model.addAttribute("qr", twoFactorService.generaQr(user.getEmail(), user.getSecret()));
        return "setup";
    }

    @PostMapping("/setup")
    public String confirmaSetup(@RequestParam String cod, HttpSession session) {
        Long setupUserId = (Long) session.getAttribute("setupUserId");
        if (setupUserId == null) {
            return "redirect:/login";
        }
        User user = userRepository.findById(setupUserId).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }
        if (!twoFactorService.verificaCod(user.getSecret(), cod)) {
            return "redirect:/setup?error";
        }
        user.setTwoFactorActiv(true);
        userRepository.save(user);
        session.removeAttribute("setupUserId");
        session.setAttribute("userId", user.getId());
        session.setAttribute("rol", user.getRol());
        return "redirect:/";
    }

    @GetMapping("/verify")
    public String verify(HttpSession session) {
        if (session.getAttribute("pendingUserId") == null) {
            return "redirect:/login";
        }
        return "verify";
    }

    @PostMapping("/verify")
    public String verificare(@RequestParam String cod, HttpSession session) {
        Long pendingUserId = (Long) session.getAttribute("pendingUserId");
        if (pendingUserId == null) {
            return "redirect:/login";
        }
        User user = userRepository.findById(pendingUserId).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }
        if (!twoFactorService.verificaCod(user.getSecret(), cod)) {
            return "redirect:/verify?error";
        }
        session.removeAttribute("pendingUserId");
        session.setAttribute("userId", user.getId());
        session.setAttribute("rol", user.getRol());
        return "redirect:/";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
