# Scrum v1: US-7 Statistične analize porabe
 
**GitHub Issue:** [#37](https://github.com/frozozone/Aplikacija-za-spremljanje-stro-kov/issues/37)\
**GitHub Project:** [Projekt za vajo 10](https://github.com/users/frozozone/projects/1)\
**Sprint:** 15. 12. 2026 – 16. 12. 2026\
**Cilj sprinta:** uporabnik lahko pregleda porabo za poljubno obdobje ter primerja porabo med meseci in kategorijami.\
**Prioriteta:** Should Have\
**Skupna zahtevnost:** TODO (planning poker, lestvica 1, 2, 3, 5, 8)
 
Osnutek specifikacije je pripravljen s pomočjo AI, pregledala in dopolnila ga je skupina.
 
## Uporabniška zgodba
 
**_Kot_** uporabnik **_želim_** pregledovati statistične analize svoje porabe za različna časovna obdobja ter primerjati porabo med kategorijami in meseci, **_da_** lahko prepoznam svoje finančne navade.
 
## Obseg
 
**Že narejeno (US-4, [#20](https://github.com/frozozone/Aplikacija-za-spremljanje-stro-kov/issues/20)):** Obstoječi prikaz tabele in obročnega grafa za izbrani mesec smo prestavili v zavihek `Mesec`. To ni del tega sprinta.
 
**Novo v tem sprintu:**
- **Mojca: Obdobja** (nalogi 3 in 4) - poraba po kategorijah za več mesecev ali poljubno obdobje
- **Omar: Primerjava mesecev** (nalogi 5 in 6) – skupna poraba po mesecih izbranega leta
- **Patrik: Primerjava kategorij** (nalogi 7 in 8) – poraba po kategorijah v dveh izbranih mesecih
 
**Ni v obsegu:** napovedi porabe, izvoz podatkov, primerjava z drugimi uporabniki.
 
## Naloge
 
| Issue | Naloga | Odgovorni | Zahtevnost | Odvisno od |
|:---:|---|---|:---:|:---:|
| [#TODO](TODO) | **Naloga 1** Testni podatki za leto 2026 | Patrik Martinec | TODO | – |
| [#42](https://github.com/frozozone/Aplikacija-za-spremljanje-stro-kov/issues/42) | **Naloga 2** Frontend: stran `Statistika` z zavihki `Mesec`, `Obdobje`, `Po mesecih`, `Primerjava` | Mojca Ivanovič Kopecky | TODO | – |
| [#43](https://github.com/frozozone/Aplikacija-za-spremljanje-stro-kov/issues/43) | **Naloga 3** Backend: poraba po kategorijah za obdobje od–do, s testi | Mojca Ivanovič Kopecky | TODO | Naloga 1 (samo za Swagger) |
| [#44](https://github.com/frozozone/Aplikacija-za-spremljanje-stro-kov/issues/44) | **Naloga 4** Frontend: izbira obdobja ter prikaz tabele in grafa | Mojca Ivanovič Kopecky | TODO | Naloge 1, 2, 3 |
| [#38](https://github.com/frozozone/Aplikacija-za-spremljanje-stro-kov/issues/38) | **Naloga 5** Backend: skupna poraba po mesecih izbranega leta, s testi | Omar Gušmirović | TODO | Naloga 1 (samo za Swagger) |
| [#39](https://github.com/frozozone/Aplikacija-za-spremljanje-stro-kov/issues/39) | **Naloga 6** Frontend: stolpčni graf po mesecih in povprečje | Omar Gušmirović | TODO | Naloge 1, 2, 5 |
| [#TODO](TODO) | **Naloga 7** Backend: primerjava kategorij med dvema mesecema, s testi | Patrik Martinec | TODO | Naloga 1 (samo za Swagger) |
| [#TODO](TODO) | **Naloga 8** Frontend: tabela primerjave z razliko v € in % | Patrik Martinec | TODO | Naloge 1, 2, 7 |
| [#40](https://github.com/frozozone/Aplikacija-za-spremljanje-stro-kov/issues/40) | **Naloga 9** Posodobitev README (ključne funkcionalnosti, omejitve, PU6, povezava do te datoteke) | Omar Gušmirović | TODO | Naloge 4, 6, 8 |
 
## Sprejemni kriteriji
 
Zneski veljajo za uporabnika `ana` in testne podatke iz `praktikum_baza.sql`, vključno z nalogo 1.
 
### Mojca: Obdobja (nalogi 3 in 4)
 
- **AC1: Poljubno obdobje**\
  **_Given:_** ana ima stroške v aprilu, maju in juniju 2026\
  **_When:_** v zavihku `Obdobje` izbere `Po meri`, od 1. 4. 2026 do 30. 6. 2026\
  **_Then:_** tabela ima 10 vrstic, prva je `Stanovanje in gospodinjstvo 1040,00 € (56,0 %)`, druga `Hrana in pijača 251,35 € (13,5 %)`, v zadnji vrstici je `Skupaj 1856,81 €`, graf pa ima 10 izsekov
 
- **AC2: Prvi in zadnji dan sta vključena**\
  **_Given:_** ana ima stroške 31. 5. 2026 in 1. 6. 2026\
  **_When:_** izbere obdobje od 31. 5. 2026 do 1. 6. 2026\
  **_Then:_** tabela prikaže `Stanovanje in gospodinjstvo 320,00 € (83,6 %)`, `Prevoz 38,00 € (9,9 %)`, `Drugo 25,00 € (6,5 %)` in `Skupaj 383,00 €`
 
- **AC3: Zadnji 3 meseci**\
  **_Given:_** današnji datum je 16. 12. 2026\
  **_When:_** uporabnik izbere `Zadnji 3 meseci`\
  **_Then:_** prikaže se poraba za obdobje 1. 10. 2026 – 31. 12. 2026 (tekoči in prejšnja dva meseca), obdobje pa je izpisano nad tabelo
 
- **AC4: Začetni datum je po končnem (napaka)**\
  **_Given:_** v zavihku `Obdobje` je izbrano `Po meri`\
  **_When:_** uporabnik vnese od 30. 6. 2026 do 1. 4. 2026\
  **_Then:_** v rdečem besedilu piše `Začetni datum ne sme biti po končnem.`, zahteva se na backend ne pošlje; neposreden klic v Swaggerju vrne 400 z istim sporočilom
 
- **AC5: V obdobju ni stroškov**\
  **_Given:_** ana v januarju 2026 nima stroškov\
  **_When:_** izbere obdobje od 1. 1. 2026 do 31. 1. 2026\
  **_Then:_** namesto tabele in grafa piše `Za prikaz statistike ni dovolj podatkov.`
 
### Omar: Primerjava mesecev (nalogi 5 in 6)
 
- **AC6: Graf po mesecih**\
  **_Given:_** ana ima stroške v aprilu, maju in juniju 2026\
  **_When:_** v zavihku `Po mesecih` izbere leto `2026`\
  **_Then:_** graf ima 12 stolpcev od januarja do decembra, pri aprilu je `442,99 €`, pri maju `575,79 €`, pri juniju `838,03 €`, meseci brez stroškov imajo `0,00 €`, najvišji stolpec (junij) pa je označen z drugo barvo
 
- **AC7: Povprečje na mesec**\
  **_Given:_** baza je ustvarjena decembra 2026, zato ima ana stroške v 11 mesecih (vseh razen januarja), skupaj 5612,26 €\
  **_When:_** izbere leto `2026`\
  **_Then:_** pod grafom piše `Povprečje na mesec: 510,21 €`; januar se v povprečje ne šteje, ker v njem ni stroškov
 
- **AC8: V izbranem letu ni stroškov**\
  **_Given:_** ana v letu 2020 nima stroškov\
  **_When:_** izbere leto `2020`\
  **_Then:_** namesto grafa piše `Za prikaz statistike ni dovolj podatkov.`
 
### Patrik: Primerjava kategorij (nalogi 7 in 8)
 
- **AC9: Primerjava dveh mesecev**\
  **_Given:_** ana ima stroške v maju in juniju 2026\
  **_When:_** v zavihku `Primerjava` izbere maj 2026 in junij 2026\
  **_Then:_** tabela ima 10 vrstic, urejenih od največje do najmanjše spremembe ne glede na predznak; prva je `Prevoz 38,00 € | 141,80 € | +103,80 € | +273,2 %`, zadnja `Stanovanje in gospodinjstvo 358,80 € | 361,20 € | +2,40 € | +0,7 %`, vrstica skupaj pa `575,79 € | 838,03 € | +262,24 € | +45,5 %`
 
- **AC10: Kategorija brez porabe v prvem mesecu**\
  **_Given:_** ana v maju 2026 nima stroškov v kategoriji Izobraževanje, v juniju 2026 pa ima 51,80 €\
  **_When:_** primerja maj 2026 in junij 2026\
  **_Then:_** vrstica je `Izobraževanje 0,00 € | 51,80 € | +51,80 € | novo`; odstotek se ne računa
 
- **AC11: Kategorija brez porabe v drugem mesecu**\
  **_Given:_** ana ima v kategoriji Drugo v maju 2026 25,00 €, v juniju 2026 pa nič\
  **_When:_** primerja maj 2026 in junij 2026\
  **_Then:_** vrstica je `Drugo 25,00 € | 0,00 € | −25,00 € | −100,0 %`
 
- **AC12: Izbran je dvakrat isti mesec (napaka)**\
  **_Given:_** v zavihku `Primerjava` je kot prvi mesec izbran junij 2026\
  **_When:_** uporabnik tudi kot drugi mesec izbere junij 2026\
  **_Then:_** v rdečem besedilu piše `Izberite dva različna meseca.`, zahteva se na backend ne pošlje; neposreden klic v Swaggerju vrne 400 z istim sporočilom
 
### Skupno (naloga 2)
 
- **AC13: Strežnik ne odgovori (napaka)**\
  **_Given:_** backend ne teče\
  **_When:_** uporabnik odpre katerikoli zavihek na strani Statistika\
  **_Then:_** v rdečem besedilu piše `Nalaganje statistike ni uspelo.`, aplikacija se ne sesuje
 
- **AC14: Obstoječa statistika ostane enaka**\
  **_Given:_** uporabnik odpre `Statistika`\
  **_When:_** v privzetem zavihku `Mesec` izbere junij 2026\
  **_Then:_** prikaz je enak kot pri US-4: 9 kategorij in `Skupaj 838,03 €`
 
## Podrobnosti implementacije
 
### Baza
- Nove tabele ni, bere se obstoječa tabela `strosek`, povezana s `kategorija`.
- **Naloga 1:** v `praktikum_baza.sql` se dodajo stroški za vse mesece leta 2026 razen januarja, ki ostane prazen zaradi AC5. Stroški za junij 2026 ostanejo enaki, ker se nanje opirajo kriteriji in testi iz US-4.
- Skripta se požene samo, ko Docker prvič ustvari container, zato ga mora po tej spremembi vsak ustvariti na novo.
 
### Backend
 
Vsak del ima svoj endpoint, obstoječi `GET /statistika` se ne spremeni.
 
**Naloga 3 (obdobje):** `GET /statistika/obdobje?od=2026-04-01&do=2026-06-30`
- Vrne enako obliko kot `GET /statistika`: `seznam kategorijaId`, `kategorija`, `vsota`, `odstotek`.
- Uporabi obstoječo poizvedbo `vsotaPoKategorijah(uporabnikId, od, do)` in `IzracunStatistike.izracunaj`.
- `do` je v Javi rezervirana beseda, zato `@RequestParam("do") LocalDate doDatuma`.
- Prvi in zadnji dan sta vključena (pogoj `>= od` in `<= do` v poizvedbi, AC2).
- Če je `od` po `do`, vrne 400 s sporočilom `Začetni datum ne sme biti po končnem.` prek `ObravnavaNapak.java` (AC4).
- Če v obdobju ni stroškov, vrne prazen seznam, ne napake (AC5).
 
**Naloga 5 (meseci):** `GET /statistika/meseci?leto=2026`
```json
{
  "meseci": [{"mesec": 1, "vsota": 0.00}, {"mesec": 4, "vsota": 442.99}],
  "povprecje": 510.21
}
```
- `meseci` ima vedno 12 elementov (primer zgoraj je skrajšan).
- Nova poizvedba v `StrosekBaza.java`: vsota zneskov uporabnika za izbrano leto, združena po mesecu. Manjkajoče mesece z 0 dopolni izračun.
- `povprecje = vsota leta / število mesecev s stroški`, na 2 decimalki; če stroškov ni, je 0.
 
**Naloga 7 (primerjava):** `GET /statistika/primerjava?mesecA=2026-05&mesecB=2026-06`
```json
[
  {"kategorijaId": 2, "kategorija": "Prevoz", "znesekA": 38.00, "znesekB": 141.80, "razlika": 103.80, "sprememba": 273.2},
  {"kategorijaId": 7, "kategorija": "Izobraževanje", "znesekA": 0.00, "znesekB": 51.80, "razlika": 51.80, "sprememba": null}
]
```
- Za vsak mesec se pokliče obstoječi `IzracunStatistike.izracunaj`, rezultata pa se združita po `kategorijaId`.
- `razlika = znesekB − znesekA`, `sprememba = razlika / znesekA * 100` na 1 decimalko; če je `znesekA` enak 0, je `null`.
- Pri enako veliki spremembi se vrstici uredita po nazivu.
 
**Skupno (naloge 3, 5 in 7):**
- Manjkajoč ali neveljaven parameter vrne 400 z `{"message": "..."}` prek obstoječe `ObravnavaNapak.java`. Parametri so zato `required = false` in jih preveri koda, enako kot pri `GET /statistika`.
- Izračuna pri nalogah 5 in 7 sta v svojih razredih brez baze (`IzracunMesecev.java`, `IzracunPrimerjave.java`), da ju je mogoče testirati.
- Dokler ni prijave, vse velja za privzetega uporabnika (ana).
 
### Frontend
- Naloga 2: `StranStatistika.jsx` dobi zavihke. Obstoječi prikaz postane zavihek `Mesec`, vsak nov zavihek pa je svoja komponenta: `StatistikaObdobje.jsx`, `StatistikaMeseci.jsx`, `StatistikaPrimerjava.jsx`.
- Naloga 4: uporabi obstoječa `TabelaStatistike` in `ObrocniGraf`, ki se zato prestavita v svojo datoteko. Prestavitev naredi Mojca v nalogi 2, da ne pride do konfliktov v gitu.
- Naloga 4: obdobje za `Zadnji 3 meseci` izračuna frontend (backend dobi samo `od` in `do`): od 1. dne meseca, ki je dva meseca pred tekočim, do zadnjega dne tekočega meseca.
- Naloga 6: stolpčni graf je narisan s SVG, tako kot obstoječi obročni graf (brez dodatnih knjižnic).
- Naloga 8: tabela s stolpci Kategorija, prvi mesec, drugi mesec, Razlika, Sprememba.
- Nove funkcije v `zaledje.js`: `naloziObdobje` (naloga 4), `naloziMesece` (naloga 6), `naloziPrimerjavo` (naloga 8).
 
### Testi
- Naloga 3: `IzracunStatistikeTest.java` (dopolnitev) – AC1, AC4, AC5
- Naloga 5: `IzracunMesecevTest.java` – AC6, AC7, AC8
- Naloga 7: `IzracunPrimerjaveTest.java` – AC9, AC10, AC11, AC12
- AC2 se preveri v Swaggerju, ker prvi in zadnji dan vključi poizvedba v bazi, enotski testi pa baze ne uporabljajo.
- AC3, AC13, AC14 in prikazi na frontendu se preverijo ročno v brskalniku.
 
## Ocena specifikacije po okvirju EPIC
 
Lestvica: 1 – sploh se ne strinjam, 2 – ne strinjam se, 3 – niti se strinjam niti se ne strinjam, 4 – strinjam se, 5 – popolnoma se strinjam.
 
Oceno smo izvedli ročno: TODO (kdo in kdaj).
 
### Precise (P)
 
| Kriterij | Ocena (1–5) | Utemeljitev |
|---|:---:|---|
| P1.1 Declared Assumptions & Dependencies | 2 | Piše, da morajo v bazi obstajati testni stroški, ne piše pa, da mora biti verzija Jave 21 zaradi pom.xml |
| P1.2 Explicit Constraint & Scope Boundaries | 3 | Piše, da ne delamo napovedi porabe, izvoza podatkov in primerjave z drugimi uporabniki, ne piše pa, da se ne da primerjati let 2025 in 2026 ali klikniti na stolpec v grafu |
| P1.3 Requirement/Task-Level Dependency & Risk Traceability | 3 | Pri nalogah piše, od česa so odvisne (npr. naloga 6 od nalog 1, 2 in 5), ne piše pa, kaj se zgodi, če ena od njih ni narejena |
| P1.4 Dependency Verification & Failure-Mode Handling | 3 | Piše, kaj vidi uporabnik, če backend ne teče (AC13), in da se prikaz preveri ročno v brskalniku, ne piše pa, kako preverimo, ali so testni podatki pravilno naloženi v bazo |
| P2.1 Functional and User Requirement Coverage | 4 | Vsi trije deli zgodbe imajo kriterije (obdobja AC1–AC5, meseci AC6–AC8, kategorije AC9–AC12), pri prepoznavanju finančnih navad pa kriteriji pomagajo samo delno, ker si mora uporabnik veliko razložiti sam |
| P2.2 Exceptional Behavior & Scope Definition | 4 | Napake in posebni primeri so opisani (AC4, AC5, AC8, AC10–AC13), ni pa AC za neveljavno leto, čeprav ga koda zavrne z napako 400 |
| P2.3 Technical, Operational & Quality Constraints | 4 | Tehnične zahteve so zapisane (npr. graf s SVG brez dodatnih knjižnic, zneski na 2 decimalki, napaka 400), ne piše pa, kako hitro se mora stran naložiti ali kako so podatki zaščiteni |
| P2.4 Dependency & Delivery Planning | 1 |  Zapisana sta trajanje sprinta in odvisnost med nalogami, pri posameznih nalogah pa ni rokov, do kdaj morajo biti narejene. 
| P2.5 Specification Completeness Management | 5 | Kar v dokumentu še manjka, je jasno označeno s TODO, zato se vidi, kaj ni dokončano |
 
### Compartmentalized (C)
 
| Kriterij | Ocena (1–5) | Utemeljitev |
|---|:---:|---|
| C1.1 Behavioral Product Specification | | |
| C1.2 Separation of Product & Project Concerns | | |
| C1.3 Traceable Transition to Implementation | | |
| C2.1 Technical Context & Implementation Foundations | | |
| C2.2 Implementation Planning & Task Organization | | |
| C2.3 Requirements-to-Implementation Traceability | | |
| C2.4 Implementation Data Models & Evolution Planning | | |
