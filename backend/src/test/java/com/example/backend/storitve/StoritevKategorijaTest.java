package com.example.backend.storitve;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.backend.entitete.Kategorija;
import com.example.backend.entitete.KategorijaBaza;
import com.example.backend.entitete.StrosekBaza;

@ExtendWith(MockitoExtension.class)
@DisplayName("Upravljanje kategorij: poslovna logika")
class StoritevKategorijaTest {
    @Mock
    private KategorijaBaza kategorijaBaza;

    @Mock
    private StrosekBaza strosekBaza;

    @InjectMocks
    private StoritevKategorija storitev;

    @Test
    @DisplayName("Dodajanje obreže ime glavne kategorije")
    // Preveri, da se odvečni presledki odstranijo pred shranjevanjem nove glavne kategorije.
    void dodajObrezeImeInShraniGlavnoKategorijo() {
        when(kategorijaBaza.existsByNazivIgnoreCase("Tehnologija")).thenReturn(false);
        when(kategorijaBaza.save(any(Kategorija.class))).thenAnswer(klic -> klic.getArgument(0));

        Kategorija kategorija = storitev.dodaj(new KategorijaZahteva(" Tehnologija ", null));

        assertEquals("Tehnologija", kategorija.getNaziv());
        assertNull(kategorija.getNadrejena());
        verify(kategorijaBaza).save(kategorija);
    }

    @Test
    @DisplayName("Podvojeno ime pri dodajanju vrne konflikt")
    // Imena so unikatna ne glede na velikost črk; ob konfliktu se nov zapis ne shrani.
    void dodajZavrnePodvojenoImeNeGledeNaVelikostCrk() {
        when(kategorijaBaza.existsByNazivIgnoreCase("prevoz")).thenReturn(true);

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
            () -> storitev.dodaj(new KategorijaZahteva("prevoz", null)));

        assertEquals(HttpStatus.CONFLICT, napaka.getStatusCode());
        assertEquals("Kategorija s tem imenom že obstaja.", napaka.getReason());
        verify(kategorijaBaza, never()).save(any());
    }

    @Test
    @DisplayName("Preimenovanje ohrani nadrejeno kategorijo")
    // Preveri spremembo imena, ne da bi se spremenila hierarhija kategorije.
    void preimenujShraniNovoImeInOhraniNadrejenoKategorijo() {
        Kategorija glavna = novaKategorija(1L, "Zabava");
        when(kategorijaBaza.findById(1L)).thenReturn(Optional.of(glavna));
        when(kategorijaBaza.existsByNazivIgnoreCaseAndIdNot("Prosti čas", 1L)).thenReturn(false);
        when(kategorijaBaza.save(any(Kategorija.class))).thenAnswer(klic -> klic.getArgument(0));

        Kategorija posodobljena = storitev.preimenuj(1L, new KategorijaZahteva("Prosti čas", null));

        assertEquals("Prosti čas", posodobljena.getNaziv());
        assertNull(posodobljena.getNadrejena());
        verify(kategorijaBaza).save(glavna);
    }

    @Test
    @DisplayName("Dodajanje podkategorije pod podkategorijo vrne napako")
    // Hierarhija je omejena na dva nivoja, zato podkategorija ne more biti nadrejena.
    void dodajNeDovoliPodkategorijePodPodkategorijo() {
        Kategorija nadrejena = novaKategorija(2L, "Trgovina");
        nadrejena.setNadrejena(novaKategorija(1L, "Hrana"));
        when(kategorijaBaza.existsByNazivIgnoreCase("Drogerija")).thenReturn(false);
        when(kategorijaBaza.findById(2L)).thenReturn(Optional.of(nadrejena));

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
            () -> storitev.dodaj(new KategorijaZahteva("Drogerija", 2L)));

        assertEquals(HttpStatus.BAD_REQUEST, napaka.getStatusCode());
        verify(kategorijaBaza, never()).save(any());
    }

    @Test
    @DisplayName("Brisanje kategorije z uporabo v stroških podkategorije vrne konflikt")
    // Tudi stroški v podkategorijah preprečijo brisanje glavne kategorije.
    void izbrisiZavrneKategorijoKiSeUporabljaVStroskuPodkategorije() {
        Kategorija glavna = novaKategorija(1L, "Hrana");
        Kategorija podkategorija = novaKategorija(2L, "Trgovina");
        podkategorija.setNadrejena(glavna);
        when(kategorijaBaza.findById(1L)).thenReturn(Optional.of(glavna));
        when(kategorijaBaza.findAllByOrderByNazivAsc()).thenReturn(List.of(glavna, podkategorija));
        when(strosekBaza.existsByKategorija_Id(1L)).thenReturn(false);
        when(strosekBaza.existsByKategorija_Id(2L)).thenReturn(true);

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class, () -> storitev.izbrisi(1L));

        assertEquals(HttpStatus.CONFLICT, napaka.getStatusCode());
        assertEquals("Kategorije ni mogoče izbrisati, ker se uporablja pri zabeleženih stroških.", napaka.getReason());
        verify(kategorijaBaza, never()).delete(any());
    }

    @Test
    @DisplayName("Brisanje glavne kategorije s podkategorijami vrne konflikt")
    // Glavna kategorija se ne izbriše, dokler ima podkategorije.
    void izbrisiZavrneGlavnoKategorijoKiImaPodkategorije() {
        Kategorija glavna = novaKategorija(1L, "Izobraževanje");
        Kategorija podkategorija = novaKategorija(2L, "Knjige");
        podkategorija.setNadrejena(glavna);
        when(kategorijaBaza.findById(1L)).thenReturn(Optional.of(glavna));
        when(kategorijaBaza.findAllByOrderByNazivAsc()).thenReturn(List.of(glavna, podkategorija));
        when(strosekBaza.existsByKategorija_Id(1L)).thenReturn(false);
        when(strosekBaza.existsByKategorija_Id(2L)).thenReturn(false);

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class, () -> storitev.izbrisi(1L));

        assertEquals(HttpStatus.CONFLICT, napaka.getStatusCode());
        assertEquals("Kategorije ni mogoče izbrisati, ker vsebuje podkategorije. Najprej izbrišite podkategorije.", napaka.getReason());
        verify(kategorijaBaza, never()).delete(any());
    }

    @Test
    @DisplayName("Dodajanje kategorije pod glavno kategorijo shrani povezavo")
    // Pozitiven primer dodajanja podkategorije, ki ohrani izbrano nadrejeno kategorijo.
    void dodajPodkategorijoPodObstojecoGlavnoKategorijo() {
        Kategorija glavna = novaKategorija(1L, "Hrana");
        when(kategorijaBaza.existsByNazivIgnoreCase("Pekarna")).thenReturn(false);
        when(kategorijaBaza.findById(1L)).thenReturn(Optional.of(glavna));
        when(kategorijaBaza.save(any(Kategorija.class))).thenAnswer(klic -> klic.getArgument(0));

        Kategorija podkategorija = storitev.dodaj(new KategorijaZahteva("Pekarna", 1L));

        assertEquals("Pekarna", podkategorija.getNaziv());
        assertEquals(glavna, podkategorija.getNadrejena());
        verify(kategorijaBaza).save(podkategorija);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "A"})
    @DisplayName("Prazno ali prekratko ime kategorije vrne napako")
    // Neveljavno ime ne sme doseči repozitorija, ki shranjuje kategorije.
    void neveljavnoImeZavrneDodajanje(String ime) {
        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
            () -> storitev.dodaj(new KategorijaZahteva(ime, null)));

        assertEquals(HttpStatus.BAD_REQUEST, napaka.getStatusCode());
        assertEquals("Ime kategorije mora vsebovati med 2 in 60 znakov.", napaka.getReason());
        verify(kategorijaBaza, never()).save(any());
    }

    @Test
    @DisplayName("Dodajanje s podanim neobstoječim nadrejenim ID-jem vrne 404")
    // ID nadrejene kategorije mora kazati na obstoječ zapis.
    void neobstojecaNadrejenaKategorijaVrne404() {
        when(kategorijaBaza.existsByNazivIgnoreCase("Pekarna")).thenReturn(false);
        when(kategorijaBaza.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
            () -> storitev.dodaj(new KategorijaZahteva("Pekarna", 99L)));

        assertEquals(HttpStatus.NOT_FOUND, napaka.getStatusCode());
        verify(kategorijaBaza, never()).save(any());
    }

    @Test
    @DisplayName("Brisanje neuporabljene podkategorije uspe")
    // Kategorijo brez stroškov in podkategorij je mogoče varno odstraniti.
    void izbrisiNeuporabljenoKategorijo() {
        Kategorija kategorija = novaKategorija(4L, "Testna kategorija");
        when(kategorijaBaza.findById(4L)).thenReturn(Optional.of(kategorija));
        when(kategorijaBaza.findAllByOrderByNazivAsc()).thenReturn(List.of(kategorija));
        when(strosekBaza.existsByKategorija_Id(4L)).thenReturn(false);

        storitev.izbrisi(4L);

        verify(kategorijaBaza).delete(kategorija);
    }

    private Kategorija novaKategorija(Long id, String naziv) {
        return new Kategorija(id, naziv);
    }
}
