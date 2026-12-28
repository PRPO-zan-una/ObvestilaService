
package si.prodriver.api.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.UUID;

public class UporabnikDto {

    private UUID id;
    private String ime;
    private String email;
    private List<AvtoDto> avtomobili;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getIme() {
        return ime;
    }

    public void setIme(String ime) {
        this.ime = ime;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<AvtoDto> getAvtomobili() {
        return avtomobili;
    }

    public void setAvtomobili(List<AvtoDto> avtomobili) {
        this.avtomobili = avtomobili;
    }
}
