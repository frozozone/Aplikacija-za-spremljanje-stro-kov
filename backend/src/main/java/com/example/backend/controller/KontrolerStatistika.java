package com.example.backend.controller;

import com.example.backend.storitve.StatistikaKategorije;
import com.example.backend.storitve.StatistikaMesecev;
import com.example.backend.storitve.PrimerjavaKategorij;
import com.example.backend.storitve.StoritevStatistika;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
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

    @GetMapping("/statistika/obdobje")
    @Operation(summary = "Prikaži porabo po kategorijah za obdobje",
            description = "Vsote podkategorij se prištejejo glavni kategoriji, seznam je urejen od največje do najmanjše porabe. "
                    + "Začetni in končni datum sta vključena, če v obdobju ni stroškov, pa je seznam prazen.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Statistika izračunana (lahko prazen seznam)"),
            @ApiResponse(responseCode = "400", description = "Manjka datum, začetni datum je po končnem ali datum je napačne oblike")
    })
    public List<StatistikaKategorije> prikaziObdobje(
            @Parameter(description = "Začetni datum (LLLL-MM-DD)", example = "2026-04-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate od,
            @Parameter(description = "Končni datum (LLLL-MM-DD)", example = "2026-06-30")
            @RequestParam(name = "do", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate doDatuma) {
        return storitevStatistika.izracunajObdobje(od, doDatuma);
    }

    @GetMapping("/statistika/primerjava")
    @Operation(summary = "Primerjaj porabo po kategorijah med dvema mesecema",
            description = "Vrne zneska za oba meseca, razliko in odstotno spremembo po kategoriji.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Primerjava izračunana"),
            @ApiResponse(responseCode = "400", description = "Manjkajoč/neveljaven mesec ali izbrana ista meseca")
    })
    public List<PrimerjavaKategorij> prikaziPrimerjavo(
            @Parameter(description = "Prvi mesec v obliki YYYY-MM", example = "2026-04")
            @RequestParam(name = "mesecA", required = false) String mesecA,
            @Parameter(description = "Drugi mesec v obliki YYYY-MM", example = "2026-05")
            @RequestParam(name = "mesecB", required = false) String mesecB) {
        return storitevStatistika.primerjaj(mesecA, mesecB);
    }
}