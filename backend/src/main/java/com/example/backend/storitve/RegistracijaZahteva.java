package com.example.backend.storitve;

import java.util.Locale;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

//body zahteve POST /registracija, vloge namenoma ni, ker si je uporabnik ne sme izbrati sam (AC9)
public record RegistracijaZahteva(

    @NotBlank(message = "Ime je obvezno")
    @Size(max = 80, message = "Ime je lahko dolgo največ 80 znakov")
    @Schema(example = "Luka")
    String ime,

    @NotBlank(message = "Priimek je obvezen")
    @Size(max = 80, message = "Priimek je lahko dolg največ 80 znakov")
    @Schema(example = "Horvat")
    String priimek,

    //vzorec dovoli tudi prazno vrednost, da prazno polje javi samo @NotBlank
    @NotBlank(message = "Uporabniško ime je obvezno")
    @Pattern(regexp = "|[a-z0-9._-]{3,50}",
        message = "Uporabniško ime mora imeti 3 do 50 znakov (črke brez šumnikov, številke, pika, podčrtaj, vezaj)")
    @Schema(example = "luka")
    String uporabniskoIme,

    @NotBlank(message = "E-pošta je obvezna")
    @Email(message = "E-poštni naslov ni veljaven")
    @Size(max = 254, message = "E-poštni naslov je lahko dolg največ 254 znakov")
    @Schema(example = "luka@example.com")
    String email,

    @NotNull(message = "Geslo je obvezno")
    @Size(min = 8, message = "Geslo mora imeti vsaj 8 znakov")
    @Schema(example = "geslo1234")
    String geslo
) {
    //vnos poenotimo pred preverjanjem, zato sta "Ana" in "ana" isto ime; geslo ostane nespremenjeno
    public RegistracijaZahteva {
        ime = odstraniPresledke(ime);
        priimek = odstraniPresledke(priimek);
        uporabniskoIme = vMaleCrke(odstraniPresledke(uporabniskoIme));
        email = vMaleCrke(odstraniPresledke(email));
    }

    private static String odstraniPresledke(String vrednost) {
        return vrednost == null ? null : vrednost.strip();
    }

    private static String vMaleCrke(String vrednost) {
        return vrednost == null ? null : vrednost.toLowerCase(Locale.ROOT);
    }

    //privzeti toString bi izpisal tudi geslo, ki ne sme priti v log
    @Override
    public String toString() {
        return "RegistracijaZahteva[uporabniskoIme=" + uporabniskoIme + "]";
    }
}