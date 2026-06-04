package ro.upb.studenti;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/studenti")
public class AdminStudentController {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final TwoFactorService twoFactorService;

    public AdminStudentController(StudentRepository studentRepository, UserRepository userRepository,
                                  TwoFactorService twoFactorService) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.twoFactorService = twoFactorService;
    }

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("studenti", studentRepository.findAll());
        return "studenti/lista";
    }

    @GetMapping("/nou")
    public String formNou(Model model) {
        Student student = new Student();
        student.setUser(new User());
        model.addAttribute("student", student);
        return "studenti/form";
    }

    @GetMapping("/{id}/editare")
    public String formEditare(@PathVariable Long id, Model model) {
        model.addAttribute("student", studentRepository.findById(id).orElse(null));
        return "studenti/form";
    }

    @PostMapping
    public String salveaza(@RequestParam(required = false) Long id, @RequestParam(required = false) String email,
                           @RequestParam String nume, @RequestParam(required = false) String parola,
                           @RequestParam String grupa, @RequestParam int an) {
        if (id == null) {
            User user = new User();
            user.setEmail(email);
            user.setNume(nume);
            user.setParola(BCrypt.hashpw(parola, BCrypt.gensalt()));
            user.setRol("STUDENT");
            user.setSecret(twoFactorService.genereazaSecret());
            user.setTwoFactorActiv(false);
            userRepository.save(user);

            Student student = new Student();
            student.setUser(user);
            student.setGrupa(grupa);
            student.setAn(an);
            studentRepository.save(student);
        } else {
            Student student = studentRepository.findById(id).orElse(null);
            if (student != null) {
                student.getUser().setNume(nume);
                student.setGrupa(grupa);
                student.setAn(an);
                userRepository.save(student.getUser());
                studentRepository.save(student);
            }
        }
        return "redirect:/admin/studenti";
    }

    @PostMapping("/{id}/stergere")
    public String sterge(@PathVariable Long id) {
        Student student = studentRepository.findById(id).orElse(null);
        if (student != null) {
            User user = student.getUser();
            studentRepository.delete(student);
            if (user != null) {
                userRepository.delete(user);
            }
        }
        return "redirect:/admin/studenti";
    }
}
