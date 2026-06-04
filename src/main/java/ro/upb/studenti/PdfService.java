package ro.upb.studenti;

import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
public class PdfService {

    public byte[] orarPdf(int saptamana, List<Eveniment> evenimente) {
        Document document = new Document();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, out);
        document.open();
        document.add(new Paragraph("Orar saptamana " + saptamana));
        document.add(new Paragraph(" "));

        PdfPTable tabel = new PdfPTable(5);
        tabel.setWidthPercentage(100);
        tabel.addCell("Ziua");
        tabel.addCell("Interval");
        tabel.addCell("Denumire");
        tabel.addCell("Sala");
        tabel.addCell("Organizator");

        for (Eveniment e : evenimente) {
            tabel.addCell(e.getZiua());
            tabel.addCell(e.getOraInceput() + ":00 - " + e.getOraSfarsit() + ":00");
            tabel.addCell(e.getDenumire());
            tabel.addCell(e.getSala() != null ? e.getSala().getDenumire() : "-");
            tabel.addCell(e.getOwner() != null ? e.getOwner().getNume() : "-");
        }

        document.add(tabel);
        document.close();
        return out.toByteArray();
    }
}
