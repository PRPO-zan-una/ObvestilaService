package si.prodriver.api.client;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import si.prodriver.api.client.dto.ServisStatusDto;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.UUID;

@Path("/uporabnik/{uporabnikId}/avto/{avtoId}/servis/status")
@RegisterRestClient(configKey = "servis-api")
@Produces(MediaType.APPLICATION_JSON)
public interface ServisClient {

    @GET
    ServisStatusDto pridobiStatusServisa(
            @PathParam("uporabnikId") UUID uporabnikId,
            @PathParam("avtoId") UUID avtoId
    );
}
