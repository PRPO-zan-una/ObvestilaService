package si.prodriver.api.scheduler;

import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.eclipse.microprofile.rest.client.inject.RestClient;

import org.jboss.logging.Logger;

import si.prodriver.api.client.UporabnikClient;
import si.prodriver.api.client.dto.UporabnikDto;
import si.prodriver.api.client.dto.AvtoDto;
import si.prodriver.api.ObvestilaVir;

import java.util.List;

@ApplicationScoped
public class TedenskiPorociloScheduler {

    private static final Logger LOG =
            Logger.getLogger(TedenskiPorociloScheduler.class);

    @Inject
    @RestClient
    UporabnikClient uporabnikClient;

    @Inject
    ObvestilaVir obvestilaVir;

    // Vsako nedeljo ob 18.00 po slovenskem času
    @Scheduled(
        cron = "0 0 18 ? * SUN",
        timeZone = "Europe/Ljubljana"
    )
    public void posljiTedenskaPorocila() {

        LOG.info("Začenjam pošiljanje tedenskih poročil.");

        List<UporabnikDto> uporabniki;

        try {
            uporabniki = uporabnikClient.pridobiVseUporabnike();
        } catch (Exception e) {
            LOG.error("Pridobivanje uporabnikov ni uspelo.", e);
            return;
        }

        if (uporabniki == null || uporabniki.isEmpty()) {
            LOG.info("Ni uporabnikov za pošiljanje poročil.");
            return;
        }

        for (UporabnikDto uporabnik : uporabniki) {

            if (uporabnik.getAvtomobili() == null) {
                continue;
            }

            for (AvtoDto avto : uporabnik.getAvtomobili()) {

                try {
                    obvestilaVir.posljiTedenskoPorocilo(
                        uporabnik.getId(),
                        avto.getId()
                    );

                    LOG.infof(
                        "Tedensko poročilo poslano: uporabnik %s, avto %s",
                        uporabnik.getId(),
                        avto.getId()
                    );

                } catch (Exception e) {
                    LOG.errorf(
                        e,
                        "Pošiljanje poročila ni uspelo za uporabnika %s in avto %s.",
                        uporabnik.getId(),
                        avto.getId()
                    );
                }
            }
        }

        LOG.info("Pošiljanje tedenskih poročil je zaključeno.");
    }
}
