
package si.prodriver.api.email;

import jakarta.enterprise.context.ApplicationScoped;

import si.prodriver.api.client.dto.TedenskoPorociloDto;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

@ApplicationScoped
public class TedenskoPorociloEmail {

    public String pripraviVsebino(TedenskoPorociloDto p) {

        double kilometri = p.getSkupnaRazdalja() == null
                ? 0
                : p.getSkupnaRazdalja() / 1000.0;

        long sekunde = p.getSkupniCasVoznje() == null
                ? 0
                : p.getSkupniCasVoznje();

        long ure = sekunde / 3600;
        long minute = (sekunde % 3600) / 60;

        String poraba = p.getPovprecnaPoraba() == null
                ? "Ni podatka"
                : String.format(Locale.US, "%.2f L/100 km",
                        p.getPovprecnaPoraba());

        String skupnaPoraba = p.getSkupnaPorabaGoriva() == null
                ? "Ni podatka"
                : String.format(Locale.US, "%.2f L",
                        p.getSkupnaPorabaGoriva());

        String povprecnaHitrost = p.getPovprecnaHitrost() == null
                ? "Ni podatka"
                : String.format(Locale.US, "%.1f km/h",
                        p.getPovprecnaHitrost());

        String trenutniKm = p.getTrenutniKm() == null
                ? "Ni podatka"
                : p.getTrenutniKm() + " km";

        String naslednjiServisKm = p.getNaslednjiServisKm() == null
                ? "Ni določen"
                : p.getNaslednjiServisKm() + " km";

        String naslednjiServisDatum = p.getNaslednjiServisDatum() == null
                ? "Ni določen"
                : p.getNaslednjiServisDatum().toString();

        String kmDoServisa = p.getKmDoServisa() == null
                ? "Ni podatka"
                : p.getKmDoServisa() + " km";

        String dniDoServisa = "Ni določen";

        if (p.getNaslednjiServisDatum() != null) {
            long dni = ChronoUnit.DAYS.between(
                    LocalDate.now(),
                    p.getNaslednjiServisDatum()
            );

            if (dni > 0) {
                dniDoServisa = "Do servisa je še " + dni + " dni.";
            } else if (dni == 0) {
                dniDoServisa = "Servis je predviden danes.";
            } else {
                dniDoServisa = "Rok za servis je potekel pred "
                        + Math.abs(dni) + " dnevi.";
            }
        }

        boolean servisPotreben =
                Boolean.TRUE.equals(p.getServisPoKilometrih())
                || Boolean.TRUE.equals(p.getServisPoDatumu());

        String statusServisa = servisPotreben
                ? "Servis je že potreben!"
                : "Servis še ni potreben.";

        String ime = htmlEscapiraj(p.getImeUporabnika());
        String znamka = htmlEscapiraj(p.getZnamkaAvtomobila());
        String model = htmlEscapiraj(p.getModelAvtomobila());

        return """
                <!DOCTYPE html>
                <html lang="sl">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                </head>
                <body style="margin:0; padding:20px; background-color:#f3f4f6;
                             font-family:Arial,sans-serif; color:#222;">

                    <div style="max-width:600px; margin:auto; background:white;
                                border-radius:12px; overflow:hidden;">

                        <div style="background:#172554; color:white;
                                    padding:25px; text-align:center;">
                            <h1 style="margin:0;">ProDriver</h1>
                            <p style="margin:8px 0 0;">
                                Tedensko poročilo o vožnjah
                            </p>
                        </div>

                        <div style="padding:25px;">

                            <h2>Pozdravljeni, %s!</h2>

                            <p>
                                Tukaj je vaš tedenski pregled za obdobje
                                <strong>%s – %s</strong>.
                            </p>

                            <h3>Vaš avtomobil</h3>

                            <p><strong>%s %s</strong></p>

                            <hr>

                            <h3>Statistika voženj</h3>

                            <table style="width:100%%; border-collapse:collapse;">
                                <tr>
                                    <td style="padding:8px;">Število voženj</td>
                                    <td style="padding:8px; text-align:right;">
                                        <strong>%s</strong>
                                    </td>
                                </tr>
                                <tr>
                                    <td style="padding:8px;">Prevožena razdalja</td>
                                    <td style="padding:8px; text-align:right;">
                                        <strong>%.2f km</strong>
                                    </td>
                                </tr>
                                <tr>
                                    <td style="padding:8px;">Čas vožnje</td>
                                    <td style="padding:8px; text-align:right;">
                                        <strong>%d h %d min</strong>
                                    </td>
                                </tr>
                                <tr>
                                    <td style="padding:8px;">Povprečna hitrost</td>
                                    <td style="padding:8px; text-align:right;">
                                        <strong>%s</strong>
                                    </td>
                                </tr>
                                <tr>
                                    <td style="padding:8px;">Povprečna poraba</td>
                                    <td style="padding:8px; text-align:right;">
                                        <strong>%s</strong>
                                    </td>
                                </tr>
                                <tr>
                                    <td style="padding:8px;">Skupna poraba goriva</td>
                                    <td style="padding:8px; text-align:right;">
                                        <strong>%s</strong>
                                    </td>
                                </tr>
                            </table>

                            <hr>

                            <h3>Naslednji servis</h3>

                            <table style="width:100%%; border-collapse:collapse;">
                                <tr>
                                    <td style="padding:8px;">Trenutna kilometrina</td>
                                    <td style="padding:8px; text-align:right;">
                                        <strong>%s</strong>
                                    </td>
                                </tr>
                                <tr>
                                    <td style="padding:8px;">Naslednji servis pri</td>
                                    <td style="padding:8px; text-align:right;">
                                        <strong>%s</strong>
                                    </td>
                                </tr>
                                <tr>
                                    <td style="padding:8px;">Kilometri do servisa</td>
                                    <td style="padding:8px; text-align:right;">
                                        <strong>%s</strong>
                                    </td>
                                </tr>
                                <tr>
                                    <td style="padding:8px;">Datum naslednjega servisa</td>
                                    <td style="padding:8px; text-align:right;">
                                        <strong>%s</strong>
                                    </td>
                                </tr>
                            </table>

                            <p style="padding:12px; background:#fef3c7;
                                      border-radius:6px;">
                                <strong>%s</strong><br>
                                %s
                            </p>

                            <p style="margin-top:30px;">
                                Varno vožnjo vam želi ekipa ProDriver!
                            </p>

                        </div>

                        <div style="background:#f3f4f6; padding:15px;
                                    text-align:center; font-size:12px; color:#666;">
                            Samodejno ustvarjeno tedensko poročilo ProDriver.
                        </div>

                    </div>
                </body>
                </html>
                """.formatted(
                ime,
                p.getObdobjeOd(),
                p.getObdobjeDo(),
                znamka,
                model,
                p.getSteviloVoznj() == null ? 0 : p.getSteviloVoznj(),
                kilometri,
                ure,
                minute,
                povprecnaHitrost,
                poraba,
                skupnaPoraba,
                trenutniKm,
                naslednjiServisKm,
                kmDoServisa,
                naslednjiServisDatum,
                statusServisa,
                dniDoServisa
        );
    }

    private String htmlEscapiraj(String vrednost) {
        if (vrednost == null) {
            return "Ni podatka";
        }

        return vrednost
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
