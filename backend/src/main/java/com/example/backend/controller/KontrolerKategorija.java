package com.example.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.backend.entitete.Kategorija;
import com.example.backend.storitve.KategorijaZahteva;
import com.example.backend.storitve.StoritevKategorija;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@Tag(name = "Kategorije", description = "Pregled in upravljanje kategorij stroškov")
public class KontrolerKategorija {
    private final StoritevKategorija storitevKategorija;

    public KontrolerKategorija(StoritevKategorija storitevKategorija) {
        this.storitevKategorija = storitevKategorija;
    }

    @GetMapping({"/kategorija", "/kategorije"})
    @Operation(summary = "Prikaži vse kategorije in podkategorije")
    public List<Kategorija> prikaziKategorije(){
        return storitevKategorija.prikaziVse();
    }

    @PostMapping("/kategorije")
    @Operation(summary = "Dodaj kategorijo ali podkategorijo")
    public ResponseEntity<Kategorija> dodajKategorijo(@RequestBody @Valid @NonNull KategorijaZahteva zahteva) {
        return ResponseEntity.status(HttpStatus.CREATED).body(storitevKategorija.dodaj(zahteva));
    }

    @PutMapping("/kategorije/{id}")
    @Operation(summary = "Preimenuj kategorijo")
    public Kategorija preimenujKategorijo(
        @PathVariable @NonNull Long id,
        @RequestBody @Valid @NonNull KategorijaZahteva zahteva
    ) {
        return storitevKategorija.preimenuj(id, zahteva);
    }

    @DeleteMapping("/kategorije/{id}")
    @Operation(summary = "Izbriši kategorijo")
    public ResponseEntity<Void> izbrisiKategorijo(@PathVariable @NonNull Long id) {
        storitevKategorija.izbrisi(id);
        return ResponseEntity.noContent().build();
    }
}