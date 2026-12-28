package si.prodriver.api.client;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import si.prodriver.api.client.dto.VoznjeStatistikaDto;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.time.LocalDate;
import java.util.UUID;

@Path("/uporabnik/{uporabnikId}/avto/{avtoId}/voznje")
@RegisterRestClient(configKey = "voznje-api")
@Produces(MediaType.APPLICATION_JSON)
public interface VoznjeClient {

    @GET
    VoznjeStatistikaDto pridobiStatistiko(
            @PathParam("uporabnikId") UUID uporabnikId,
            @PathParam("avtoId") UUID avtoId,
            @QueryParam("od") LocalDate od,
            @QueryParam("do") LocalDate doDatuma
    );
}
