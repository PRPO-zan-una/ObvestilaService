package si.prodriver.api.client;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.eclipse.microprofile.rest.client.inject.RestClient;

import si.prodriver.api.client.dto.TedenskoPorociloDto;
import si.prodriver.api.client.dto.UporabnikDto;
import si.prodriver.api.client.dto.AvtoDto;
import si.prodriver.api.client.dto.VoznjeStatistikaDto;
import si.prodriver.api.client.dto.ServisStatusDto;

import java.time.LocalDate;
import java.util.UUID;

@ApplicationScoped
public class TedenskoPorociloPriprava {

    @Inject
    @RestClient
    UporabnikClient uporabnikClient;

    @Inject
    @RestClient
    VoznjeClient voznjeClient;

    @Inject
    @RestClient
    ServisClient servisClient;

    public TedenskoPorociloDto pripravi(
            UUID uporabnikId,
            UUID avtoId,
            LocalDate obdobjeOd,
            LocalDate obdobjeDo) {

        // Pridobimo podatke o uporabniku.
        UporabnikDto uporabnik =
                uporabnikClient.pridobiUporabnika(uporabnikId);

        // Preverimo, ali avtomobil pripada uporabniku.
        if (uporabnik.getAvtomobili() == null) {
            throw new IllegalArgumentException(
                    "Uporabnik nima registriranih avtomobilov.");
        }

        AvtoDto avto = uporabnik.getAvtomobili().stream()
                .filter(a -> avtoId.equals(a.getId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Izbrani avtomobil ne pripada uporabniku."));

        // Pridobimo statistiko voženj.
        VoznjeStatistikaDto voznje =
                voznjeClient.pridobiStatistiko(
                        uporabnikId, avtoId, obdobjeOd, obdobjeDo);

        // Pridobimo stanje servisa.
        ServisStatusDto servis =
                servisClient.pridobiStatusServisa(
                        uporabnikId, avtoId);

        // Združimo podatke.
        TedenskoPorociloDto porocilo = new TedenskoPorociloDto();

        porocilo.setImeUporabnika(uporabnik.getIme());
        porocilo.setEmail(uporabnik.getEmail());

        porocilo.setZnamkaAvtomobila(avto.getZnamka());
        porocilo.setModelAvtomobila(avto.getModel());

        porocilo.setObdobjeOd(obdobjeOd);
        porocilo.setObdobjeDo(obdobjeDo);

        porocilo.setSteviloVoznj(voznje.getSteviloVoznj());
        porocilo.setSkupnaRazdalja(voznje.getSkupnaRazdalja());
        porocilo.setSkupniCasVoznje(voznje.getSkupniCasVoznje());
        porocilo.setPovprecnaHitrost(voznje.getPovprecnaHitrost());
        porocilo.setPovprecnaPoraba(voznje.getPovprecnaPoraba());
        porocilo.setSkupnaPorabaGoriva(voznje.getSkupnaPorabaGoriva());

        porocilo.setTrenutniKm(servis.getTrenutniKm());
        porocilo.setNaslednjiServisKm(servis.getNaslednjiServisKm());
        porocilo.setNaslednjiServisDatum(servis.getNaslednjiServisDatum());
        porocilo.setKmDoServisa(servis.getKmDoServisa());
        porocilo.setServisPoKilometrih(servis.getServisPoKilometrih());
        porocilo.setServisPoDatumu(servis.getServisPoDatumu());

        return porocilo;
    }
}
