package com.example.backend.storitve;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.backend.entitete.VsotaPoKategoriji;

import static org.junit.jupiter.api.Assertions.*;

class IzracunStatistikeTest {
    private static final YearMonth TEKOCI_MESEC = YearMonth.of(2026, 12);

    private static BigDecimal znesek(String vrednost) {
        return new BigDecimal(vrednost);
    }

    //glavna kategorija (brez nadrejene)
    private static VsotaPoKategoriji glavna(long id, String naziv, String vsota) {
        return new VsotaPoKategoriji(id, naziv, null, null, znesek(vsota));
    }

    //podkategorija z nadrejeno
    private static VsotaPoKategoriji pod(long id, String naziv, long nadrejenaId, String nadrejena, String vsota) {
        return new VsotaPoKategoriji(id, naziv, nadrejenaId, nadrejena, znesek(vsota));
    }

    //vrstice, kot jih za junij 2026 vrne poizvedba za ano (testni podatki iz praktikum_baza.sql)
    private static List<VsotaPoKategoriji> junij2026() {
        return List.of(
                glavna(1, "Hrana in pijača", "3.50"),
                pod(11, "Trgovina", 1, "Hrana in pijača", "47.85"),
                pod(12, "Restavracije", 1, "Hrana in pijača", "48.30"),
                pod(13, "Kava in malica", 1, "Hrana in pijača", "6.70"),
                glavna(2, "Prevoz", "46.50"),
                pod(14, "Gorivo", 2, "Prevoz", "54.30"),
                pod(15, "Javni prevoz", 2, "Prevoz", "38.00"),
                pod(16, "Parkiranje", 2, "Prevoz", "3.00"),
                pod(17, "Kino in koncerti", 3, "Zabava", "44.50"),
                pod(18, "Najemnina", 4, "Stanovanje in gospodinjstvo", "320.00"),
                pod(19, "Elektrika", 4, "Stanovanje in gospodinjstvo", "41.20"),
                pod(20, "Internet", 5, "Naročnine in komunikacije", "29.99"),
                pod(21, "Telefon", 5, "Naročnine in komunikacije", "15.00"),
                pod(22, "Pretočne storitve", 5, "Naročnine in komunikacije", "10.99"),
                glavna(6, "Zdravje in nega", "18.00"),
                pod(23, "Lekarna", 6, "Zdravje in nega", "11.40"),
                pod(24, "Knjige in učbeniki", 7, "Izobraževanje", "51.80"),
                glavna(8, "Šport in rekreacija", "25.00"),
                glavna(9, "Darila", "22.00")
        );
    }

    private static void preveriVrstico(StatistikaKategorije vrstica, String naziv, String vsota, String odstotek) {
        assertEquals(naziv, vrstica.kategorija());
        assertEquals(znesek(vsota), vrstica.vsota());
        assertEquals(znesek(odstotek), vrstica.odstotek());
    }

    @Test
    @DisplayName("AC1: uspešen prikaz tabele - 9 kategorij od največje do najmanjše porabe, skupaj 838,03€")
    void uspesenPrikazTabele() {
        List<StatistikaKategorije> s = IzracunStatistike.izracunaj(junij2026());
        assertEquals(9, s.size());
        preveriVrstico(s.get(0), "Stanovanje in gospodinjstvo", "361.20", "43.1");
        preveriVrstico(s.get(1), "Prevoz", "141.80", "16.9");
        preveriVrstico(s.get(2), "Hrana in pijača", "106.35", "12.7");
        preveriVrstico(s.get(3), "Naročnine in komunikacije", "55.98", "6.7");
        preveriVrstico(s.get(4), "Izobraževanje", "51.80", "6.2");
        preveriVrstico(s.get(5), "Zabava", "44.50", "5.3");
        preveriVrstico(s.get(6), "Zdravje in nega", "29.40", "3.5");
        preveriVrstico(s.get(7), "Šport in rekreacija", "25.00", "3.0");
        preveriVrstico(s.get(8), "Darila", "22.00", "2.6");
        BigDecimal skupaj = s.stream().map(StatistikaKategorije::vsota).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(znesek("838.03"), skupaj);
    }

    @Test
    @DisplayName("AC2: podkategorije se prištejejo glavni kategoriji")
    void podkategorijeSePristejejoGlavniKategoriji() { //AC2:47,85 + 48,30 + 6,70 + 3,50 = 106,35 v eni vrstici
        List<StatistikaKategorije> s = IzracunStatistike.izracunaj(List.of(
                pod(11, "Trgovina", 1, "Hrana in pijača", "47.85"),
                pod(12, "Restavracije", 1, "Hrana in pijača", "48.30"),
                pod(13, "Kava in malica", 1, "Hrana in pijača", "6.70"),
                glavna(1, "Hrana in pijača", "3.50")
        ));
        assertEquals(1, s.size());
        assertEquals(1L, s.get(0).kategorijaId()); //id glavne kategorije, ne podkategorije
        preveriVrstico(s.get(0), "Hrana in pijača", "106.35", "100.0");
    }

    @Test
    @DisplayName("AC6: samo ena glavna kategorija ima delež 100,0%")
    void samoEnaKategorija() {
        List<StatistikaKategorije> s = IzracunStatistike.izracunaj(List.of(
                pod(18, "Najemnina", 4, "Stanovanje in gospodinjstvo", "320.00"),
                pod(19, "Elektrika", 4, "Stanovanje in gospodinjstvo", "41.20")
        ));
        assertEquals(1, s.size());
        preveriVrstico(s.get(0), "Stanovanje in gospodinjstvo", "361.20", "100.0");
    }

    @Test
    @DisplayName("AC8: v izbranem mesecu ni stroškov - vrne prazen seznam")
    void mesecBrezStroskov() { //AC8:ni stroskov - prazen seznam
        assertTrue(IzracunStatistike.izracunaj(List.of()).isEmpty());
    }

    @Test
    @DisplayName("AC3: privzeti mesec je tekoči")
    void brezParametrovJeTekociMesec() {
        assertEquals(TEKOCI_MESEC, IzracunStatistike.izberiMesec(null, null, TEKOCI_MESEC));
    }

    @Test
    @DisplayName("Veljavna kombinacija leta in meseca se vrne nespremenjeno")
    void veljavenMesec() {
        assertEquals(YearMonth.of(2026, 6), IzracunStatistike.izberiMesec(2026, 6, TEKOCI_MESEC));
    }

    private static void preveriNapako(Integer leto, Integer mesec, String sporocilo) {
        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> IzracunStatistike.izberiMesec(leto, mesec, TEKOCI_MESEC));
        assertEquals(HttpStatus.BAD_REQUEST, napaka.getStatusCode());
        assertEquals(sporocilo, napaka.getReason());
    }

    @Test
    @DisplayName("AC10: neveljaven vnos meseca")
    void neveljavenMesec() { //mesec=13 (in 0)
        preveriNapako(2026, 13, "Mesec mora biti med 1 in 12");
        preveriNapako(2026, 0, "Mesec mora biti med 1 in 12");
    }

    @Test
    @DisplayName("AC10: neveljaven vnos leta")
    void neveljavnoLeto() { //leto izven 2000 do 2100
        preveriNapako(1999, 6, "Leto mora biti med 2000 in 2100");
        preveriNapako(2101, 6, "Leto mora biti med 2000 in 2100");
    }

    @Test
    @DisplayName("AC10: samo leto ali samo mesec vrne 400")
    void podanSamoEnParameter() {
        String sporocilo = "Podati je treba leto in mesec skupaj (ali nobenega od njiju)";
        preveriNapako(2026, null, sporocilo);
        preveriNapako(null, 6, sporocilo);
    }

    private static List<VsotaPoKategoriji> april2026() {
        return List.of(
                pod(18, "Najemnina", 4, "Stanovanje in gospodinjstvo", "320.00"),
                pod(15, "Javni prevoz", 2, "Prevoz", "38.00"),
                pod(20, "Internet", 5, "Naročnine in komunikacije", "29.99"),
                pod(11, "Trgovina", 1, "Hrana in pijača", "55.00")
        );
    }

    //vrstice za maj 2026 (testni podatki N1)
    private static List<VsotaPoKategoriji> maj2026() {
        return List.of(
                pod(18, "Najemnina", 4, "Stanovanje in gospodinjstvo", "320.00"),
                pod(15, "Javni prevoz", 2, "Prevoz", "38.00"),
                pod(19, "Elektrika", 4, "Stanovanje in gospodinjstvo", "38.80"),
                pod(20, "Internet", 5, "Naročnine in komunikacije", "29.99"),
                pod(21, "Telefon", 5, "Naročnine in komunikacije", "15.00"),
                pod(11, "Trgovina", 1, "Hrana in pijača", "60.00"),
                pod(12, "Restavracije", 1, "Hrana in pijača", "30.00"),
                pod(17, "Kino in koncerti", 3, "Zabava", "19.00"),
                glavna(10, "Drugo", "25.00")
        );
    }

    @Test
    @DisplayName("AC1: obdobje april do junij 2026 - 10 kategorij, skupaj 1856,81 €")
    void obdobjeTriMeseci() {
        List<VsotaPoKategoriji> vrstice = Stream.of(april2026(), maj2026(), junij2026()).flatMap(List::stream).toList();
        List<StatistikaKategorije> s = IzracunStatistike.izracunaj(vrstice);
        assertEquals(10, s.size());
        preveriVrstico(s.get(0), "Stanovanje in gospodinjstvo", "1040.00", "56.0");
        preveriVrstico(s.get(1), "Hrana in pijača", "251.35", "13.5");
        BigDecimal skupaj = s.stream().map(StatistikaKategorije::vsota).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(znesek("1856.81"), skupaj);
    }

    @Test
    @DisplayName("AC2: obdobje 31. 5. do 1. 6. 2026 - skupaj 383,00 € (računski del)")
    void obdobjeDvaDni() { //da sta oba robna dneva vkljucena, zagotovi poizvedba v bazi (preveri se v Swaggerju)
        List<StatistikaKategorije> s = IzracunStatistike.izracunaj(List.of(
                glavna(10, "Drugo", "25.00"),
                pod(18, "Najemnina", 4, "Stanovanje in gospodinjstvo", "320.00"),
                pod(15, "Javni prevoz", 2, "Prevoz", "38.00")
        ));
        assertEquals(3, s.size());
        preveriVrstico(s.get(0), "Stanovanje in gospodinjstvo", "320.00", "83.6");
        preveriVrstico(s.get(1), "Prevoz", "38.00", "9.9");
        preveriVrstico(s.get(2), "Drugo", "25.00", "6.5");
    }

    @Test
    @DisplayName("Veljavno obdobje ne vrne napake")
    void veljavnoObdobje() {
        assertDoesNotThrow(() -> IzracunStatistike.preveriObdobje(LocalDate.of(2026, 4, 1), LocalDate.of(2026, 6, 30)));
    }

    @Test
    @DisplayName("Isti dan za začetek in konec je dovoljen")
    void istiDanZaZacetekInKonec() {
        assertDoesNotThrow(() -> IzracunStatistike.preveriObdobje(LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 1)));
    }

    private static void preveriNapakoObdobja(LocalDate od, LocalDate doDatuma, String sporocilo) {
        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> IzracunStatistike.preveriObdobje(od, doDatuma));
        assertEquals(HttpStatus.BAD_REQUEST, napaka.getStatusCode());
        assertEquals(sporocilo, napaka.getReason());
    }

    @Test
    @DisplayName("AC4: začetni datum je po končnem datumu - 400")
    void zacetekPoKoncu() {
        preveriNapakoObdobja(LocalDate.of(2026, 6, 30), LocalDate.of(2026, 4, 1), "Začetni datum ne sme biti po končnem.");
    }

    @Test
    @DisplayName("Manjkajoč začetni ali končni datum vrne 400")
    void manjkajocDatum() {
        String sporocilo = "Podati je treba začetni in končni datum.";
        preveriNapakoObdobja(null, LocalDate.of(2026, 6, 1), sporocilo);
        preveriNapakoObdobja(LocalDate.of(2026, 6, 1), null, sporocilo);
        preveriNapakoObdobja(null, null, sporocilo);
    }
}