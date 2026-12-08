package com.example.backend.storitve;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

//Avtor testov: Omar Gusmirovic, registracija uporabnika (PU11)
//preverjanje vnosa brez baze in brez zagona aplikacije: validator rocno preveri anotacije
//(@NotBlank, @Email, @Pattern, @Size) na RegistracijaZahteva in vrne sporocila napak
@DisplayName("Registracija: preverjanje vnosa (RegistracijaZahteva)")
class RegistracijaZahtevaTest {
    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    //veljavna zahteva, v kateri testi spreminjajo samo polja, ki jih preverjajo
    private static RegistracijaZahteva zahteva(String ime, String uporabniskoIme, String email, String geslo) {
        return new RegistracijaZahteva(ime, "Horvat", uporabniskoIme, email, geslo);
    }

    //vrne seznam sporocil napak (prazen seznam pomeni, da je vnos veljaven)
    private static List<String> sporocila(RegistracijaZahteva zahteva) {
        return VALIDATOR.validate(zahteva).stream().map(ConstraintViolation::getMessage).toList();
    }

    //pozitiven primer: pravilno izpolnjen obrazec ne sme javiti nobene napake
    @Test
    @DisplayName("Veljaven vnos nima napak (AC1)")
    void veljavenVnosNimaNapak() {
        assertEquals(List.of(), sporocila(zahteva("Luka", "luka", "luka@example.com", "geslo1234")));
    }

    //presledki na zacetku in koncu se odstranijo, uporabnisko ime in e-posta gresta v male crke,
    //zato "Ana" in "ana" ne moreta biti dva razlicna racuna
    @Test
    @DisplayName("Uporabniško ime in e-pošta se pretvorita v male črke (AC2, AC3)")
    void imeInEpostaSePretvoritaVMaleCrke() {
        RegistracijaZahteva zahteva = zahteva(" Luka ", " Ana ", " ANA@example.com ", "geslo1234");
        assertEquals("Luka", zahteva.ime());
        assertEquals("ana", zahteva.uporabniskoIme());
        assertEquals("ana@example.com", zahteva.email());
    }

    //geslo se ne sme spreminjati, sicer se uporabnik kasneje ne bi mogel prijaviti s tem, kar je vpisal
    @Test
    @DisplayName("Presledki v geslu ostanejo nespremenjeni")
    void presledkiVGesluOstanejo() {
        assertEquals(" geslo1234 ", zahteva("Luka", "luka", "luka@example.com", " geslo1234 ").geslo());
    }

    //negativen primer: 7 znakov je en znak premalo
    @Test
    @DisplayName("Prekratko geslo vrne napako (AC4)")
    void prekratkoGeslo() {
        assertEquals(List.of("Geslo mora imeti vsaj 8 znakov"),
            sporocila(zahteva("Luka", "luka", "luka@example.com", "abc1234")));
    }

    //negativen primer: prazno ime in ime iz samih presledkov morata javiti isto napako
    @ParameterizedTest(name = "ime = \"{0}\"")
    @ValueSource(strings = {"", "   "})
    @DisplayName("Manjkajoče ime vrne napako (AC6)")
    void manjkajoceIme(String ime) {
        assertEquals(List.of("Ime je obvezno"), sporocila(zahteva(ime, "luka", "luka@example.com", "geslo1234")));
    }

    //negativen primer: naslov brez domene ni veljaven
    @Test
    @DisplayName("Neveljavna e-pošta vrne napako (AC7)")
    void neveljavnaEposta() {
        assertEquals(List.of("E-poštni naslov ni veljaven"), sporocila(zahteva("Luka", "luka", "luka@", "geslo1234")));
    }

    //negativni primeri: presledek v imenu, prekratko ime (2 znaka) in sumnik
    @ParameterizedTest(name = "uporabniško ime = \"{0}\"")
    @ValueSource(strings = {"lu ka", "lu", "špela"})
    @DisplayName("Neveljavno uporabniško ime vrne napako (AC8)")
    void neveljavnoUporabniskoIme(String uporabniskoIme) {
        assertEquals(
            List.of("Uporabniško ime mora imeti 3 do 50 znakov (črke brez šumnikov, številke, pika, podčrtaj, vezaj)"),
            sporocila(zahteva("Luka", uporabniskoIme, "luka@example.com", "geslo1234")));
    }

    //prazno polje mora javiti samo "je obvezno", ne pa se napake o obliki imena
    @Test
    @DisplayName("Prazno uporabniško ime javi samo eno napako")
    void praznoUporabniskoImeJaviSamoEnoNapako() {
        assertEquals(List.of("Uporabniško ime je obvezno"),
            sporocila(zahteva("Luka", "", "luka@example.com", "geslo1234")));
    }

    //varnost: privzeti toString zapisa bi izpisal vsa polja, tudi geslo, ki bi tako lahko prislo v log
    @Test
    @DisplayName("toString ne izpiše gesla")
    void toStringNeIzpiseGesla() {
        assertFalse(zahteva("Luka", "luka", "luka@example.com", "geslo1234").toString().contains("geslo1234"));
    }
}
