package si.prodriver.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import si.prodriver.persistence.ObvestiloPodatki;
import si.prodriver.persistence.ObvestiloRepozitorij;

@ExtendWith(MockitoExtension.class)
class ObvestiloStoritevTest {

    @Mock
    ObvestiloRepozitorij obvestiloRepozitorij;

    @InjectMocks
    ObvestiloStoritev obvestiloStoritev;

    private UUID uporabnikId;
    private UUID avtoId;
    private LocalDate obdobjeOd;
    private LocalDate obdobjeDo;

    @BeforeEach
    void nastaviPodatke() {
        uporabnikId = UUID.randomUUID();
        avtoId = UUID.randomUUID();
        obdobjeOd = LocalDate.of(2026, 1, 1);
        obdobjeDo = LocalDate.of(2026, 1, 7);
    }

    @Test
    void pridobiObvestilaVrneObvestilaUporabnika() {
        List<ObvestiloPodatki> obvestila = List.of(
                ustvariObvestilo(UUID.randomUUID(), uporabnikId, avtoId,
                        "ana@example.com", ObvestiloStoritev.STATUS_POSLANO));

        when(obvestiloRepozitorij.najdiPoUporabniku(uporabnikId))
                .thenReturn(obvestila);

        List<ObvestiloPodatki> rezultat =
                obvestiloStoritev.pridobiObvestila(uporabnikId);

        assertSame(obvestila, rezultat);
        assertEquals(1, rezultat.size());
        assertEquals("ana@example.com", rezultat.get(0).getPrejemnikEmail());
        verify(obvestiloRepozitorij).najdiPoUporabniku(uporabnikId);
    }

    @Test
    void pridobiObvestilaVrnePrazenSeznamCeUporabnikNimaObvestil() {
        when(obvestiloRepozitorij.najdiPoUporabniku(uporabnikId))
                .thenReturn(List.of());

        List<ObvestiloPodatki> rezultat =
                obvestiloStoritev.pridobiObvestila(uporabnikId);

        assertNotNull(rezultat);
        assertTrue(rezultat.isEmpty());
        verify(obvestiloRepozitorij).najdiPoUporabniku(uporabnikId);
    }

    @Test
    void aliJeZePoslanoVrneTrueCeRepozitorijNajdePoslanoPorocilo() {
        when(obvestiloRepozitorij.obstajaPoslanoPorocilo(
                uporabnikId, avtoId, obdobjeOd, obdobjeDo))
                .thenReturn(true);

        boolean rezultat = obvestiloStoritev.aliJeZePoslano(
                uporabnikId, avtoId, obdobjeOd, obdobjeDo);

        assertTrue(rezultat);
        verify(obvestiloRepozitorij).obstajaPoslanoPorocilo(
                uporabnikId, avtoId, obdobjeOd, obdobjeDo);
    }

    @Test
    void aliJeZePoslanoVrneFalseCePorociloSeNiPoslano() {
        when(obvestiloRepozitorij.obstajaPoslanoPorocilo(
                uporabnikId, avtoId, obdobjeOd, obdobjeDo))
                .thenReturn(false);

        boolean rezultat = obvestiloStoritev.aliJeZePoslano(
                uporabnikId, avtoId, obdobjeOd, obdobjeDo);

        assertFalse(rezultat);
        verify(obvestiloRepozitorij).obstajaPoslanoPorocilo(
                uporabnikId, avtoId, obdobjeOd, obdobjeDo);
    }

    @Test
    void shraniObvestiloPosredujeObvestiloRepozitorijuInVrneRezultat() {
        ObvestiloPodatki obvestilo = ustvariObvestilo(
                UUID.randomUUID(), uporabnikId, avtoId,
                "ana@example.com", ObvestiloStoritev.STATUS_POSLANO);

        when(obvestiloRepozitorij.shrani(obvestilo)).thenReturn(obvestilo);

        ObvestiloPodatki rezultat = obvestiloStoritev.shraniObvestilo(obvestilo);

        assertSame(obvestilo, rezultat);
        verify(obvestiloRepozitorij).shrani(obvestilo);
    }

    @Test
    void shraniObvestiloVrneVrednostKiJoVrneRepozitorij() {
        ObvestiloPodatki vhodnoObvestilo = ustvariObvestilo(
                UUID.randomUUID(), uporabnikId, avtoId,
                "ana@example.com", ObvestiloStoritev.STATUS_NEUSPESNO);
        ObvestiloPodatki shranjenoObvestilo = ustvariObvestilo(
                UUID.randomUUID(), uporabnikId, avtoId,
                "ana@example.com", ObvestiloStoritev.STATUS_NEUSPESNO);

        when(obvestiloRepozitorij.shrani(vhodnoObvestilo))
                .thenReturn(shranjenoObvestilo);

        ObvestiloPodatki rezultat =
                obvestiloStoritev.shraniObvestilo(vhodnoObvestilo);

        assertSame(shranjenoObvestilo, rezultat);
        assertNotSame(vhodnoObvestilo, rezultat);
        verify(obvestiloRepozitorij).shrani(vhodnoObvestilo);
    }

    private ObvestiloPodatki ustvariObvestilo(
            UUID id,
            UUID lastnikId,
            UUID voziloId,
            String email,
            String status) {

        return new ObvestiloPodatki(
                id,
                lastnikId,
                voziloId,
                email,
                obdobjeOd,
                obdobjeDo,
                OffsetDateTime.parse("2026-01-08T08:00:00Z"),
                status);
    }
}
