package com.example.backend.entitete;

import java.math.BigDecimal;

//ena vrstica rezultata poizvedbe StrosekBaza.vsotaPoKategorijah: vsota stroskov v tocno eni kategoriji, ce je to podkategorija, sta izpolnjena tudi nadrejenaId in nadrejena (drugace sta null), da jo izracun lahko prišteje glavni kategoriji
public record VsotaPoKategoriji(
        Long kategorijaId,
        String kategorija,
        Long nadrejenaId,
        String nadrejena,
        BigDecimal vsota
) {}