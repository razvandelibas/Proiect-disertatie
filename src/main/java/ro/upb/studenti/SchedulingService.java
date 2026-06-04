package ro.upb.studenti;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SchedulingService {

    private static final int ORA_START = 8;
    private static final int ORA_END = 22;
    private static final List<String> ZILE = List.of("luni", "marti", "miercuri", "joi", "vineri");

    private final SalaRepository salaRepository;
    private final EvenimentRepository evenimentRepository;
    private final MailService mailService;

    public SchedulingService(SalaRepository salaRepository, EvenimentRepository evenimentRepository,
                             MailService mailService) {
        this.salaRepository = salaRepository;
        this.evenimentRepository = evenimentRepository;
        this.mailService = mailService;
    }

    public Eveniment programeaza(User owner, String denumire, String tip, String ziua, int saptamana,
                                 int numarParticipanti, int durata, NivelPrioritate nivel) {
        List<Sala> sali = salaRepository.findByActivTrue();
        if (sali.isEmpty()) {
            throw new IllegalStateException("Nu exista sali active.");
        }
        int capacitateMaxima = 0;
        for (Sala s : sali) {
            capacitateMaxima = Math.max(capacitateMaxima, s.getCapacitate());
        }
        if (numarParticipanti > capacitateMaxima) {
            throw new IllegalStateException("Numarul de participanti depaseste capacitatea maxima a salilor.");
        }
        if (durata < 1 || durata > ORA_END - ORA_START) {
            throw new IllegalStateException("Durata trebuie sa fie intre 1 si " + (ORA_END - ORA_START) + " ore.");
        }

        List<Eveniment> planificari = evenimentRepository.findBySaptamanaAndZiuaAndAnulatFalse(saptamana, ziua);

        int oreOwner = 0;
        for (Eveniment e : planificari) {
            if (e.getOwner().getId().equals(owner.getId())) {
                oreOwner += e.getOraSfarsit() - e.getOraInceput();
            }
        }
        if (oreOwner + durata > ORA_END - ORA_START) {
            throw new IllegalStateException("Nu mai ai destul timp liber in ziua aleasa.");
        }

        for (int ora = ORA_START; ora <= ORA_END - durata; ora++) {
            for (Sala sala : sali) {
                if (sala.getCapacitate() >= numarParticipanti && esteLiber(planificari, sala, owner, ora, durata)) {
                    return salveaza(owner, denumire, tip, ziua, saptamana, numarParticipanti, durata, nivel, sala, ora);
                }
            }
        }

        for (int ora = ORA_START; ora <= ORA_END - durata; ora++) {
            for (Sala sala : sali) {
                if (sala.getCapacitate() < numarParticipanti || areConflictOwner(planificari, owner, ora, durata)) {
                    continue;
                }
                List<Eveniment> deAnulat = evenimenteInFereastra(planificari, sala, ora, durata);
                if (!deAnulat.isEmpty() && toateAuPrioritateMaiMica(deAnulat, nivel)) {
                    for (Eveniment e : deAnulat) {
                        e.setAnulat(true);
                        evenimentRepository.save(e);
                        mailService.trimiteAnulare(e.getOwner(), e);
                    }
                    return salveaza(owner, denumire, tip, ziua, saptamana, numarParticipanti, durata, nivel, sala, ora);
                }
            }
        }

        throw new IllegalStateException("Nu s-a gasit o sala libera. Modifica numarul de participanti, ziua, durata sau prioritatea.");
    }

    public Sugestie sugestie(Eveniment anulat) {
        Sugestie sugestie = new Sugestie();
        sugestie.setEveniment(anulat);
        List<Sala> sali = salaRepository.findByActivTrue();
        int durata = anulat.getOraSfarsit() - anulat.getOraInceput();
        int indexZiInitiala = ZILE.indexOf(anulat.getZiua());

        for (int sapt = anulat.getSaptamana(); sapt <= anulat.getSaptamana() + 8; sapt++) {
            int startZi = sapt == anulat.getSaptamana() ? indexZiInitiala + 1 : 0;
            for (int d = startZi; d < ZILE.size(); d++) {
                String zi = ZILE.get(d);
                List<Eveniment> planificari = evenimentRepository.findBySaptamanaAndZiuaAndAnulatFalse(sapt, zi);
                for (int ora = ORA_START; ora <= ORA_END - durata; ora++) {
                    for (Sala sala : sali) {
                        if (sala.getCapacitate() >= anulat.getNumarParticipanti()
                                && esteLiber(planificari, sala, anulat.getOwner(), ora, durata)) {
                            sugestie.setGasit(true);
                            sugestie.setZiua(zi);
                            sugestie.setSaptamana(sapt);
                            sugestie.setOraInceput(ora);
                            sugestie.setOraSfarsit(ora + durata);
                            sugestie.setSala(sala);
                            return sugestie;
                        }
                    }
                }
            }
        }
        return sugestie;
    }

    public void accepta(Eveniment anulat) {
        Sugestie sugestie = sugestie(anulat);
        if (!sugestie.isGasit()) {
            throw new IllegalStateException("Nu s-a gasit un interval liber pentru replanificare.");
        }
        anulat.setZiua(sugestie.getZiua());
        anulat.setSaptamana(sugestie.getSaptamana());
        anulat.setOraInceput(sugestie.getOraInceput());
        anulat.setOraSfarsit(sugestie.getOraSfarsit());
        anulat.setSala(sugestie.getSala());
        anulat.setAnulat(false);
        evenimentRepository.save(anulat);
    }

    private boolean esteLiber(List<Eveniment> planificari, Sala sala, User owner, int ora, int durata) {
        for (Eveniment e : planificari) {
            boolean acelasiLoc = e.getSala() != null && e.getSala().getId().equals(sala.getId());
            boolean acelasiOwner = e.getOwner().getId().equals(owner.getId());
            if ((acelasiLoc || acelasiOwner) && seSuprapune(e, ora, durata)) {
                return false;
            }
        }
        return true;
    }

    private boolean areConflictOwner(List<Eveniment> planificari, User owner, int ora, int durata) {
        for (Eveniment e : planificari) {
            if (e.getOwner().getId().equals(owner.getId()) && seSuprapune(e, ora, durata)) {
                return true;
            }
        }
        return false;
    }

    private List<Eveniment> evenimenteInFereastra(List<Eveniment> planificari, Sala sala, int ora, int durata) {
        List<Eveniment> rezultat = new ArrayList<>();
        for (Eveniment e : planificari) {
            if (e.getSala() != null && e.getSala().getId().equals(sala.getId()) && seSuprapune(e, ora, durata)) {
                rezultat.add(e);
            }
        }
        return rezultat;
    }

    private boolean toateAuPrioritateMaiMica(List<Eveniment> evenimente, NivelPrioritate nivel) {
        for (Eveniment e : evenimente) {
            if (e.getNivel() == null || e.getNivel().getValoare() >= nivel.getValoare()) {
                return false;
            }
        }
        return true;
    }

    private boolean seSuprapune(Eveniment e, int ora, int durata) {
        return ora < e.getOraSfarsit() && ora + durata > e.getOraInceput();
    }

    private Eveniment salveaza(User owner, String denumire, String tip, String ziua, int saptamana,
                               int numarParticipanti, int durata, NivelPrioritate nivel, Sala sala, int ora) {
        Eveniment ev = new Eveniment();
        ev.setDenumire(denumire);
        ev.setOwner(owner);
        ev.setTip(tip);
        ev.setZiua(ziua);
        ev.setSaptamana(saptamana);
        ev.setNumarParticipanti(numarParticipanti);
        ev.setDurata(durata);
        ev.setNivel(nivel);
        ev.setSala(sala);
        ev.setOraInceput(ora);
        ev.setOraSfarsit(ora + durata);
        ev.setAnulat(false);
        return evenimentRepository.save(ev);
    }
}
