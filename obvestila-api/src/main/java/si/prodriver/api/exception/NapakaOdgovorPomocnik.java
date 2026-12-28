package si.prodriver.api.exception;

import jakarta.ws.rs.core.Response;
import si.prodriver.api.model.NapakaOdgovor;

public class NapakaOdgovorPomocnik {

    private NapakaOdgovorPomocnik() {
    }

    public static Response ustvari(
            int status,
            String napaka,
            String sporocilo) {

        NapakaOdgovor odgovor = new NapakaOdgovor()
                .status(status)
                .napaka(napaka)
                .sporocilo(sporocilo);

        return Response.status(status)
                .entity(odgovor)
                .build();
    }
}