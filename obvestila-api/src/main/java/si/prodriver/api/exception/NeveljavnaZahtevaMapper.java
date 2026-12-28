package si.prodriver.api.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class NeveljavnaZahtevaMapper
        implements ExceptionMapper<IllegalArgumentException> {

    @Override
    public Response toResponse(IllegalArgumentException exception) {
        String sporocilo = exception.getMessage();

        if (sporocilo == null || sporocilo.isBlank()) {
            sporocilo = "Poslani podatki niso veljavni.";
        }

        return NapakaOdgovorPomocnik.ustvari(
                400,
                "Neveljavna zahteva",
                sporocilo
        );
    }
}