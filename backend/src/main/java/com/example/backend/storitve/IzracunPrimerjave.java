package com.example.backend.storitve;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class IzracunPrimerjave {
    private static final BigDecimal NIC = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    private IzracunPrimerjave() {}

    public static List<PrimerjavaKategorij> izracunaj(
        List<StatistikaKategorije> statistikaA,
        List<StatistikaKategorije> statistikaB
    ) {
        Map<Long, StatistikaKategorije> kategorijeA = poKategoriji(statistikaA);
        Map<Long, StatistikaKategorije> kategorijeB = poKategoriji(statistikaB);
        LinkedHashSet<Long> kategorijaIds = new LinkedHashSet<>(kategorijeA.keySet());
        kategorijaIds.addAll(kategorijeB.keySet());

        List<PrimerjavaKategorij> primerjava = new ArrayList<>();
        for (Long kategorijaId : kategorijaIds) {
            StatistikaKategorije vrsticaA = kategorijeA.get(kategorijaId);
            StatistikaKategorije vrsticaB = kategorijeB.get(kategorijaId);
            BigDecimal znesekA = znesek(vrsticaA);
            BigDecimal znesekB = znesek(vrsticaB);
            BigDecimal razlika = znesekB.subtract(znesekA).setScale(2, RoundingMode.HALF_UP);
            BigDecimal sprememba = znesekA.signum() == 0
                ? null
                : razlika.multiply(BigDecimal.valueOf(100))
                    .divide(znesekA, 1, RoundingMode.HALF_UP);
            String naziv = vrsticaA != null ? vrsticaA.kategorija() : vrsticaB.kategorija();
            primerjava.add(new PrimerjavaKategorij(kategorijaId, naziv, znesekA, znesekB, razlika, sprememba));
        }

        primerjava.sort(Comparator
            .comparing((PrimerjavaKategorij vrstica) -> vrstica.razlika().abs())
            .reversed()
            .thenComparing(PrimerjavaKategorij::kategorija));
        return primerjava;
    }

    public static YearMonth preberiMesec(String vrednost, String imeParametra) {
        if (vrednost == null || !vrednost.matches("\\d{4}-\\d{2}")) {
            throw napaka("Parameter '" + imeParametra + "' mora biti v obliki YYYY-MM.");
        }
        try {
            return YearMonth.parse(vrednost);
        } catch (DateTimeParseException izjema) {
            throw napaka("Parameter '" + imeParametra + "' mora biti veljaven mesec v obliki YYYY-MM.");
        }
    }

    public static void preveriRazlicnaMeseca(YearMonth mesecA, YearMonth mesecB) {
        if (mesecA.equals(mesecB)) {
            throw napaka("Izberite dva različna meseca.");
        }
    }

    private static Map<Long, StatistikaKategorije> poKategoriji(List<StatistikaKategorije> statistika) {
        Map<Long, StatistikaKategorije> rezultat = new HashMap<>();
        for (StatistikaKategorije vrstica : statistika) {
            rezultat.put(vrstica.kategorijaId(), vrstica);
        }
        return rezultat;
    }

    private static BigDecimal znesek(StatistikaKategorije vrstica) {
        return vrstica == null ? NIC : vrstica.vsota().setScale(2, RoundingMode.HALF_UP);
    }

    private static ResponseStatusException napaka(String sporocilo) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, sporocilo);
    }
}
