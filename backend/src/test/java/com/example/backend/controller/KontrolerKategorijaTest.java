package com.example.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.web.server.ResponseStatusException;

import com.example.backend.entitete.Kategorija;
import com.example.backend.storitve.KategorijaZahteva;
import com.example.backend.storitve.StoritevKategorija;

@WebMvcTest(KontrolerKategorija.class)
@DisplayName("Upravljanje kategorij: HTTP endpointi")
class KontrolerKategorijaTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StoritevKategorija storitevKategorija;

    @Test
    @DisplayName("Dodajanje vrne 201 in nov zapis")
    // Preveri HTTP status in JSON obliko odgovora pri uspešnem dodajanju kategorije.
    void dodajVrne201InKategorijo() throws Exception {
        when(storitevKategorija.dodaj(any(KategorijaZahteva.class)))
            .thenReturn(new Kategorija(7L, "Pekarna"));

        mockMvc.perform(post("/kategorije")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"ime":"Pekarna","nadrejenaId":1}
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(7))
            .andExpect(jsonPath("$.naziv").value("Pekarna"));
    }

    @Test
    @DisplayName("Neveljavno ime vrne 400")
    // Vhodna validacija zavrne zahtevo, storitev za to ni poklicana.
    void neveljavnoImeVrne400() throws Exception {
        mockMvc.perform(post("/kategorije")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"ime":" "}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Ime kategorije mora vsebovati med 2 in 60 znakov."));
        verify(storitevKategorija, never()).dodaj(any());
    }

    @Test
    @DisplayName("Preimenovanje vrne 200 in posodobljeno kategorijo")
    // Preveri uspešen PUT in vrednost imena v odgovoru.
    void preimenovanjeVrne200() throws Exception {
        when(storitevKategorija.preimenuj(org.mockito.ArgumentMatchers.eq(7L), any(KategorijaZahteva.class)))
            .thenReturn(new Kategorija(7L, "Prosti čas"));

        mockMvc.perform(put("/kategorije/7")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"ime":"Prosti čas"}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.naziv").value("Prosti čas"));
    }

    @Test
    @DisplayName("Napaka pri brisanju vrne 409")
    // Preveri, da poslovni konflikt postane HTTP 409 z berljivim sporočilom.
    void konfliktPriBrisanjuSeVrneKot409() throws Exception {
        doThrow(new ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT, "Kategorije ni mogoče izbrisati."))
            .when(storitevKategorija).izbrisi(1L);

        mockMvc.perform(delete("/kategorije/1"))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value("Kategorije ni mogoče izbrisati."));
    }

    @Test
    @DisplayName("Uspešno brisanje vrne 204")
    // Uspešen DELETE ne vrača telesa in pokliče storitev za izbrani ID.
    void uspesnoBrisanjeVrne204() throws Exception {
        mockMvc.perform(delete("/kategorije/1"))
            .andExpect(status().isNoContent());
        verify(storitevKategorija).izbrisi(1L);
    }

    @Test
    @DisplayName("Pregled kategorij vrne 200")
    // GET endpoint ohranja obstoječi pregled šifranta za uporabniški vmesnik.
    void prikazKategorijVrne200() throws Exception {
        when(storitevKategorija.prikaziVse()).thenReturn(List.of(new Kategorija(1L, "Hrana")));

        mockMvc.perform(MockMvcRequestBuilders.get("/kategorije"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].naziv").value("Hrana"));
    }
}
