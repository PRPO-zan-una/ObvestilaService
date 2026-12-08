package si.prodriver.api;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import si.prodriver.api.model.Obvestilo;
import si.prodriver.api.model.ObvestiloInput;

import java.util.UUID;

@ApplicationScoped
public class ObvestilaVir implements ObvestilaApi {

    @Override
    public Obvestilo createObvestilo(
            UUID uporabnikId,
            @Valid @NotNull ObvestiloInput obvestiloInput) {

        // TODO: Implement notification creation
        return null;
    }
}