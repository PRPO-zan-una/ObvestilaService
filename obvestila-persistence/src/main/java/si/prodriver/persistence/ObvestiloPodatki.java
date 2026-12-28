package si.prodriver.persistence;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public class ObvestiloPodatki {

    private final UUID id;
    private final UUID uporabnikId;
    private final UUID avtoId;
    private final String prejemnikEmail;
    private final LocalDate obdobjeOd;
    private final LocalDate obdobjeDo;
    private final OffsetDateTime poslanoOb;
    private final String status;

    public ObvestiloPodatki(
            UUID id,
            UUID uporabnikId,
            UUID avtoId,
            String prejemnikEmail,
            LocalDate obdobjeOd,
            LocalDate obdobjeDo,
            OffsetDateTime poslanoOb,
            String status) {

        this.id = id;
        this.uporabnikId = uporabnikId;
        this.avtoId = avtoId;
        this.prejemnikEmail = prejemnikEmail;
        this.obdobjeOd = obdobjeOd;
        this.obdobjeDo = obdobjeDo;
        this.poslanoOb = poslanoOb;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUporabnikId() {
        return uporabnikId;
    }

    public UUID getAvtoId() {
        return avtoId;
    }

    public String getPrejemnikEmail() {
        return prejemnikEmail;
    }

    public LocalDate getObdobjeOd() {
        return obdobjeOd;
    }

    public LocalDate getObdobjeDo() {
        return obdobjeDo;
    }

    public OffsetDateTime getPoslanoOb() {
        return poslanoOb;
    }

    public String getStatus() {
        return status;
    }
}
