package com.example.backend.storitve;

import java.math.BigDecimal;
import java.util.List;

import com.example.backend.entitete.VsotaPoMesecu;

//odgovor GET /statistika/meseci: vseh 12 mesecev in povprecje na mesec
public record StatistikaMesecev(
        List<VsotaPoMesecu> meseci,
        BigDecimal povprecje
) {}