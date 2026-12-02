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

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import com.example.backend.entitete.Kategorija;
import com.example.backend.storitve.KategorijaZahteva;
import com.example.backend.storitve.StoritevKategorija;

@WebMvcTest(KontrolerKategorija.class)
class KontrolerKategorijaTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StoritevKategorija storitevKategorija;

    @Test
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
    void konfliktPriBrisanjuSeVrneKot409() throws Exception {
        doThrow(new ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT, "Kategorije ni mogoče izbrisati."))
            .when(storitevKategorija).izbrisi(1L);

        mockMvc.perform(delete("/kategorije/1"))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value("Kategorije ni mogoče izbrisati."));
    }

    @Test
    void uspesnoBrisanjeVrne204() throws Exception {
        mockMvc.perform(delete("/kategorije/1"))
            .andExpect(status().isNoContent());
        verify(storitevKategorija).izbrisi(1L);
    }
}
