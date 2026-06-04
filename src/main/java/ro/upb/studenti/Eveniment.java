package ro.upb.studenti;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "evenimente")
public class Eveniment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String denumire;

    @ManyToOne
    private User owner;

    private int numarParticipanti;
    private int durata;
    private String tip;

    @ManyToOne
    private NivelPrioritate nivel;

    private String ziua;
    private int saptamana;
    private int oraInceput;
    private int oraSfarsit;

    @ManyToOne
    private Sala sala;

    private boolean anulat;
    private String motivAnulare;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDenumire() {
        return denumire;
    }

    public void setDenumire(String denumire) {
        this.denumire = denumire;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public int getNumarParticipanti() {
        return numarParticipanti;
    }

    public void setNumarParticipanti(int numarParticipanti) {
        this.numarParticipanti = numarParticipanti;
    }

    public int getDurata() {
        return durata;
    }

    public void setDurata(int durata) {
        this.durata = durata;
    }

    public String getTip() {
        return tip;
    }

    public void setTip(String tip) {
        this.tip = tip;
    }

    public NivelPrioritate getNivel() {
        return nivel;
    }

    public void setNivel(NivelPrioritate nivel) {
        this.nivel = nivel;
    }

    public String getZiua() {
        return ziua;
    }

    public void setZiua(String ziua) {
        this.ziua = ziua;
    }

    public int getSaptamana() {
        return saptamana;
    }

    public void setSaptamana(int saptamana) {
        this.saptamana = saptamana;
    }

    public int getOraInceput() {
        return oraInceput;
    }

    public void setOraInceput(int oraInceput) {
        this.oraInceput = oraInceput;
    }

    public int getOraSfarsit() {
        return oraSfarsit;
    }

    public void setOraSfarsit(int oraSfarsit) {
        this.oraSfarsit = oraSfarsit;
    }

    public Sala getSala() {
        return sala;
    }

    public void setSala(Sala sala) {
        this.sala = sala;
    }

    public boolean isAnulat() {
        return anulat;
    }

    public void setAnulat(boolean anulat) {
        this.anulat = anulat;
    }

    public String getMotivAnulare() {
        return motivAnulare;
    }

    public void setMotivAnulare(String motivAnulare) {
        this.motivAnulare = motivAnulare;
    }
}
