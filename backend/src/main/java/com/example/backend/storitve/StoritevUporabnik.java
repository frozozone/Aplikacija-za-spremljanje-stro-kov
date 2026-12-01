package com.example.backend.storitve;

import java.nio.charset.StandardCharsets;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.backend.entitete.Uporabnik;
import com.example.backend.entitete.UporabnikBaza;
import com.example.backend.entitete.Vloga;
import com.example.backend.entitete.VlogaBaza;

//logika za uporabniske racune (registracija)
@Service
public class StoritevUporabnik {
    private static final String PRIVZETA_VLOGA = "Uporabnik";
    private static final int NAJVEC_BAJTOV_GESLA = 72; //bcrypt uposteva samo prvih 72 bajtov

    private final UporabnikBaza uporabnikBaza;
    private final VlogaBaza vlogaBaza;
    private final PasswordEncoder kodirnikGesel;

    public StoritevUporabnik(UporabnikBaza uporabnikBaza, VlogaBaza vlogaBaza, PasswordEncoder kodirnikGesel) {
        this.uporabnikBaza = uporabnikBaza;
        this.vlogaBaza = vlogaBaza;
        this.kodirnikGesel = kodirnikGesel;
    }

    //ustvari nov racun z vlogo Uporabnik (POST /registracija)
    public UporabnikOdgovor registriraj(RegistracijaZahteva zahteva) {
        preveriDolzinoGesla(zahteva.geslo());
        preveriZasedenost(zahteva);
        Uporabnik shranjen = shrani(novUporabnik(zahteva));
        return UporabnikOdgovor.ustvariIz(shranjen);
    }

    //sumniki zasedejo 2 bajta, zato @Size (steje znake) tukaj ni dovolj
    private void preveriDolzinoGesla(String geslo) {
        if (geslo.getBytes(StandardCharsets.UTF_8).length > NAJVEC_BAJTOV_GESLA) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Geslo je predolgo");
        }
    }

    private void preveriZasedenost(RegistracijaZahteva zahteva) {
        if (uporabnikBaza.existsByUporabniskoIme(zahteva.uporabniskoIme())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Uporabniško ime je že zasedeno");
        }
        if (uporabnikBaza.existsByEmail(zahteva.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-poštni naslov je že v uporabi");
        }
    }

    private Uporabnik novUporabnik(RegistracijaZahteva zahteva) {
        Uporabnik uporabnik = new Uporabnik();
        uporabnik.setIme(zahteva.ime());
        uporabnik.setPriimek(zahteva.priimek());
        uporabnik.setUporabniskoIme(zahteva.uporabniskoIme());
        uporabnik.setEmail(zahteva.email());
        uporabnik.setGesloHash(kodirnikGesel.encode(zahteva.geslo()));
        uporabnik.setVloga(poisciPrivzetoVlogo());
        return uporabnik;
    }

    private Vloga poisciPrivzetoVlogo() {
        return vlogaBaza.findByNaziv(PRIVZETA_VLOGA)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                "Vloga '" + PRIVZETA_VLOGA + "' ne obstaja v bazi"));
    }

    //ce se dva hkrati registrirata z istim imenom, drugega zavrne sele UNIQUE v bazi
    private Uporabnik shrani(Uporabnik uporabnik) {
        try {
            return uporabnikBaza.saveAndFlush(uporabnik);
        } catch (DataIntegrityViolationException napaka) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "Uporabniško ime ali e-poštni naslov je že v uporabi", napaka);
        }
    }
}