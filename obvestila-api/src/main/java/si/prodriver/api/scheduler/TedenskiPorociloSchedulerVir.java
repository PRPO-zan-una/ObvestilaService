
package si.prodriver.api.scheduler;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;

@Path("/scheduler")
@ApplicationScoped
public class TedenskiPorociloSchedulerVir {

    @Inject
    TedenskiPorociloScheduler scheduler;

    @POST
    @Path("/tedenska-porocila")
    public Response posljiTedenskaPorocila() {

        scheduler.posljiTedenskaPorocila();

        return Response.ok(
                "Sprožitev tedenskih poročil je zaključena."
        ).build();
    }
}
