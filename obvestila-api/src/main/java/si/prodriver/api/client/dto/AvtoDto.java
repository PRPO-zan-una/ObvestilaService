package si.prodriver.api.client.dto;

import java.util.UUID;

public class AvtoDto {

    private UUID id;
    private String znamka;
    private String model;
    private Integer letnik;
    private String registrska;
    private String naprava;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getZnamka() {
        return znamka;
    }

    public void setZnamka(String znamka) {
        this.znamka = znamka;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public Integer getLetnik() {
        return letnik;
    }

    public void setLetnik(Integer letnik) {
        this.letnik = letnik;
    }

    public String getRegistrska() {
        return registrska;
    }

    public void setRegistrska(String registrska) {
        this.registrska = registrska;
    }

    public String getNaprava() {
        return naprava;
    }

    public void setNaprava(String naprava) {
        this.naprava = naprava;
    }
}
