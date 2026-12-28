
package si.prodriver.api.client;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import si.prodriver.api.client.dto.UporabnikDto;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;
import java.util.UUID;

@Path("/uporabnik")
@RegisterRestClient(configKey = "uporabnik-api")
@Produces(MediaType.APPLICATION_JSON)
public interface UporabnikClient {

    // Pridobi vse uporabnike
    @GET
    List<UporabnikDto> pridobiVseUporabnike();

    // Pridobi posameznega uporabnika
    @GET
    @Path("/{uporabnikId}")
    UporabnikDto pridobiUporabnika(
            @PathParam("uporabnikId") UUID uporabnikId
    );
}
