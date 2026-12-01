package com.example.backend.storitve;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

//preverjanje vnosa brez baze in brez zagona aplikacije
class RegistracijaZahtevaTest {
    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    private static RegistracijaZahteva zahteva(String ime, String uporabniskoIme, String email, String geslo) {
        return new RegistracijaZahteva(ime, "Horvat", uporabniskoIme, email, geslo);
    }

    private static List<String> sporocila(RegistracijaZahteva zahteva) {
        return VALIDATOR.validate(zahteva).stream().map(ConstraintViolation::getMessage).toList();
    }

    @Test
    void veljavenVnosNimaNapak() { //AC1
        assertEquals(List.of(), sporocila(zahteva("Luka", "luka", "luka@example.com", "geslo1234")));
    }

    @Test
    void imeInEpostaSePretvoritaVMaleCrke() { //AC2, AC3
        RegistracijaZahteva zahteva = zahteva(" Luka ", " Ana ", " ANA@example.com ", "geslo1234");
        assertEquals("Luka", zahteva.ime());
        assertEquals("ana", zahteva.uporabniskoIme());
        assertEquals("ana@example.com", zahteva.email());
    }

    @Test
    void presledkiVGesluOstanejo() {
        assertEquals(" geslo1234 ", zahteva("Luka", "luka", "luka@example.com", " geslo1234 ").geslo());
    }

    @Test
    void prekratkoGeslo() { //AC4
        assertEquals(List.of("Geslo mora imeti vsaj 8 znakov"),
            sporocila(zahteva("Luka", "luka", "luka@example.com", "abc1234")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void manjkajoceIme(String ime) { //AC6
        assertEquals(List.of("Ime je obvezno"), sporocila(zahteva(ime, "luka", "luka@example.com", "geslo1234")));
    }

    @Test
    void neveljavnaEposta() { //AC7
        assertEquals(List.of("E-poštni naslov ni veljaven"), sporocila(zahteva("Luka", "luka", "luka@", "geslo1234")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"lu ka", "lu", "špela"})
    void neveljavnoUporabniskoIme(String uporabniskoIme) { //AC8
        assertEquals(
            List.of("Uporabniško ime mora imeti 3 do 50 znakov (črke brez šumnikov, številke, pika, podčrtaj, vezaj)"),
            sporocila(zahteva("Luka", uporabniskoIme, "luka@example.com", "geslo1234")));
    }

    @Test
    void praznoUporabniskoImeJaviSamoEnoNapako() {
        assertEquals(List.of("Uporabniško ime je obvezno"),
            sporocila(zahteva("Luka", "", "luka@example.com", "geslo1234")));
    }

    @Test
    void toStringNeIzpiseGesla() {
        assertFalse(zahteva("Luka", "luka", "luka@example.com", "geslo1234").toString().contains("geslo1234"));
    }
}
