package com.example.backend.storitve;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.backend.entitete.VsotaPoMesecu;

//dopolni mesece brez stroskov in izracuna povprecje (brez baze, da ga je lahko testirati)
public final class IzracunMesecev {
    private IzracunMesecev() {} //samo staticne metode

    public static StatistikaMesecev izracunaj(List<VsotaPoMesecu> vrstice) {
        Map<Integer, BigDecimal> vsote = new HashMap<>(); //mesec -> vsota
        for (VsotaPoMesecu vrstica : vrstice){
            vsote.put(vrstica.mesec(), vrstica.vsota()) ;
        }

        List<VsotaPoMesecu> meseci = new ArrayList<>();
        for (int mesec = 1; mesec<= 12;mesec++){
            BigDecimal vsota = vsote.getOrDefault(mesec, BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
            meseci.add(new VsotaPoMesecu(mesec, vsota));
        }

        BigDecimal povprecje = izracunajPovprecje(vrstice);
        return new StatistikaMesecev(meseci, povprecje);
    }

        //brez parametra velja tekoce leto, neveljavno leto vrne 400
    public static int izberiLeto(Integer leto, int tekoceLeto) {
        if (leto == null) {
            return tekoceLeto;
        }
        if (leto < IzracunStatistike.NAJMANJSE_LETO || leto > IzracunStatistike.NAJVECJE_LETO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Leto mora biti med " + IzracunStatistike.NAJMANJSE_LETO + " in " + IzracunStatistike.NAJVECJE_LETO);
        }
        return leto;
    }

        //povprecje samo cez mesece s stroski, meseci brez stroskov se ne stejejo
    private static BigDecimal izracunajPovprecje(List<VsotaPoMesecu> vrstice) {
        if (vrstice.isEmpty()) {
            return BigDecimal.ZERO.setScale(2); //brez deljenja z 0
        }
        BigDecimal skupaj = BigDecimal.ZERO;
        for (VsotaPoMesecu vrstica : vrstice) {
            skupaj = skupaj.add(vrstica.vsota());
        }
        return skupaj.divide(BigDecimal.valueOf(vrstice.size()), 2, RoundingMode.HALF_UP);
    }
}