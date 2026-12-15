package com.example.backend.storitve;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.backend.entitete.VsotaPoMesecu;

class IzracunMesecevTest {

    private static VsotaPoMesecu mesec(int mesec, String vsota) {
        return new VsotaPoMesecu(mesec, new BigDecimal(vsota));
    }

    //april, maj, junij in december 2026 iz testnih podatkov
    private static List<VsotaPoMesecu> leto2026() {
        return List.of(mesec(4, "442.99"), mesec(5, "575.79"), mesec(6, "838.03"), mesec(12, "312.00"));
    }

    @Test
    @DisplayName("AC6: vedno 12 mesecev, manjkajoči imajo 0,00")
    void vednoDvanajstMesecev() {
        StatistikaMesecev s = IzracunMesecev.izracunaj(leto2026());
        assertEquals(12, s.meseci().size());
        assertEquals(new BigDecimal("0.00"), s.meseci().get(0).vsota()); //januar
        assertEquals(new BigDecimal("838.03"), s.meseci().get(5).vsota()); //junij
    }

    @Test
    @DisplayName("AC7: povprečje samo čez mesece s stroški")
    void povprecjeMesecevSStroski() { //2168,81 / 4 = 542,20
        assertEquals(new BigDecimal("542.20"), IzracunMesecev.izracunaj(leto2026()).povprecje());
    }

    @Test
    @DisplayName("AC8: leto brez stroškov")
    void letoBrezStroskov() {
        StatistikaMesecev s = IzracunMesecev.izracunaj(List.of());
        assertEquals(12, s.meseci().size());
        assertEquals(new BigDecimal("0.00"), s.povprecje());
    }

    @Test
    @DisplayName("Brez parametra velja tekoče leto, veljavno leto ostane enako")
    void izbiraLeta() {
        assertEquals(2026, IzracunMesecev.izberiLeto(null, 2026));
        assertEquals(2025, IzracunMesecev.izberiLeto(2025, 2026));
    }

    @Test
    @DisplayName("Leto izven 2000 do 2100 vrne 400")
    void neveljavnoLeto() {
        for (int leto : new int[] {1999, 2101}) {
            ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                    () -> IzracunMesecev.izberiLeto(leto, 2026));
            assertEquals(HttpStatus.BAD_REQUEST, napaka.getStatusCode());
        }
    }
}