package com.example.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.backend.storitve.RegistracijaZahteva;
import com.example.backend.storitve.StoritevUporabnik;
import com.example.backend.storitve.UporabnikOdgovor;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

//sprejme zahtevek in ga preda storitvi, tukaj ni logike
//napake se pretvorijo v {"message": "..."} v ObravnavaNapak.java
@RestController
@Tag(name = "Uporabniki", description = "Registracija uporabnikov")
public class KontrolerUporabnik {
    private final StoritevUporabnik storitevUporabnik;

    public KontrolerUporabnik(StoritevUporabnik storitevUporabnik) {
        this.storitevUporabnik = storitevUporabnik;
    }

    @PostMapping("/registracija")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registriraj novega uporabnika", description = "Nov račun ima vedno vlogo Uporabnik")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Račun ustvarjen"),
        @ApiResponse(responseCode = "400", description = "Manjkajoči ali neveljavni podatki"),
        @ApiResponse(responseCode = "409", description = "Uporabniško ime ali e-pošta je že v uporabi")
    })
    public UporabnikOdgovor registriraj(@RequestBody @Valid RegistracijaZahteva zahteva) {
        return storitevUporabnik.registriraj(zahteva);
    }
}