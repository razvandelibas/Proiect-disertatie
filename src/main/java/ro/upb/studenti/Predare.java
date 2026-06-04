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
@Table(name = "predari")
public class Predare {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Tema tema;

    @ManyToOne
    private Student student;

    private String denumireFisier;
    private String tipMime;

    @Lob
    private byte[] continut;

    private LocalDateTime dataPredare;
    private Double nota;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Tema getTema() {
        return tema;
    }

    public void setTema(Tema tema) {
        this.tema = tema;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public String getDenumireFisier() {
        return denumireFisier;
    }

    public void setDenumireFisier(String denumireFisier) {
        this.denumireFisier = denumireFisier;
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

    public LocalDateTime getDataPredare() {
        return dataPredare;
    }

    public void setDataPredare(LocalDateTime dataPredare) {
        this.dataPredare = dataPredare;
    }

    public Double getNota() {
        return nota;
    }

    public void setNota(Double nota) {
        this.nota = nota;
    }
}
