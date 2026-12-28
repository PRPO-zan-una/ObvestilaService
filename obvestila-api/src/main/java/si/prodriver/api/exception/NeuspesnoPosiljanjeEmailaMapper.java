package si.prodriver.api.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import si.prodriver.api.email.NeuspesnoPosiljanjeEmailaException;

@Provider
public class NeuspesnoPosiljanjeEmailaMapper
        implements ExceptionMapper<NeuspesnoPosiljanjeEmailaException> {

    @Override
    public Response toResponse(NeuspesnoPosiljanjeEmailaException exception) {
        return NapakaOdgovorPomocnik.ustvari(
                503,
                "Pošiljanje e-pošte ni uspelo",
                "E-poštnega sporočila trenutno ni mogoče poslati. Poskusi znova pozneje."
        );
    }
}