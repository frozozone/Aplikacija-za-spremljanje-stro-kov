package com.example.backend.storitve;

import java.math.BigDecimal;

//ena vrstica statistike (odgovor GET /statistika je seznam teh vrstic), vedno za glavno kategorijo
public record StatistikaKategorije(
        Long kategorijaId, //id glavne kategorije
        String kategorija, //naziv glavne kategorije
        BigDecimal vsota, //poraba v kategoriji vkljucno s podkategorijami, v € na 2 decimalki
        BigDecimal odstotek //delez skupne porabe meseca, na 1 decimalko
) {}