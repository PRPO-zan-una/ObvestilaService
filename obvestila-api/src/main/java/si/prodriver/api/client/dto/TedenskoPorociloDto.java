package si.prodriver.api.client.dto;

import java.time.LocalDate;

public class TedenskoPorociloDto {

    private String imeUporabnika;
    private String email;
    private String znamkaAvtomobila;
    private String modelAvtomobila;

    private LocalDate obdobjeOd;
    private LocalDate obdobjeDo;

    private Integer steviloVoznj;
    private Long skupnaRazdalja;
    private Long skupniCasVoznje;
    private Double povprecnaHitrost;
    private Double povprecnaPoraba;
    private Double skupnaPorabaGoriva;

    private Long trenutniKm;
    private Long naslednjiServisKm;
    private LocalDate naslednjiServisDatum;
    private Long kmDoServisa;
    private Boolean servisPoKilometrih;
    private Boolean servisPoDatumu;

    // Getterji in setterji

    public String getImeUporabnika() {
        return imeUporabnika;
    }

    public void setImeUporabnika(String imeUporabnika) {
        this.imeUporabnika = imeUporabnika;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getZnamkaAvtomobila() {
        return znamkaAvtomobila;
    }

    public void setZnamkaAvtomobila(String znamkaAvtomobila) {
        this.znamkaAvtomobila = znamkaAvtomobila;
    }

    public String getModelAvtomobila() {
        return modelAvtomobila;
    }

    public void setModelAvtomobila(String modelAvtomobila) {
        this.modelAvtomobila = modelAvtomobila;
    }

    public LocalDate getObdobjeOd() {
        return obdobjeOd;
    }

    public void setObdobjeOd(LocalDate obdobjeOd) {
        this.obdobjeOd = obdobjeOd;
    }

    public LocalDate getObdobjeDo() {
        return obdobjeDo;
    }

    public void setObdobjeDo(LocalDate obdobjeDo) {
        this.obdobjeDo = obdobjeDo;
    }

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

    public Long getTrenutniKm() {
        return trenutniKm;
    }

    public void setTrenutniKm(Long trenutniKm) {
        this.trenutniKm = trenutniKm;
    }

    public Long getNaslednjiServisKm() {
        return naslednjiServisKm;
    }

    public void setNaslednjiServisKm(Long naslednjiServisKm) {
        this.naslednjiServisKm = naslednjiServisKm;
    }

    public LocalDate getNaslednjiServisDatum() {
        return naslednjiServisDatum;
    }

    public void setNaslednjiServisDatum(LocalDate naslednjiServisDatum) {
        this.naslednjiServisDatum = naslednjiServisDatum;
    }

    public Long getKmDoServisa() {
        return kmDoServisa;
    }

    public void setKmDoServisa(Long kmDoServisa) {
        this.kmDoServisa = kmDoServisa;
    }

    public Boolean getServisPoKilometrih() {
        return servisPoKilometrih;
    }

    public void setServisPoKilometrih(Boolean servisPoKilometrih) {
        this.servisPoKilometrih = servisPoKilometrih;
    }

    public Boolean getServisPoDatumu() {
        return servisPoDatumu;
    }

    public void setServisPoDatumu(Boolean servisPoDatumu) {
        this.servisPoDatumu = servisPoDatumu;
    }
}
