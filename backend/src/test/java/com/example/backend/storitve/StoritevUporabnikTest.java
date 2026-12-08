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
import org.junit.jupiter.api.DisplayName;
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

//Avtor testov: Omar Gusmirovic, registracija uporabnika (PU11)
//logika registracije, baza je nadomescena z mock objekti (Mockito), kodirnik gesel je pravi bcrypt
@DisplayName("Registracija: logika storitve (StoritevUporabnik)")
class StoritevUporabnikTest {
    private final UporabnikBaza uporabnikBaza = mock(UporabnikBaza.class);
    private final VlogaBaza vlogaBaza = mock(VlogaBaza.class);
    private final PasswordEncoder kodirnikGesel = new BCryptPasswordEncoder();
    private final StoritevUporabnik storitev = new StoritevUporabnik(uporabnikBaza, vlogaBaza, kodirnikGesel);

    //pred vsakim testom: vloga "Uporabnik" obstaja, shranjevanje pa vrne isti objekt, kot ga dobi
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

    //poklice registracijo in preveri, da se je koncala z napako; napako vrne za nadaljnje preverjanje
    private ResponseStatusException pricakujNapako(String geslo) {
        return assertThrows(ResponseStatusException.class, () -> storitev.registriraj(zahteva(geslo)));
    }

    //pozitiven primer: uporabnik dobi vlogo "Uporabnik", v bazo pa se shrani bcrypt hash namesto gesla
    @Test
    @DisplayName("Uspešna registracija shrani bcrypt hash in vlogo Uporabnik (AC1, AC9)")
    void uspesnaRegistracija() {
        UporabnikOdgovor odgovor = storitev.registriraj(zahteva("geslo1234"));
        assertEquals("luka", odgovor.uporabniskoIme());
        assertEquals("Uporabnik", odgovor.vloga());

        //ArgumentCaptor ujame uporabnika, ki je bil poslan v bazo, da lahko preverimo shranjeni hash
        ArgumentCaptor<Uporabnik> shranjen = ArgumentCaptor.forClass(Uporabnik.class);
        verify(uporabnikBaza).saveAndFlush(shranjen.capture());
        String hash = shranjen.getValue().getGesloHash();
        assertTrue(hash.startsWith("$2a$"));
        assertTrue(kodirnikGesel.matches("geslo1234", hash));
    }

    //negativen primer: zasedeno uporabnisko ime vrne 409, v bazo se ne shrani nic
    @Test
    @DisplayName("Zasedeno uporabniško ime vrne 409 (AC2)")
    void zasedenoUporabniskoIme() {
        when(uporabnikBaza.existsByUporabniskoIme("luka")).thenReturn(true);
        ResponseStatusException napaka = pricakujNapako("geslo1234");
        assertEquals(HttpStatus.CONFLICT, napaka.getStatusCode());
        assertEquals("Uporabniško ime je že zasedeno", napaka.getReason());
        verify(uporabnikBaza, never()).saveAndFlush(any());
    }

    //negativen primer: e-posta je ze v uporabi, vrne 409, v bazo se ne shrani nic
    @Test
    @DisplayName("Zasedena e-pošta vrne 409 (AC3)")
    void zasedenaEposta() {
        when(uporabnikBaza.existsByEmail("luka@example.com")).thenReturn(true);
        ResponseStatusException napaka = pricakujNapako("geslo1234");
        assertEquals(HttpStatus.CONFLICT, napaka.getStatusCode());
        assertEquals("E-poštni naslov je že v uporabi", napaka.getReason());
        verify(uporabnikBaza, never()).saveAndFlush(any());
    }

    //robni primer: dva se hkrati registrirata z istim imenom, preverjanje pri obeh uspe,
    //drugi zapis pa zavrne UNIQUE v bazi; uporabnik mora dobiti 409 in ne 500
    @Test
    @DisplayName("Hkratna registracija z istim imenom vrne 409 namesto 500")
    void hkratnaRegistracijaVrne409() {
        when(uporabnikBaza.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("UNIQUE"));
        assertEquals(HttpStatus.CONFLICT, pricakujNapako("geslo1234").getStatusCode());
    }

    //negativen robni primer: bcrypt uposteva samo prvih 72 bajtov; 37 crk "č" je 74 bajtov (2 bajta na crko)
    @Test
    @DisplayName("Geslo, daljše od 72 bajtov, je zavrnjeno z 400")
    void gesloZVecKot72BajtiJeZavrnjeno() {
        assertEquals(HttpStatus.BAD_REQUEST, pricakujNapako("č".repeat(37)).getStatusCode());
        verify(uporabnikBaza, never()).saveAndFlush(any());
    }

    //pozitiven robni primer: natanko 72 bajtov je se dovoljeno
    @Test
    @DisplayName("Geslo z natanko 72 bajti je sprejeto")
    void gesloZNatanko72BajtiJeSprejeto() {
        assertEquals("luka", storitev.registriraj(zahteva("a".repeat(72))).uporabniskoIme());
    }
}
