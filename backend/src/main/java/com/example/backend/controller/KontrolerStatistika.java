package com.example.backend.controller;

import com.example.backend.storitve.StatistikaKategorije;
import com.example.backend.storitve.StatistikaMesecev;
import com.example.backend.storitve.StoritevStatistika;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
@RestController
public class KontrolerStatistika {
    private final StoritevStatistika storitevStatistika;

    public KontrolerStatistika(StoritevStatistika storitevStatistika) {
        this.storitevStatistika = storitevStatistika;
    }

    @GetMapping("/statistika")
    @Operation(summary = "Prikaži porabo po kategorijah za mesec",
            description = "Vsote podkategorij se prištejejo glavni kategoriji, seznam je urejen od največje do najmanjše porabe. "
                    + "Brez parametrov vrne tekoči mesec, če v mesecu ni stroškov, pa prazen seznam.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Statistika izračunana (lahko prazen seznam)"),
            @ApiResponse(responseCode = "400", description = "Neveljavno leto ali mesec, podan samo eden od parametrov ali parameter napačne oblike")
    })
    public List<StatistikaKategorije> prikaziStatistiko(
            @Parameter(description = "Leto (2000 do 2100)", example = "2026") @RequestParam(required = false) Integer leto,
            @Parameter(description = "Mesec (1 do 12)", example = "6") @RequestParam(required = false) Integer mesec) {
        return storitevStatistika.izracunaj(leto, mesec);
    }

        @GetMapping("/statistika/meseci")
    @Operation(summary = "Prikaži skupno porabo po mesecih izbranega leta",
            description = "Vrne vseh 12 mesecev (brez stroškov je vsota 0) in povprečje mesecev s stroški. Brez parametra velja tekoče leto.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Statistika izračunana"),
            @ApiResponse(responseCode = "400", description = "Neveljavno leto ali parameter napačne oblike")
    })
    public StatistikaMesecev prikaziMesece(
            @Parameter(description = "Leto (2000 do 2100)", example = "2026") @RequestParam(required = false) Integer leto) {
        return storitevStatistika.izracunajMesece(leto);
    }
}