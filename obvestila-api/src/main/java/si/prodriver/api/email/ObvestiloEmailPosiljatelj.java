
package si.prodriver.api.email;

import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class ObvestiloEmailPosiljatelj {

    @Inject
    Mailer mailer;

    public void poslji(String prejemnik, String zadeva, String vsebinaHtml) {
        try {
            Mail mail = Mail.withHtml(prejemnik, zadeva, vsebinaHtml);
            mailer.send(mail);
        } catch (RuntimeException e) {
            throw new NeuspesnoPosiljanjeEmailaException(
                    "E-poštnega sporočila ni bilo mogoče poslati.",
                    e
            );
        }
    }
}
