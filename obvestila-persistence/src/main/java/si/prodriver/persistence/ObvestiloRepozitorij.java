package si.prodriver.persistence;

import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class ObvestiloRepozitorij {

    private final ConcurrentHashMap<UUID, ObvestiloPodatki> obvestila =
            new ConcurrentHashMap<>();

    public ObvestiloPodatki shrani(ObvestiloPodatki obvestilo) {
        obvestila.put(obvestilo.getId(), obvestilo);
        return obvestilo;
    }

    public List<ObvestiloPodatki> najdiPoUporabniku(UUID uporabnikId) {
        return obvestila.values()
                .stream()
                .filter(obvestilo ->
                        obvestilo.getUporabnikId().equals(uporabnikId))
                .sorted(Comparator.comparing(
                        ObvestiloPodatki::getPoslanoOb,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    public boolean obstajaPoslanoPorocilo(
            UUID uporabnikId,
            UUID avtoId,
            LocalDate obdobjeOd,
            LocalDate obdobjeDo) {

        return obvestila.values()
                .stream()
                .anyMatch(obvestilo ->
                        obvestilo.getUporabnikId().equals(uporabnikId)
                        && obvestilo.getAvtoId().equals(avtoId)
                        && obvestilo.getObdobjeOd().equals(obdobjeOd)
                        && obvestilo.getObdobjeDo().equals(obdobjeDo)
                        && "poslano".equals(obvestilo.getStatus()));
    }

    public List<ObvestiloPodatki> najdiVsa() {
        return new ArrayList<>(obvestila.values());
    }
}
