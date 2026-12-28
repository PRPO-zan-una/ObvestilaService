package si.prodriver.api.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class VoznjeStatistikaDto {

    @JsonProperty("stevilo_voznj")
    private Integer steviloVoznj;

    @JsonProperty("skupna_razdalja")
    private Long skupnaRazdalja;

    @JsonProperty("skupni_cas_voznje")
    private Long skupniCasVoznje;

    @JsonProperty("povprecna_hitrost")
    private Double povprecnaHitrost;

    @JsonProperty("povprecna_poraba")
    private Double povprecnaPoraba;

    @JsonProperty("skupna_poraba_goriva")
    private Double skupnaPorabaGoriva;

    public Integer getSteviloVoznj() {
        return steviloVoznj;
    }

    public void setSteviloVoznj(Integer steviloVoznj) {
        this.steviloVoznj = steviloVoznj;
    }

    public Long getSkupnaRazdalja() {
        return skupnaRazdalja;
    }

    public void setSkupnaRazdalja(Long skupnaRazdalja) {
        this.skupnaRazdalja = skupnaRazdalja;
    }

    public Long getSkupniCasVoznje() {
        return skupniCasVoznje;
    }

    public void setSkupniCasVoznje(Long skupniCasVoznje) {
        this.skupniCasVoznje = skupniCasVoznje;
    }

    public Double getPovprecnaHitrost() {
        return povprecnaHitrost;
    }

    public void setPovprecnaHitrost(Double povprecnaHitrost) {
        this.povprecnaHitrost = povprecnaHitrost;
    }

    public Double getPovprecnaPoraba() {
        return povprecnaPoraba;
    }

    public void setPovprecnaPoraba(Double povprecnaPoraba) {
        this.povprecnaPoraba = povprecnaPoraba;
    }

    public Double getSkupnaPorabaGoriva() {
        return skupnaPorabaGoriva;
    }

    public void setSkupnaPorabaGoriva(Double skupnaPorabaGoriva) {
        this.skupnaPorabaGoriva = skupnaPorabaGoriva;
    }
}
