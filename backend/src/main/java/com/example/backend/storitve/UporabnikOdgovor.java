package com.example.backend.storitve;

import com.example.backend.entitete.Uporabnik;

//podatki o uporabniku, ki jih dobi frontend, brez gesla in hasha
public record UporabnikOdgovor(
    Long id,
    String uporabniskoIme,
    String email,
    String ime,
    String priimek,
    String vloga
) {
    public static UporabnikOdgovor ustvariIz(Uporabnik uporabnik) {
        return new UporabnikOdgovor(
            uporabnik.getId(),
            uporabnik.getUporabniskoIme(),
            uporabnik.getEmail(),
            uporabnik.getIme(),
            uporabnik.getPriimek(),
            uporabnik.getVloga().getNaziv()
        );
    }
}