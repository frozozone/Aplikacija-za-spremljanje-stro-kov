package com.example.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.server.ResponseStatusException;

import com.example.backend.storitve.StoritevUporabnik;
import com.example.backend.storitve.UporabnikOdgovor;

//HTTP statusi in oblika odgovorov, storitev je nadomescena z mock objektom, baza ni potrebna
@WebMvcTest(KontrolerUporabnik.class)
class KontrolerUporabnikTest {
    private static final String VELJAVNO_TELO = """
        {"ime": "Luka", "priimek": "Horvat", "uporabniskoIme": "luka",
         "email": "luka@example.com", "geslo": "geslo1234", "vloga": {"id": 2}}
        """;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StoritevUporabnik storitevUporabnik;

    private ResultActions poslji(String telo) throws Exception {
        return mockMvc.perform(post("/registracija").contentType(MediaType.APPLICATION_JSON).content(telo));
    }

    @Test
    void uspehVrne201BrezGeslaInPrezrePoslanoVlogo() throws Exception { //AC1, AC9
        when(storitevUporabnik.registriraj(any()))
            .thenReturn(new UporabnikOdgovor(4L, "luka", "luka@example.com", "Luka", "Horvat", "Uporabnik"));
        poslji(VELJAVNO_TELO)
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.uporabniskoIme").value("luka"))
            .andExpect(jsonPath("$.vloga").value("Uporabnik"))
            .andExpect(jsonPath("$.geslo").doesNotExist())
            .andExpect(jsonPath("$.gesloHash").doesNotExist());
    }

    @Test
    void neveljavenVnosVrne400InNeKliceStoritve() throws Exception { //AC4
        poslji(VELJAVNO_TELO.replace("geslo1234", "abc1234"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Geslo mora imeti vsaj 8 znakov"));
        verify(storitevUporabnik, never()).registriraj(any());
    }

    @Test
    void zasedenoImeVrne409() throws Exception { //AC2
        when(storitevUporabnik.registriraj(any()))
            .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "Uporabniško ime je že zasedeno"));
        poslji(VELJAVNO_TELO)
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value("Uporabniško ime je že zasedeno"));
    }
}
