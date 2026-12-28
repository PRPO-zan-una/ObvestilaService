package si.prodriver.api;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.InjectMock;

import jakarta.inject.Inject;
import jakarta.ws.rs.ProcessingException;

import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import si.prodriver.api.client.ServisClient;
import si.prodriver.api.client.UporabnikClient;
import si.prodriver.api.client.VoznjeClient;

import si.prodriver.api.client.dto.AvtoDto;
import si.prodriver.api.client.dto.ServisStatusDto;
import si.prodriver.api.client.dto.UporabnikDto;
import si.prodriver.api.client.dto.VoznjeStatistikaDto;

import si.prodriver.api.email.NeuspesnoPosiljanjeEmailaException;
import si.prodriver.api.email.ObvestiloEmailPosiljatelj;

import si.prodriver.api.scheduler.TedenskiPorociloScheduler;

import si.prodriver.persistence.ObvestiloPodatki;
import si.prodriver.services.ObvestiloStoritev;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;

import java.util.List;
import java.util.UUID;

import static io.restassured.RestAssured.given;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import static org.junit.jupiter.api.Assertions.*;


@QuarkusTest
class ObvestilaVirTest {

    private static final String OBVESTILA_URL =
            "/uporabnik/";

    private static final String SCHEDULER_URL =
            "/scheduler/tedenska-porocila";

    private static final ZoneId ZONE =
            ZoneId.of("Europe/Ljubljana");

    @Inject
    ObvestiloStoritev obvestiloStoritev;

    @InjectMock
    @RestClient
    UporabnikClient uporabnikClient;

    @InjectMock
    @RestClient
    VoznjeClient voznjeClient;

    @InjectMock
    @RestClient
    ServisClient servisClient;

    @InjectMock
    ObvestiloEmailPosiljatelj emailPosiljatelj;


    private String obvestilaPot(UUID uporabnikId) {
        return OBVESTILA_URL + uporabnikId + "/obvestila";
    }

    private String porociloPot(UUID uporabnikId, UUID avtoId) {
        return OBVESTILA_URL + uporabnikId
                + "/avto/" + avtoId + "/porocilo/tedensko";
    }

    private LocalDate zacetekTrenutnegaTedna() {
        return LocalDate.now(ZONE)
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    private void shraniObvestilo(
            UUID uporabnikId,
            UUID avtoId,
            OffsetDateTime poslanoOb,
            String status) {

        LocalDate od = zacetekTrenutnegaTedna();

        ObvestiloPodatki obvestilo = new ObvestiloPodatki(
                UUID.randomUUID(),
                uporabnikId,
                avtoId,
                "test@example.com",
                od,
                od.plusDays(6),
                poslanoOb,
                status
        );

        obvestiloStoritev.shraniObvestilo(obvestilo);
    }

    private UporabnikDto ustvariUporabnika(
            UUID uporabnikId,
            String email,
            List<AvtoDto> avtomobili) {

        UporabnikDto uporabnik = new UporabnikDto();

        uporabnik.setId(uporabnikId);
        uporabnik.setIme("Testni uporabnik");
        uporabnik.setEmail(email);
        uporabnik.setAvtomobili(avtomobili);

        return uporabnik;
    }

    private AvtoDto ustvariAvto(UUID avtoId) {
        AvtoDto avto = new AvtoDto();

        avto.setId(avtoId);
        avto.setZnamka("BMW");
        avto.setModel("320d");
        avto.setLetnik(2022);
        avto.setRegistrska("LJ-TEST");

        return avto;
    }

    private void nastaviUspešneOdgovore(
            UUID uporabnikId,
            UUID avtoId,
            String email) {

        UporabnikDto uporabnik = ustvariUporabnika(
                uporabnikId,
                email,
                List.of(ustvariAvto(avtoId))
        );

        when(uporabnikClient.pridobiUporabnika(uporabnikId))
                .thenReturn(uporabnik);

        VoznjeStatistikaDto voznje = new VoznjeStatistikaDto();

        voznje.setSteviloVoznj(12);
        voznje.setSkupnaRazdalja(850000L);
        voznje.setSkupniCasVoznje(36000L);
        voznje.setPovprecnaHitrost(65.5);
        voznje.setPovprecnaPoraba(6.2);
        voznje.setSkupnaPorabaGoriva(52.7);

        when(voznjeClient.pridobiStatistiko(
                eq(uporabnikId),
                eq(avtoId),
                org.mockito.ArgumentMatchers.any(LocalDate.class),
                org.mockito.ArgumentMatchers.any(LocalDate.class)
        )).thenReturn(voznje);

        ServisStatusDto servis = new ServisStatusDto();

        servis.setTrenutniKm(120000L);
        servis.setNaslednjiServisKm(130000L);
        servis.setKmDoServisa(10000L);
        servis.setServisPoKilometrih(false);
        servis.setServisPoDatumu(false);

        when(servisClient.pridobiStatusServisa(
                uporabnikId,
                avtoId
        )).thenReturn(servis);
    }

    // PRIDOBIVANJE OBVESTIL

    @Test
    void uporabnikBrezObvestilVrnePrazenSeznam() {

        UUID uporabnikId = UUID.randomUUID();

        given()
                .when()
                .get(obvestilaPot(uporabnikId))
                .then()
                .statusCode(200)
                .body("$", hasSize(0));
    }


    @Test
    void uporabnikZEnimObvestilomVrneEnElement() {

        UUID uporabnikId = UUID.randomUUID();
        UUID avtoId = UUID.randomUUID();

        shraniObvestilo(
                uporabnikId,
                avtoId,
                OffsetDateTime.now(ZONE),
                ObvestiloStoritev.STATUS_POSLANO
        );

        given()
                .when()
                .get(obvestilaPot(uporabnikId))
                .then()
                .statusCode(200)
                .body("$", hasSize(1))
                .body("[0].uporabnikId", equalTo(uporabnikId.toString()))
                .body("[0].avtoId", equalTo(avtoId.toString()))
                .body("[0].status", equalTo("poslano"));
    }


    @Test
    void uporabnikZVecObvestiliVrneVsaObvestila() {

        UUID uporabnikId = UUID.randomUUID();

        shraniObvestilo(
                uporabnikId,
                UUID.randomUUID(),
                OffsetDateTime.now(ZONE).minusDays(1),
                ObvestiloStoritev.STATUS_POSLANO
        );

        shraniObvestilo(
                uporabnikId,
                UUID.randomUUID(),
                OffsetDateTime.now(ZONE).minusDays(2),
                ObvestiloStoritev.STATUS_NEUSPESNO
        );

        shraniObvestilo(
                uporabnikId,
                UUID.randomUUID(),
                OffsetDateTime.now(ZONE).minusDays(3),
                ObvestiloStoritev.STATUS_POSLANO
        );

        given()
                .when()
                .get(obvestilaPot(uporabnikId))
                .then()
                .statusCode(200)
                .body("$", hasSize(3));
    }


    @Test
    void vrneSamoObvestilaZahtevanegaUporabnika() {

        UUID uporabnik1 = UUID.randomUUID();
        UUID uporabnik2 = UUID.randomUUID();

        shraniObvestilo(
                uporabnik1,
                UUID.randomUUID(),
                OffsetDateTime.now(ZONE),
                ObvestiloStoritev.STATUS_POSLANO
        );

        shraniObvestilo(
                uporabnik2,
                UUID.randomUUID(),
                OffsetDateTime.now(ZONE),
                ObvestiloStoritev.STATUS_POSLANO
        );

        shraniObvestilo(
                uporabnik1,
                UUID.randomUUID(),
                OffsetDateTime.now(ZONE).minusDays(1),
                ObvestiloStoritev.STATUS_POSLANO
        );

        given()
                .when()
                .get(obvestilaPot(uporabnik1))
                .then()
                .statusCode(200)
                .body("$", hasSize(2))
                .body("uporabnikId",
                        everyItem(equalTo(uporabnik1.toString())));
    }


    @Test
    void obvestilaSoRazvrscenaOdNajnovejsihDoNajstarejsih() {

        UUID uporabnikId = UUID.randomUUID();

        OffsetDateTime najstarejse =
                OffsetDateTime.now(ZONE).minusDays(3);

        OffsetDateTime srednje =
                OffsetDateTime.now(ZONE).minusDays(2);

        OffsetDateTime najnovejse =
                OffsetDateTime.now(ZONE).minusDays(1);

        shraniObvestilo(
                uporabnikId,
                UUID.randomUUID(),
                najstarejse,
                ObvestiloStoritev.STATUS_POSLANO
        );

        shraniObvestilo(
                uporabnikId,
                UUID.randomUUID(),
                najnovejse,
                ObvestiloStoritev.STATUS_POSLANO
        );

        shraniObvestilo(
                uporabnikId,
                UUID.randomUUID(),
                srednje,
                ObvestiloStoritev.STATUS_POSLANO
        );

        var json = given()
                .when()
                .get(obvestilaPot(uporabnikId))
                .then()
                .statusCode(200)
                .body("$", hasSize(3))
                .extract()
                .jsonPath();

        assertEquals(najnovejse.toInstant(),
                OffsetDateTime.parse(json.getString("[0].poslanoOb")).toInstant());
        assertEquals(srednje.toInstant(),
                OffsetDateTime.parse(json.getString("[1].poslanoOb")).toInstant());
        assertEquals(najstarejse.toInstant(),
                OffsetDateTime.parse(json.getString("[2].poslanoOb")).toInstant());
    }

    //USPEŠNO POŠILJANJE TEDENSKEGA POROČILA

    @Test
    void uspesnoPosiljanjePorocilaVrne201() {

        UUID uporabnikId = UUID.randomUUID();
        UUID avtoId = UUID.randomUUID();

        nastaviUspešneOdgovore(
                uporabnikId,
                avtoId,
                "test@example.com"
        );

        given()
                .when()
                .post(porociloPot(uporabnikId, avtoId))
                .then()
                .statusCode(201);
    }


    @Test
    void odgovorVsebujeIdUporabnikaInAvtomobila() {

        UUID uporabnikId = UUID.randomUUID();
        UUID avtoId = UUID.randomUUID();

        nastaviUspešneOdgovore(
                uporabnikId,
                avtoId,
                "test@example.com"
        );

        given()
                .when()
                .post(porociloPot(uporabnikId, avtoId))
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("uporabnikId", equalTo(uporabnikId.toString()))
                .body("avtoId", equalTo(avtoId.toString()));
    }


    @Test
    void uspesnoPorociloImaStatusPoslano() {

        UUID uporabnikId = UUID.randomUUID();
        UUID avtoId = UUID.randomUUID();

        nastaviUspešneOdgovore(
                uporabnikId,
                avtoId,
                "test@example.com"
        );

        given()
                .when()
                .post(porociloPot(uporabnikId, avtoId))
                .then()
                .statusCode(201)
                .body("status", equalTo("poslano"));
    }


    @Test
    void uspesnoPorociloSeShraniInJeVidnoPrekGet() {

        UUID uporabnikId = UUID.randomUUID();
        UUID avtoId = UUID.randomUUID();

        nastaviUspešneOdgovore(
                uporabnikId,
                avtoId,
                "test@example.com"
        );

        given()
                .when()
                .post(porociloPot(uporabnikId, avtoId))
                .then()
                .statusCode(201);

        given()
                .when()
                .get(obvestilaPot(uporabnikId))
                .then()
                .statusCode(200)
                .body("$", hasSize(1))
                .body("[0].avtoId", equalTo(avtoId.toString()))
                .body("[0].status", equalTo("poslano"));
    }


    @Test
    void uspesnoPosiljanjePokliceEmailPosiljatelja() {

        UUID uporabnikId = UUID.randomUUID();
        UUID avtoId = UUID.randomUUID();

        nastaviUspešneOdgovore(
                uporabnikId,
                avtoId,
                "test@example.com"
        );

        given()
                .when()
                .post(porociloPot(uporabnikId, avtoId))
                .then()
                .statusCode(201);

        verify(emailPosiljatelj, times(1))
                .poslji(
                        eq("test@example.com"),
                        org.mockito.ArgumentMatchers.anyString(),
                        org.mockito.ArgumentMatchers.anyString()
                );
    }


    // POSLOVNE NAPAKE

    @Test
    void uporabnikBrezAvtomobilovVrne400() {

        UUID uporabnikId = UUID.randomUUID();
        UUID avtoId = UUID.randomUUID();

        UporabnikDto uporabnik = ustvariUporabnika(
                uporabnikId,
                "test@example.com",
                null
        );

        when(uporabnikClient.pridobiUporabnika(uporabnikId))
                .thenReturn(uporabnik);

        given()
                .when()
                .post(porociloPot(uporabnikId, avtoId))
                .then()
                .statusCode(400);

        verify(emailPosiljatelj, never())
                .poslji(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString());
    }


    @Test
    void avtomobilKiNePripadaUporabnikuVrne400() {

        UUID uporabnikId = UUID.randomUUID();
        UUID zahtevaniAvtoId = UUID.randomUUID();
        UUID drugAvtoId = UUID.randomUUID();

        UporabnikDto uporabnik = ustvariUporabnika(
                uporabnikId,
                "test@example.com",
                List.of(ustvariAvto(drugAvtoId))
        );

        when(uporabnikClient.pridobiUporabnika(uporabnikId))
                .thenReturn(uporabnik);

        given()
                .when()
                .post(porociloPot(uporabnikId, zahtevaniAvtoId))
                .then()
                .statusCode(400);

        verify(emailPosiljatelj, never())
                .poslji(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString());
    }


    @Test
    void uporabnikBrezEmailNaslovaVrne400() {

        UUID uporabnikId = UUID.randomUUID();
        UUID avtoId = UUID.randomUUID();

        nastaviUspešneOdgovore(
                uporabnikId,
                avtoId,
                null
        );

        given()
                .when()
                .post(porociloPot(uporabnikId, avtoId))
                .then()
                .statusCode(400);

        verify(emailPosiljatelj, never())
                .poslji(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString());
    }


    @Test
    void zePoslanoPorociloVrne409() {

        UUID uporabnikId = UUID.randomUUID();
        UUID avtoId = UUID.randomUUID();

        LocalDate od = zacetekTrenutnegaTedna();

        ObvestiloPodatki obvestilo = new ObvestiloPodatki(
                UUID.randomUUID(),
                uporabnikId,
                avtoId,
                "test@example.com",
                od,
                od.plusDays(6),
                OffsetDateTime.now(ZONE),
                ObvestiloStoritev.STATUS_POSLANO
        );

        obvestiloStoritev.shraniObvestilo(obvestilo);

        given()
                .when()
                .post(porociloPot(uporabnikId, avtoId))
                .then()
                .statusCode(409);

        verifyNoInteractions(uporabnikClient);
        verify(emailPosiljatelj, never())
                .poslji(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString());
    }


    @Test
    void neuspesnoPosiljanjeEmailaVrne503() {

        UUID uporabnikId = UUID.randomUUID();
        UUID avtoId = UUID.randomUUID();

        nastaviUspešneOdgovore(
                uporabnikId,
                avtoId,
                "test@example.com"
        );

        doThrow(new NeuspesnoPosiljanjeEmailaException(
                "Napaka pri pošiljanju.",
                new RuntimeException("SMTP napaka")
        )).when(emailPosiljatelj)
                .poslji(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString());

        given()
                .when()
                .post(porociloPot(uporabnikId, avtoId))
                .then()
                .statusCode(503);

        given()
                .when()
                .get(obvestilaPot(uporabnikId))
                .then()
                .statusCode(200)
                .body("$", hasSize(1))
                .body("[0].status", equalTo("neuspesno"));
    }


    // NAPAKE ZUNANJIH MIKROSTORITEV

    @Test
    void nedosegljivUporabnikServiceVrne502() {

        UUID uporabnikId = UUID.randomUUID();
        UUID avtoId = UUID.randomUUID();

        when(uporabnikClient.pridobiUporabnika(uporabnikId))
                .thenThrow(new ProcessingException("UporabnikService ni dosegljiv"));

        preveriNapakoZunanjeStoritve(uporabnikId, avtoId);
    }


    @Test
    void nedosegljivVoznjeServiceVrne502() {

        UUID uporabnikId = UUID.randomUUID();
        UUID avtoId = UUID.randomUUID();

        nastaviUspešneOdgovore(
                uporabnikId,
                avtoId,
                "test@example.com"
        );

        when(voznjeClient.pridobiStatistiko(
                eq(uporabnikId),
                eq(avtoId),
                org.mockito.ArgumentMatchers.any(LocalDate.class),
                org.mockito.ArgumentMatchers.any(LocalDate.class)
        )).thenThrow(new ProcessingException("VoznjeService ni dosegljiv"));

        preveriNapakoZunanjeStoritve(uporabnikId, avtoId);
    }


    @Test
    void nedosegljivServisServiceVrne502() {

        UUID uporabnikId = UUID.randomUUID();
        UUID avtoId = UUID.randomUUID();

        nastaviUspešneOdgovore(
                uporabnikId,
                avtoId,
                "test@example.com"
        );

        when(servisClient.pridobiStatusServisa(
                uporabnikId,
                avtoId
        )).thenThrow(new ProcessingException("ServisService ni dosegljiv"));

        preveriNapakoZunanjeStoritve(uporabnikId, avtoId);
    }


    private void preveriNapakoZunanjeStoritve(
            UUID uporabnikId,
            UUID avtoId) {

        given()
                .when()
                .post(porociloPot(uporabnikId, avtoId))
                .then()
                .statusCode(502);

        verify(emailPosiljatelj, never())
                .poslji(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString());

        given()
                .when()
                .get(obvestilaPot(uporabnikId))
                .then()
                .statusCode(200)
                .body("$", hasSize(0));
    }


    // SCHEDULER

    @Test
    void schedulerSeLahkoUspesnoSprozi() {

        when(uporabnikClient.pridobiVseUporabnike())
                .thenReturn(List.of());

        given()
                .when()
                .post(SCHEDULER_URL)
                .then()
                .statusCode(200);
    }


    @Test
    void schedulerPravilnoObravnavaPrazenSeznamUporabnikov() {

        when(uporabnikClient.pridobiVseUporabnike())
                .thenReturn(List.of());

        given()
                .when()
                .post(SCHEDULER_URL)
                .then()
                .statusCode(200);

        verify(emailPosiljatelj, never())
                .poslji(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString());
    }


    @Test
    void schedulerObravnavaUporabnikaBrezAvtomobilov() {

        UUID uporabnikId = UUID.randomUUID();

        UporabnikDto uporabnik = ustvariUporabnika(
                uporabnikId,
                "test@example.com",
                null
        );

        when(uporabnikClient.pridobiVseUporabnike())
                .thenReturn(List.of(uporabnik));

        given()
                .when()
                .post(SCHEDULER_URL)
                .then()
                .statusCode(200);

        verify(emailPosiljatelj, never())
                .poslji(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString());
    }


    @Test
    void schedulerNadaljujeObdelavoCeEnoPosiljanjeNeUspe() {

        UUID uporabnikId = UUID.randomUUID();

        UUID avto1Id = UUID.randomUUID();
        UUID avto2Id = UUID.randomUUID();

        AvtoDto avto1 = ustvariAvto(avto1Id);
        AvtoDto avto2 = ustvariAvto(avto2Id);

        UporabnikDto uporabnik = ustvariUporabnika(
                uporabnikId,
                "test@example.com",
                List.of(avto1, avto2)
        );

        when(uporabnikClient.pridobiVseUporabnike())
                .thenReturn(List.of(uporabnik));

        nastaviUspešneOdgovore(
                uporabnikId,
                avto1Id,
                "test@example.com"
        );

        // Oba avtomobila pripadata istemu uporabniku.
        when(uporabnikClient.pridobiUporabnika(uporabnikId))
                .thenReturn(uporabnik);

        when(voznjeClient.pridobiStatistiko(
                eq(uporabnikId),
                org.mockito.ArgumentMatchers.any(UUID.class),
                org.mockito.ArgumentMatchers.any(LocalDate.class),
                org.mockito.ArgumentMatchers.any(LocalDate.class)
        )).thenReturn(new VoznjeStatistikaDto());

        when(servisClient.pridobiStatusServisa(
                eq(uporabnikId),
                org.mockito.ArgumentMatchers.any(UUID.class)
        )).thenReturn(new ServisStatusDto());

        doThrow(new NeuspesnoPosiljanjeEmailaException(
                "Prvo pošiljanje ni uspelo.",
                new RuntimeException("SMTP napaka")
        ))
                .doNothing()
                .when(emailPosiljatelj)
                .poslji(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString());

        given()
                .when()
                .post(SCHEDULER_URL)
                .then()
                .statusCode(200);

        // Scheduler mora poskusiti poslati obe poročili.
        verify(emailPosiljatelj, times(2))
                .poslji(
                        eq("test@example.com"),
                        org.mockito.ArgumentMatchers.anyString(),
                        org.mockito.ArgumentMatchers.anyString()
                );

        // Prvo obvestilo je neuspešno, drugo uspešno.
        given()
                .when()
                .get(obvestilaPot(uporabnikId))
                .then()
                .statusCode(200)
                .body("$", hasSize(2))
                .body("status", hasItems("neuspesno", "poslano"));
    }
}