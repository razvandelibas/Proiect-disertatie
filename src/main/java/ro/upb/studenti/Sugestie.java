package ro.upb.studenti;

public class Sugestie {

    private Eveniment eveniment;
    private boolean gasit;
    private String ziua;
    private int saptamana;
    private int oraInceput;
    private int oraSfarsit;
    private Sala sala;

    public Eveniment getEveniment() {
        return eveniment;
    }

    public void setEveniment(Eveniment eveniment) {
        this.eveniment = eveniment;
    }

    public boolean isGasit() {
        return gasit;
    }

    public void setGasit(boolean gasit) {
        this.gasit = gasit;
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
}
