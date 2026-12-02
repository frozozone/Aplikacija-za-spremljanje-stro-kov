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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.backend.entitete.Kategorija;
import com.example.backend.entitete.KategorijaBaza;
import com.example.backend.entitete.StrosekBaza;

@ExtendWith(MockitoExtension.class)
class StoritevKategorijaTest {
    @Mock
    private KategorijaBaza kategorijaBaza;

    @Mock
    private StrosekBaza strosekBaza;

    @InjectMocks
    private StoritevKategorija storitev;

    @Test
    void dodajObrezeImeInShraniGlavnoKategorijo() {
        when(kategorijaBaza.existsByNazivIgnoreCase("Tehnologija")).thenReturn(false);
        when(kategorijaBaza.save(any(Kategorija.class))).thenAnswer(klic -> klic.getArgument(0));

        Kategorija kategorija = storitev.dodaj(new KategorijaZahteva(" Tehnologija ", null));

        assertEquals("Tehnologija", kategorija.getNaziv());
        assertNull(kategorija.getNadrejena());
        verify(kategorijaBaza).save(kategorija);
    }

    @Test
    void dodajZavrnePodvojenoImeNeGledeNaVelikostCrk() {
        when(kategorijaBaza.existsByNazivIgnoreCase("prevoz")).thenReturn(true);

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
            () -> storitev.dodaj(new KategorijaZahteva("prevoz", null)));

        assertEquals(HttpStatus.CONFLICT, napaka.getStatusCode());
        assertEquals("Kategorija s tem imenom že obstaja.", napaka.getReason());
        verify(kategorijaBaza, never()).save(any());
    }

    @Test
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

    private Kategorija novaKategorija(Long id, String naziv) {
        return new Kategorija(id, naziv);
    }
}
