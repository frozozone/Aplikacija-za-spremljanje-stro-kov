package com.example.backend.storitve;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class IzracunDnevnegaLimitaTest {
    private static BigDecimal znesek(String vrednost) {
        return new BigDecimal(vrednost);
    }

    @Test
    @DisplayName("AC1: uspešen prikaz limita")
    void uspesenPrimer() { //priliv za tekoči mesec je 600€, do včeraj je porabil 300€, danes 12€, današnji datum je 16.11.2026, dnevni limit je 20€, preostali znesek meseca je 288€, preosalo je 15 dni, za danes lahko porabi še 8€
        DnevniLimitOdgovor o = IzracunDnevnegaLimita.izracunaj(znesek("600.00"), znesek("300.00"), znesek("12.00"), LocalDate.of(2026, 11, 16));
        assertEquals(15, o.preostaliDnevi());
        assertEquals(znesek("20.00"), o.dnevniLimit());
        assertEquals(znesek("8.00"), o.danesLahkoPorabisSe());
        assertEquals(znesek("312.00"), o.porabljenoTaMesec());
        assertEquals(znesek("0.00"), o.presezenoDanes());
        assertEquals(znesek("0.00"), o.presezenoTaMesec());
    }

    @Test
    @DisplayName("AC2: limit za danes je presežen")
    void limitDanesPresezen() { //priliv 600€, do včeraj porabljenih 300€, danes porabljenih 25€ pri limitu 20€ preseženo za 5€
        DnevniLimitOdgovor o = IzracunDnevnegaLimita.izracunaj(znesek("600.00"), znesek("300.00"), znesek("25.00"), LocalDate.of(2026, 11, 16));
        assertEquals(znesek("0.00"), o.danesLahkoPorabisSe());
        assertEquals(znesek("5.00"), o.presezenoDanes());
    }

    @Test
    @DisplayName("AC3: mesečni priliv je presežen, limit je 0")
    void prilivPresezen() { //poraba 650€ pri prilivu 600€, preseženo ta mesec za 50, limit 0
        DnevniLimitOdgovor o = IzracunDnevnegaLimita.izracunaj(znesek("600.00"), znesek("640.00"), znesek("10.00"), LocalDate.of(2026, 11, 16));
        assertEquals(znesek("0.00"), o.dnevniLimit());
        assertEquals(znesek("50.00"), o.presezenoTaMesec());
    }

    @Test
    @DisplayName("AC6: zadnji dan v mesecu, na voljo ves preostali znesek")
    void zadnjiDanVMesecu() { //30. 11., en dan ostane, ves preostali znesek je na voljo
        DnevniLimitOdgovor o = IzracunDnevnegaLimita.izracunaj(znesek("600.00"), znesek("570.00"), znesek("0.00"), LocalDate.of(2026, 11, 30));
        assertEquals(1, o.preostaliDnevi());
        assertEquals(znesek("30.00"), o.danesLahkoPorabisSe());
    }

    @Test
    @DisplayName("Dnevni limit se zaokroži navzdol")
    void limitSeZaokrozaNavzdol() {
        DnevniLimitOdgovor o = IzracunDnevnegaLimita.izracunaj(znesek("100.00"), znesek("0.00"), znesek("0.00"), LocalDate.of(2026, 11, 25));
        assertEquals(znesek("16.66"), o.dnevniLimit()); //navadno zaokroževanje bi dalo 16.67
    }

    @Test
    @DisplayName("Vsi zneski v odgovoru imajo natanko 2 decimalki (tudi pri vhodu brez decimalk)")
    void zneskiImajoDveDecimalki() {
        DnevniLimitOdgovor o = IzracunDnevnegaLimita.izracunaj(znesek("600"), znesek("300"), znesek("12"), LocalDate.of(2026, 11, 16));
        assertEquals(znesek("600.00"), o.priliv());
        assertEquals(znesek("20.00"), o.dnevniLimit());
        assertEquals(znesek("312.00"), o.porabljenoTaMesec());
    }

    @ParameterizedTest(name = "{0} -> {1} preostalih dni")
    @DisplayName("Preostali dnevi: prvi/zadnji dan, 28/29/30/31-dnevni meseci")
    @CsvSource({
            "2026-11-01, 30", //prvi dan 30-dnevnega meseca
            "2026-11-30, 1", //zadnji dan
            "2026-12-31, 1", //zadnji dan 31-dnevnega meseca
            "2026-12-01, 31",
            "2027-02-01, 28", //navadno leto
            "2028-02-01, 29", //prestopno leto
            "2028-02-29, 1" //prestopni dan
    })
    void preostaliDnevi(LocalDate datum, int pricakovano) {
        assertEquals(pricakovano, IzracunDnevnegaLimita.izracunajPreostaleDni(datum));
    }
}