package com.example.backend.storitve;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.example.backend.entitete.Uporabnik;
import com.example.backend.entitete.UporabnikBaza;
import com.example.backend.entitete.Vloga;
import com.example.backend.entitete.VlogaBaza;

//logika registracije, baza je nadomescena z mock objekti
class StoritevUporabnikTest {
    private final UporabnikBaza uporabnikBaza = mock(UporabnikBaza.class);
    private final VlogaBaza vlogaBaza = mock(VlogaBaza.class);
    private final PasswordEncoder kodirnikGesel = new BCryptPasswordEncoder();
    private final StoritevUporabnik storitev = new StoritevUporabnik(uporabnikBaza, vlogaBaza, kodirnikGesel);

    @BeforeEach
    void pripraviBazo() {
        Vloga vloga = new Vloga();
        vloga.setNaziv("Uporabnik");
        when(vlogaBaza.findByNaziv("Uporabnik")).thenReturn(Optional.of(vloga));
        when(uporabnikBaza.saveAndFlush(any())).thenAnswer(klic -> klic.getArgument(0));
    }

    private static RegistracijaZahteva zahteva(String geslo) {
        return new RegistracijaZahteva("Luka", "Horvat", "luka", "luka@example.com", geslo);
    }

    private ResponseStatusException pricakujNapako(String geslo) {
        return assertThrows(ResponseStatusException.class, () -> storitev.registriraj(zahteva(geslo)));
    }

    @Test
    void uspesnaRegistracija() { //AC1, AC9
        UporabnikOdgovor odgovor = storitev.registriraj(zahteva("geslo1234"));
        assertEquals("luka", odgovor.uporabniskoIme());
        assertEquals("Uporabnik", odgovor.vloga());

        ArgumentCaptor<Uporabnik> shranjen = ArgumentCaptor.forClass(Uporabnik.class);
        verify(uporabnikBaza).saveAndFlush(shranjen.capture());
        String hash = shranjen.getValue().getGesloHash();
        assertTrue(hash.startsWith("$2a$"));
        assertTrue(kodirnikGesel.matches("geslo1234", hash));
    }

    @Test
    void zasedenoUporabniskoIme() { //AC2
        when(uporabnikBaza.existsByUporabniskoIme("luka")).thenReturn(true);
        ResponseStatusException napaka = pricakujNapako("geslo1234");
        assertEquals(HttpStatus.CONFLICT, napaka.getStatusCode());
        assertEquals("Uporabniško ime je že zasedeno", napaka.getReason());
        verify(uporabnikBaza, never()).saveAndFlush(any());
    }

    @Test
    void zasedenaEposta() { //AC3
        when(uporabnikBaza.existsByEmail("luka@example.com")).thenReturn(true);
        ResponseStatusException napaka = pricakujNapako("geslo1234");
        assertEquals(HttpStatus.CONFLICT, napaka.getStatusCode());
        assertEquals("E-poštni naslov je že v uporabi", napaka.getReason());
        verify(uporabnikBaza, never()).saveAndFlush(any());
    }

    @Test
    void hkratnaRegistracijaVrne409() { //preverjanje uspe, zapis pa zavrne UNIQUE v bazi
        when(uporabnikBaza.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("UNIQUE"));
        assertEquals(HttpStatus.CONFLICT, pricakujNapako("geslo1234").getStatusCode());
    }

    @Test
    void gesloZVecKot72BajtiJeZavrnjeno() { //37 crk "č" je 74 bajtov
        assertEquals(HttpStatus.BAD_REQUEST, pricakujNapako("č".repeat(37)).getStatusCode());
        verify(uporabnikBaza, never()).saveAndFlush(any());
    }

    @Test
    void gesloZNatanko72BajtiJeSprejeto() {
        assertEquals("luka", storitev.registriraj(zahteva("a".repeat(72))).uporabniskoIme());
    }
}
