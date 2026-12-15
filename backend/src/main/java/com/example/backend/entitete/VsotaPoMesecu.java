package com.example.backend.entitete;

import java.math.BigDecimal;

//ena vrstica rezultata poizvedbe StrosekBaza.vsotaPoMesecih: skupna vsota stroskov v enem mesecu (1 do 12)
public record VsotaPoMesecu(
        Integer mesec,
        BigDecimal vsota
) {}
