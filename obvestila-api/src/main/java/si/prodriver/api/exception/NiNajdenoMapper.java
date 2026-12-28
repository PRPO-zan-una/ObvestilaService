package si.prodriver.api.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import jakarta.ws.rs.NotFoundException;

@Provider
public class NiNajdenoMapper
        implements ExceptionMapper<NotFoundException> {

    @Override
    public Response toResponse(NotFoundException exception) {
        return NapakaOdgovorPomocnik.ustvari(
                404,
                "Vir ni najden",
                "Zahtevani uporabnik ali avtomobil ne obstaja."
        );
    }
}