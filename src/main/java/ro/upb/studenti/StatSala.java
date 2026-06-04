package ro.upb.studenti;

public class StatSala {

    private String denumire;
    private int oreOcupate;
    private int oreLibere;
    private int procent;

    public StatSala(String denumire, int oreOcupate, int oreLibere, int procent) {
        this.denumire = denumire;
        this.oreOcupate = oreOcupate;
        this.oreLibere = oreLibere;
        this.procent = procent;
    }

    public String getDenumire() {
        return denumire;
    }

    public int getOreOcupate() {
        return oreOcupate;
    }

    public int getOreLibere() {
        return oreLibere;
    }

    public int getProcent() {
        return procent;
    }
}
