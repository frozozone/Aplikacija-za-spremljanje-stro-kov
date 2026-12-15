package com.example.backend.storitve;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.backend.entitete.VsotaPoKategoriji;

//racuna statistiko porabe po kategorijah in preverja izbran mesec (izracun brez baze, da ga je lahko testirati)
public final class IzracunStatistike {
    static final int NAJMANJSE_LETO = 2000;
    static final int NAJVECJE_LETO = 2100;

    private IzracunStatistike() {} //samo staticne metode, objektov ne ustvarjamo

    //iz parametrov zahtevka doloci mesec: brez parametrov je to tekoci mesec, drugace morata biti podana oba in veljavna; napaka je 400, sporocilo pokaze ObravnavaNapak v obliki {"message": "..."}
    public static YearMonth izberiMesec(Integer leto, Integer mesec, YearMonth tekociMesec) {
        if (leto == null && mesec == null) {
            return tekociMesec;
        }
        if (leto == null || mesec == null) {
            throw napaka("Podati je treba leto in mesec skupaj (ali nobenega od njiju)");
        }
        if (leto < NAJMANJSE_LETO || leto > NAJVECJE_LETO) {
            throw napaka("Leto mora biti med " + NAJMANJSE_LETO + " in " + NAJVECJE_LETO);
        }
        if (mesec < 1 || mesec > 12) {
            throw napaka("Mesec mora biti med 1 in 12");
        }
        return YearMonth.of(leto, mesec);
    }

    //preveri obdobje od-do (oba datuma vkljucena): manjkajoc datum ali zacetek po koncu je napaka 400; isti dan za zacetek in konec je dovoljen
    public static void preveriObdobje(LocalDate od, LocalDate doDatuma) {
        if (od == null || doDatuma == null) {
            throw napaka("Podati je treba začetni in končni datum.");
        }
        if (od.isAfter(doDatuma)) {
            throw napaka("Začetni datum ne sme biti po končnem.");
        }
    }

    //vsote podkategorij pristeje glavni kategoriji, izracuna odstotke in uredi od najvecje do najmanjse porabe; prazen seznam pomeni, da v mesecu ni stroskov
    public static List<StatistikaKategorije> izracunaj(List<VsotaPoKategoriji> vrstice) {
        Map<Long, String> nazivi = new HashMap<>(); //id glavne kategorije -> naziv
        Map<Long, BigDecimal> vsote = new HashMap<>(); //id glavne kategorije -> vsota z vsemi podkategorijami
        for (VsotaPoKategoriji vrstica : vrstice) {
            boolean jePodkategorija = vrstica.nadrejenaId() != null;
            Long glavnaId = jePodkategorija ? vrstica.nadrejenaId() : vrstica.kategorijaId();
            String glavnaNaziv = jePodkategorija ? vrstica.nadrejena() : vrstica.kategorija();
            nazivi.putIfAbsent(glavnaId, glavnaNaziv);
            vsote.merge(glavnaId, vrstica.vsota(), BigDecimal::add);
        }

        BigDecimal skupaj = vsote.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        if (skupaj.signum() <= 0) {
            return List.of(); //nic porabe (ali prazen seznam), brez deljenja z 0
        }

        List<StatistikaKategorije> statistika = new ArrayList<>();
        for (Map.Entry<Long, BigDecimal> vnos : vsote.entrySet()) {
            BigDecimal vsota = vnos.getValue();
            //odstotek zaokrozimo na 1 decimalko, zato se vsi odstotki lahko ne sestejejo natanko v 100
            BigDecimal odstotek = vsota.multiply(BigDecimal.valueOf(100)).divide(skupaj, 1, RoundingMode.HALF_UP);
            statistika.add(new StatistikaKategorije(vnos.getKey(), nazivi.get(vnos.getKey()), vsota.setScale(2, RoundingMode.HALF_UP), odstotek));
        }
        //pri enaki vsoti po nazivu, da je vrstni red vedno enak
        statistika.sort(Comparator.comparing(StatistikaKategorije::vsota).reversed()
                .thenComparing(StatistikaKategorije::kategorija));
        return statistika;
    }

    private static ResponseStatusException napaka(String sporocilo) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, sporocilo);
    }
}