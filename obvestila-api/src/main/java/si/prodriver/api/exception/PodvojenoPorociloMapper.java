package si.prodriver.api.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class PodvojenoPorociloMapper
        implements ExceptionMapper<IllegalStateException> {

    @Override
    public Response toResponse(IllegalStateException exception) {
        String sporocilo = exception.getMessage();

        if (sporocilo == null || sporocilo.isBlank()) {
            sporocilo = "Tedensko poročilo za izbrano obdobje je že bilo poslano.";
        }

        return NapakaOdgovorPomocnik.ustvari(
                409,
                "Podvojeno poročilo",
                sporocilo
        );
    }
}