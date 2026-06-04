package ro.upb.studenti;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "materiale")
public class Material {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Curs curs;

    private String denumire;
    private String tipMime;

    @Lob
    private byte[] continut;

    private LocalDateTime dataIncarcare;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Curs getCurs() {
        return curs;
    }

    public void setCurs(Curs curs) {
        this.curs = curs;
    }

    public String getDenumire() {
        return denumire;
    }

    public void setDenumire(String denumire) {
        this.denumire = denumire;
    }

    public String getTipMime() {
        return tipMime;
    }

    public void setTipMime(String tipMime) {
        this.tipMime = tipMime;
    }

    public byte[] getContinut() {
        return continut;
    }

    public void setContinut(byte[] continut) {
        this.continut = continut;
    }

    public LocalDateTime getDataIncarcare() {
        return dataIncarcare;
    }

    public void setDataIncarcare(LocalDateTime dataIncarcare) {
        this.dataIncarcare = dataIncarcare;
    }
}
