package si.prodriver.services;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import si.prodriver.persistence.ObvestiloPodatki;
import si.prodriver.persistence.ObvestiloRepozitorij;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class ObvestiloStoritev {

    public static final String STATUS_POSLANO = "poslano";
    public static final String STATUS_NEUSPESNO = "neuspesno";

    @Inject
    ObvestiloRepozitorij obvestiloRepozitorij;

    public List<ObvestiloPodatki> pridobiObvestila(UUID uporabnikId) {
        return obvestiloRepozitorij.najdiPoUporabniku(uporabnikId);
    }

    public boolean aliJeZePoslano(
            UUID uporabnikId,
            UUID avtoId,
            LocalDate obdobjeOd,
            LocalDate obdobjeDo) {

        return obvestiloRepozitorij.obstajaPoslanoPorocilo(
                uporabnikId,
                avtoId,
                obdobjeOd,
                obdobjeDo
        );
    }

    public ObvestiloPodatki shraniObvestilo(
            ObvestiloPodatki obvestilo) {

        return obvestiloRepozitorij.shrani(obvestilo);
    }
}
