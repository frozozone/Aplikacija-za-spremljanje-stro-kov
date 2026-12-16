package com.example.backend.storitve;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IzracunPrimerjaveTest {
    private static BigDecimal znesek(String vrednost) {
        return new BigDecimal(vrednost);
    }

    private static StatistikaKategorije kategorija(long id, String naziv, String vsota) {
        return new StatistikaKategorije(id, naziv, znesek(vsota), BigDecimal.ZERO);
    }

    @Test
    @DisplayName("AC9: združi kategorije, izračuna razlike in razvrsti po absolutni razliki")
    void zdruziIzracunaInRazvrstiKategorije() {
        List<PrimerjavaKategorij> rezultat = IzracunPrimerjave.izracunaj(
            List.of(
                kategorija(1, "Hrana", "10.00"),
                kategorija(2, "Prevoz", "20.00"),
                kategorija(3, "Zabava", "5.00")
            ),
            List.of(
                kategorija(1, "Hrana", "15.00"),
                kategorija(2, "Prevoz", "10.00"),
                kategorija(4, "Darila", "15.00")
            )
        );

        assertEquals(4, rezultat.size());
        assertEquals(new PrimerjavaKategorij(4L, "Darila", znesek("0.00"), znesek("15.00"),
            znesek("15.00"), null), rezultat.get(0));
        assertEquals(new PrimerjavaKategorij(2L, "Prevoz", znesek("20.00"), znesek("10.00"),
            znesek("-10.00"), znesek("-50.0")), rezultat.get(1));
        assertEquals(new PrimerjavaKategorij(1L, "Hrana", znesek("10.00"), znesek("15.00"),
            znesek("5.00"), znesek("50.0")), rezultat.get(2));
        assertEquals(new PrimerjavaKategorij(3L, "Zabava", znesek("5.00"), znesek("0.00"),
            znesek("-5.00"), znesek("-100.0")), rezultat.get(3));
    }

    @Test
    @DisplayName("AC10: ničelni začetni znesek vrne spremembo null")
    void nicelniZacetniZnesek() {
        List<PrimerjavaKategorij> rezultat = IzracunPrimerjave.izracunaj(
            List.of(),
            List.of(kategorija(1, "Darila", "12.50"))
        );

        assertEquals(znesek("0.00"), rezultat.get(0).znesekA());
        assertEquals(znesek("12.50"), rezultat.get(0).znesekB());
        assertNull(rezultat.get(0).sprememba());
    }

    @Test
    @DisplayName("AC11: poraba, ki pade na nič, pomeni -100,0 %")
    void porabaPadeNaNic() {
        List<PrimerjavaKategorij> rezultat = IzracunPrimerjave.izracunaj(
            List.of(kategorija(1, "Prevoz", "25.00")),
            List.of()
        );

        assertEquals(znesek("-25.00"), rezultat.get(0).razlika());
        assertEquals(znesek("-100.0"), rezultat.get(0).sprememba());
    }

    @Test
    @DisplayName("AC12: izbira istega meseca vrne HTTP 400 z zahtevanim sporočilom")
    void istaMesecaNistaDovoljena() {
        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
            () -> IzracunPrimerjave.preveriRazlicnaMeseca(
                YearMonth.of(2026, 5), YearMonth.of(2026, 5)));

        assertEquals(HttpStatus.BAD_REQUEST, napaka.getStatusCode());
        assertEquals("Izberite dva različna meseca.", napaka.getReason());
    }

    @Test
    @DisplayName("Manjkajoč ali napačno oblikovan mesec vrne HTTP 400")
    void manjkajocAliNapačenMesec() {
        preveriNapakoMeseca(null);
        preveriNapakoMeseca("2026-5");
        preveriNapakoMeseca("2026-13");
    }

    private static void preveriNapakoMeseca(String mesec) {
        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
            () -> IzracunPrimerjave.preberiMesec(mesec, "mesecA"));
        assertEquals(HttpStatus.BAD_REQUEST, napaka.getStatusCode());
    }
}
