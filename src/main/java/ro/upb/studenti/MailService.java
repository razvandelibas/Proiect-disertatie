package ro.upb.studenti;

import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class MailService {

    private final JavaMailSender mailSender;
    private final String fromAddress;
    private final String fromName;

    public MailService(JavaMailSender mailSender,
                       @Value("${spring.mail.username}") String fromAddress,
                       @Value("${app.mail.from-name}") String fromName) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
        this.fromName = fromName;
    }

    public void trimiteAnulare(User destinatar, Eveniment eveniment) {
        if (destinatar == null || destinatar.getEmail() == null) {
            return;
        }
        String continut = "Salut " + destinatar.getNume() + ",\n\n"
                + "Evenimentul \"" + eveniment.getDenumire() + "\" din ziua " + eveniment.getZiua()
                + ", saptamana " + eveniment.getSaptamana() + ", interval "
                + eveniment.getOraInceput() + ":00 - " + eveniment.getOraSfarsit() + ":00 "
                + "a fost anulat fiindca un eveniment cu prioritate mai mare a luat sala.\n\n"
                + "Intra in aplicatie la sectiunea Replanificare pentru a vedea o sugestie de inlocuire.\n";
        trimite(destinatar.getEmail(), "Eveniment anulat: " + eveniment.getDenumire(), continut);
    }

    public void trimiteAnulareDeAdmin(User destinatar, Eveniment eveniment, String motiv) {
        if (destinatar == null || destinatar.getEmail() == null) {
            return;
        }
        String continut = "Salut " + destinatar.getNume() + ",\n\n"
                + "Evenimentul \"" + eveniment.getDenumire() + "\" din ziua " + eveniment.getZiua()
                + ", saptamana " + eveniment.getSaptamana() + ", interval "
                + eveniment.getOraInceput() + ":00 - " + eveniment.getOraSfarsit() + ":00 "
                + "a fost anulat de administrator.\n\n"
                + "Motiv: " + (motiv == null || motiv.isBlank() ? "(nespecificat)" : motiv) + "\n";
        trimite(destinatar.getEmail(), "Eveniment anulat de admin: " + eveniment.getDenumire(), continut);
    }

    private void trimite(String catre, String subiect, String continut) {
        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, false, "UTF-8");
            helper.setFrom(fromAddress, fromName);
            helper.setTo(catre);
            helper.setSubject(subiect);
            helper.setText(continut);
            mailSender.send(msg);
        } catch (Exception e) {
            System.err.println("Eroare la trimiterea email-ului: " + e.getMessage());
        }
    }
}
