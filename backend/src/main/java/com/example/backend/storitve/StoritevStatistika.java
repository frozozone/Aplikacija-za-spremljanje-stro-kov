package com.example.backend.storitve;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.backend.entitete.StrosekBaza;
import com.example.backend.entitete.Uporabnik;
import com.example.backend.entitete.UporabnikBaza;
import com.example.backend.entitete.VsotaPoKategoriji;
import com.example.backend.entitete.VsotaPoMesecu;

//zbere stroske uporabnika za izbran mesec in jih preda izracunu (tukaj ni racunanja, da ostane izracun locen in testabilen)
@Service
public class StoritevStatistika {
    private final StrosekBaza strosekBaza;
    private final UporabnikBaza uporabnikBaza;

    //ko bo narejena prijava, uporabi prijavljenega uporabnika namesto privzetega
    @Value("${aplikacija.privzeti-uporabnik}") //uporabnisko ime iz application.properties (ana)
    private String privzetiUporabnik;

    public StoritevStatistika(StrosekBaza strosekBaza, UporabnikBaza uporabnikBaza) {
        this.strosekBaza = strosekBaza;
        this.uporabnikBaza = uporabnikBaza;
    }

    //leto in mesec sta lahko null (potem velja tekoci mesec), neveljavna kombinacija vrne napako 400
    public List<StatistikaKategorije> izracunaj(Integer leto, Integer mesec) {
        YearMonth izbraniMesec = IzracunStatistike.izberiMesec(leto, mesec, YearMonth.now());
        Uporabnik uporabnik = poisciPrivzetegaUporabnika();
        List<VsotaPoKategoriji> vsote = strosekBaza.vsotaPoKategorijah(
                uporabnik.getId(), izbraniMesec.atDay(1), izbraniMesec.atEndOfMonth());
        return IzracunStatistike.izracunaj(vsote);
    }

        //skupna poraba po mesecih izbranega leta, leto je lahko null (potem velja tekoce)
    public StatistikaMesecev izracunajMesece(Integer leto) {
        int izbranoLeto = IzracunMesecev.izberiLeto(leto, LocalDate.now().getYear());
        Uporabnik uporabnik = poisciPrivzetegaUporabnika();
        List<VsotaPoMesecu> vrstice = strosekBaza.vsotaPoMesecih(
                uporabnik.getId(), LocalDate.of(izbranoLeto, 1, 1), LocalDate.of(izbranoLeto, 12, 31));
        return IzracunMesecev.izracunaj(vrstice);
    }

    //poraba za poljubno obdobje (oba robna dneva vkljucena), nov izracun ni potreben
    public List<StatistikaKategorije> izracunajObdobje(LocalDate od, LocalDate doDatuma) {
        IzracunStatistike.preveriObdobje(od, doDatuma);
        Uporabnik uporabnik = poisciPrivzetegaUporabnika();
        List<VsotaPoKategoriji> vsote = strosekBaza.vsotaPoKategorijah(uporabnik.getId(), od, doDatuma);
        return IzracunStatistike.izracunaj(vsote);
    }

    public List<PrimerjavaKategorij> primerjaj(String mesecA, String mesecB) {
        YearMonth obdobjeA = IzracunPrimerjave.preberiMesec(mesecA, "mesecA");
        YearMonth obdobjeB = IzracunPrimerjave.preberiMesec(mesecB, "mesecB");
        IzracunPrimerjave.preveriRazlicnaMeseca(obdobjeA, obdobjeB);

        Uporabnik uporabnik = poisciPrivzetegaUporabnika();
        List<StatistikaKategorije> statistikaA = pridobiZaMesec(uporabnik.getId(), obdobjeA);
        List<StatistikaKategorije> statistikaB = pridobiZaMesec(uporabnik.getId(), obdobjeB);
        return IzracunPrimerjave.izracunaj(statistikaA, statistikaB);
    }

    private List<StatistikaKategorije> pridobiZaMesec(Long uporabnikId, YearMonth mesec) {
        List<VsotaPoKategoriji> vsote = strosekBaza.vsotaPoKategorijah(
            uporabnikId, mesec.atDay(1), mesec.atEndOfMonth());
        return IzracunStatistike.izracunaj(vsote);
    }

    private Uporabnik poisciPrivzetegaUporabnika() {
        return uporabnikBaza.findByUporabniskoIme(privzetiUporabnik)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                        "Privzeti uporabnik '" + privzetiUporabnik + "' ne obstaja v bazi (nastavitev aplikacija.privzeti-uporabnik)"));
    }
}