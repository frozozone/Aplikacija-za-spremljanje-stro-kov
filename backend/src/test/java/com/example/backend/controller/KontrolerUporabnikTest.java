package com.example.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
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

//Avtor testov: Omar Gusmirovic, registracija uporabnika (PU11)
//HTTP statusi in oblika odgovorov za POST /registracija
//@WebMvcTest nalozi samo ta kontroler (brez baze), storitev je nadomescena z mock objektom (@MockBean)
@WebMvcTest(KontrolerUporabnik.class)
@DisplayName("Registracija: endpoint POST /registracija (KontrolerUporabnik)")
class KontrolerUporabnikTest {
    //veljavno telo zahteve; vsebuje tudi vlogo, ki jo mora backend prezreti (AC9)
    private static final String VELJAVNO_TELO = """
        {"ime": "Luka", "priimek": "Horvat", "uporabniskoIme": "luka",
         "email": "luka@example.com", "geslo": "geslo1234", "vloga": {"id": 2}}
        """;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StoritevUporabnik storitevUporabnik;

    //poslje JSON telo na POST /registracija
    private ResultActions poslji(String telo) throws Exception {
        return mockMvc.perform(post("/registracija").contentType(MediaType.APPLICATION_JSON).content(telo));
    }

    //pozitiven primer: odgovor je 201, vloga je vedno "Uporabnik", geslo in hash pa nikoli nista v odgovoru
    @Test
    @DisplayName("Uspešna registracija vrne 201 brez gesla in prezre poslano vlogo (AC1, AC9)")
    void uspehVrne201BrezGeslaInPrezrePoslanoVlogo() throws Exception {
        when(storitevUporabnik.registriraj(any()))
            .thenReturn(new UporabnikOdgovor(4L, "luka", "luka@example.com", "Luka", "Horvat", "Uporabnik"));
        poslji(VELJAVNO_TELO)
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.uporabniskoIme").value("luka"))
            .andExpect(jsonPath("$.vloga").value("Uporabnik"))
            .andExpect(jsonPath("$.geslo").doesNotExist())
            .andExpect(jsonPath("$.gesloHash").doesNotExist());
    }

    //negativen primer: neveljaven vnos se ustavi ze pri validaciji (400 + sporocilo), storitev se sploh ne poklice
    @Test
    @DisplayName("Neveljaven vnos vrne 400 in ne pokliče storitve (AC4)")
    void neveljavenVnosVrne400InNeKliceStoritve() throws Exception {
        poslji(VELJAVNO_TELO.replace("geslo1234", "abc1234"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Geslo mora imeti vsaj 8 znakov"));
        verify(storitevUporabnik, never()).registriraj(any());
    }

    //negativen primer: napako iz storitve kontroler vrne kot 409 v obliki {"message": "..."}
    @Test
    @DisplayName("Zasedeno uporabniško ime vrne 409 s sporočilom (AC2)")
    void zasedenoImeVrne409() throws Exception {
        when(storitevUporabnik.registriraj(any()))
            .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "Uporabniško ime je že zasedeno"));
        poslji(VELJAVNO_TELO)
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value("Uporabniško ime je že zasedeno"));
    }
}
