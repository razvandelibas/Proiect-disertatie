package ro.upb.studenti;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.Base64;

@Service
public class TwoFactorService {

    private final GoogleAuthenticator gAuth = new GoogleAuthenticator();

    public String genereazaSecret() {
        GoogleAuthenticatorKey cheie = gAuth.createCredentials();
        return cheie.getKey();
    }

    public boolean verificaCod(String secret, String cod) {
        try {
            int valoare = Integer.parseInt(cod.trim());
            return gAuth.authorize(secret, valoare);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public String generaQr(String email, String secret) {
        String uri = "otpauth://totp/Studenti:" + email + "?secret=" + secret + "&issuer=Studenti";
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(uri, BarcodeFormat.QR_CODE, 220, 220);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);
            String base64 = Base64.getEncoder().encodeToString(out.toByteArray());
            return "data:image/png;base64," + base64;
        } catch (Exception e) {
            throw new RuntimeException("Nu am putut genera codul QR", e);
        }
    }
}
