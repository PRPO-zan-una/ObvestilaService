package si.prodriver.api.exception;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ZunanjaStoritevMapper
        implements ExceptionMapper<ProcessingException> {

    @Override
    public Response toResponse(ProcessingException exception) {
        return NapakaOdgovorPomocnik.ustvari(
                502,
                "Napaka zunanje storitve",
                "Podatkov iz ene od povezanih mikrostoritev trenutno ni mogoče pridobiti."
        );
    }
}