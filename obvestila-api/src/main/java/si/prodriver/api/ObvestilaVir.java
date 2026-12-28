package si.prodriver.api;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import si.prodriver.api.client.TedenskoPorociloPriprava;
import si.prodriver.api.client.dto.TedenskoPorociloDto;
import si.prodriver.api.email.ObvestiloEmailPosiljatelj;
import si.prodriver.api.email.NeuspesnoPosiljanjeEmailaException;
import si.prodriver.api.email.TedenskoPorociloEmail;
import si.prodriver.api.model.Obvestilo;
import si.prodriver.persistence.ObvestiloPodatki;
import si.prodriver.services.ObvestiloStoritev;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class ObvestilaVir implements ObvestilaApi {

    private static final ZoneId CASOVNI_PAS =
            ZoneId.of("Europe/Ljubljana");

    @Inject
    ObvestiloStoritev obvestiloStoritev;

    @Inject
    TedenskoPorociloPriprava tedenskoPorociloPriprava;

    @Inject
    TedenskoPorociloEmail tedenskoPorociloEmail;

    @Inject
    ObvestiloEmailPosiljatelj obvestiloEmailPosiljatelj;

    @Override
    public List<Obvestilo> getObvestila(UUID uporabnikId) {

        return obvestiloStoritev.pridobiObvestila(uporabnikId)
                .stream()
                .map(this::pretvoriVObvestilo)
                .toList();
    }

    @Override
    public synchronized Obvestilo posljiTedenskoPorocilo(
            UUID uporabnikId,
            UUID avtoId) {

        // Določimo trenutno koledarsko tedensko obdobje.
        LocalDate danes = LocalDate.now(CASOVNI_PAS);

        LocalDate obdobjeOd = danes.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        LocalDate obdobjeDo = obdobjeOd.plusDays(6);

        // Preverimo, ali je bilo poročilo že uspešno poslano.
        if (obvestiloStoritev.aliJeZePoslano(
                uporabnikId,
                avtoId,
                obdobjeOd,
                obdobjeDo)) {

            throw new IllegalStateException(
                    "Tedensko poročilo za izbrani avtomobil in obdobje "
                    + "je že bilo poslano.");
        }

        // Pridobimo podatke iz povezanih mikrostoritev.
        TedenskoPorociloDto porocilo =
                tedenskoPorociloPriprava.pripravi(
                        uporabnikId,
                        avtoId,
                        obdobjeOd,
                        obdobjeDo);

        // Preverimo, ali imamo e-poštni naslov.
        if (porocilo.getEmail() == null
                || porocilo.getEmail().isBlank()) {

            throw new IllegalArgumentException(
                    "Uporabnik nima določenega e-poštnega naslova.");
        }

        // Pripravimo vsebino in zadevo e-pošte.
        String vsebina =
                tedenskoPorociloEmail.pripraviVsebino(porocilo);

        String zadeva = String.format(
                "ProDriver – tedensko poročilo za %s %s (%s – %s)",
                porocilo.getZnamkaAvtomobila(),
                porocilo.getModelAvtomobila(),
                obdobjeOd,
                obdobjeDo
        );

        OffsetDateTime poslanoOb =
                OffsetDateTime.now(CASOVNI_PAS);

        // Poskusimo poslati e-pošto.
        try {
            obvestiloEmailPosiljatelj.poslji(
                    porocilo.getEmail(),
                    zadeva,
                    vsebina
            );

        } catch (NeuspesnoPosiljanjeEmailaException exception) {

            // Zabeležimo neuspešen poskus pošiljanja.
            ObvestiloPodatki neuspesnoObvestilo =
                    new ObvestiloPodatki(
                            UUID.randomUUID(),
                            uporabnikId,
                            avtoId,
                            porocilo.getEmail(),
                            obdobjeOd,
                            obdobjeDo,
                            poslanoOb,
                            ObvestiloStoritev.STATUS_NEUSPESNO
                    );

            obvestiloStoritev.shraniObvestilo(neuspesnoObvestilo);

            throw exception;
        }

        // E-pošta je bila uspešno poslana.
        ObvestiloPodatki poslanoObvestilo =
                new ObvestiloPodatki(
                        UUID.randomUUID(),
                        uporabnikId,
                        avtoId,
                        porocilo.getEmail(),
                        obdobjeOd,
                        obdobjeDo,
                        poslanoOb,
                        ObvestiloStoritev.STATUS_POSLANO
                );

        obvestiloStoritev.shraniObvestilo(poslanoObvestilo);

        // Vrnemo ustvarjeno obvestilo.
        return pretvoriVObvestilo(poslanoObvestilo);
    }

    private Obvestilo pretvoriVObvestilo(
            ObvestiloPodatki podatki) {

        return new Obvestilo()
                .id(podatki.getId())
                .uporabnikId(podatki.getUporabnikId())
                .avtoId(podatki.getAvtoId())
                .prejemnikEmail(podatki.getPrejemnikEmail())
                .obdobjeOd(podatki.getObdobjeOd())
                .obdobjeDo(podatki.getObdobjeDo())
                .poslanoOb(podatki.getPoslanoOb())
                .status(Obvestilo.StatusEnum.fromValue(
                        podatki.getStatus()));
    }
}
