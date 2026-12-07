# POROČILO TESTIRANJA
Vsi testi so v `backend/src/test/java/com/example/backend/...`\
Zagon: `cd backend && ./mvnw test`

## IzracunDnevnegaLimitaTest (dnevni limit, US-2)
**Odgovorni član:** Mojca Ivanovič Kopecky

Testiranje razreda `IzracunDnevnegaLimita` (čist izračun brez baze, zato testi ne potrebujejo PostgreSQL)\
Uporabljene anotacije: `@Test`, `@DisplayName`, `@ParameterizedTest`, `@CsvSource`

| **Test** | **Vhod** | **Pričakovano** | **Zakaj je pomemben** |
|:---:|:---:|:---:|:---:|
| `uspesenPrimer` (AC1) | priliv 600€, do včeraj 300€, danes 12 € (16. 11. 2026) | dnevni limit 20€, na voljo danes še 8€, preostalo 15 dni | osnovni primer, ki ga uporabnik vidi na kartici, preveri vse formule hkrati |
| `limitDanesPresezen` (AC2) | priliv 600€, do včeraj porabljenih 300€, danes porabljeno 25€ pri limitu 20€ | danes lahko porabi še 0€, dnevni limit presežen za 5€ | negativen scenarij, uporabnik mora videti preseganje limita |
| `prilivPresezen` (AC3) | priliv 600€, poraba do včeraj 640€, danes 10€ | dnevni limit 0€, priliv presežen za 50€ | prepreči, da bi se prikazal negativen limit |
| `zadnjiDanVMesecu` (AC6) | priliv 600€, do včeraj 570€, danes 0€ (30. 11.) | preostane 1 dan, na voljo ves preostali znesek (30€) | robni primer, preostali znesek se deli z 1 |
| `limitSeZaokrozaNavzdol` | priliv 100 €, nič porabljeno, datum 25.11.2026 | dnevni limit 16,66€ (100 / 6 = 16,6666...), navadno zaokroževanje bi dalo 16,67 | priporočen limit nikoli ne sme biti previsok, zato se zaokroža navzdol |
| `zneskiImajoDveDecimalki` | zneski brez decimalk (600, 300, 12) | zneski v odgovoru imajo natanko dve decimalki (`600.00`, `20.00`, `312.00`) | `BigDecimal.equals` primerja tudi število decimalk, pomembno za JSON odgovor |
| `preostaliDnevi` (parametričen, 7 zagonov) | sedem datumov: prvi/zadnji dan, 28/29/30/31-dnevni meseci, prestopno leto | za vsak datum pravilno število preostalih dni (npr. 1. 11. -> 30; 29. 2. 2028 -> 1) | napake pri dolžini meseca in prestopnem letu so najpogostejše |

## IzracunStatistikeTest (statistika, US-statistika)
**Odgovorni član:** Mojca Ivanovič Kopecky
 
Testiranje razreda `IzracunStatistike` (seštevanje po kategorijah, odstotki, izbira meseca)\
Uporabljene anotacije: `@Test`, `@DisplayName`
 
| **Test** | **Vhod** | **Pričakovano** | **Zakaj je pomemben** |
|:---:|:---:|:---:|:---:|
| `uspesenPrikazTabele` (AC1) | stroški uporabnika `ana` za junij 2026 v 9 kategorijah (skupaj 838,03€) | 9 vrstic od največje do najmanjše porabe, vsota vseh vrstic 838,03€ | glavni primer, ki preveri zneske, odstotke in vrstni red |
| `podkategorijeSePristejejoGlavniKategoriji` (AC2) | stroški v podkategorijah `Trgovina` (47,85 €), `Restavracije` (48,30 €), `Kava in malica` (6,70 €) in 3,50 € neposredno v `Hrana in pijača`| ena vrstica `Hrana in pijača` z 106,35 € in id-jem glavne kategorije | brez tega bi bile podkategorije ločene vrstice |
| `samoEnaKategorija` (AC6) | dve podkategorije iste glavne kategorije (Najemnina 320 €, Elektrika 41,20 €) | ena vrstica, `Stanovanje in gospodinjstvo` 361,20 €, delež 100,0 % | robni primer, kjer graf ne sme imeti več izsekov |
| `mesecBrezStroskov` (AC8) | prazen seznam stroškov | prazen seznam, brez napake | negativen primer, na katerega se opira sporočilo `"Za prikaz statistike ni dovolj podatkov"` |
| `brezParametrovJeTekociMesec` (AC3) | leto in mesec sta `null` | vrne se tekoči mesec | privzeto vedenje, ko uporabnik odpre `Statistika` |
| `veljavenMesec` | leto 2026, mesec 6 | vrne se junij 2026, nespremenjen | pozitiven primer pri izbiri meseca |
| `neveljavenMesec` (AC10) | mesec 0 in mesec 13 | napaka 400 s sporočilom `"Mesec mora biti med 1 in 12"` | obravnava napak pri neveljavnem vnosu |
| `neveljavnoLeto` (AC10) | leto 1999 in leto 2101 | napaka 400 s sporočilom `"Leto mora biti med 2000 in 2100"` | obravnava napak pri neveljavnem vnosu |
| `podanSamoEnParameter` (AC10) | samo leto ali samo mesec | napaka 400 s sporočilom `"Podati je treba leto in mesec skupaj (ali nobenega od njiju)"` | obravnava napak, preprečuje nejasen, delno podan zahtevek |

### ANALIZA USPEŠNOSTI (Mojca Ivanovič Kopecky)
- **Rezultat:** vseh 16 testnih metod (7 za dnevni limit, 9 za statistiko) uspešno prehaja (`./mvnw test` -> `BUILD SUCCESS`).
- **Odkrite napake v kodi:** testi niso odkrili napak v računski logiki. Formule iz uporabniških zgodb (preostali dnevi, dnevni limit, presežki, seštevanje podkategorij, odstotki, preverjanje meseca in leta) delujejo pravilno tudi v robnih primerih (zadnji dan v mesecu, prestopno leto, mesec brez stroškov).
- **Kaj testi zagotavljajo:** dnevni limit nikoli ni previsok zaradi zaokroževanja navzdol, nikoli ni negativen, presežki so vedno nenegativni in uporabnik dobi jasno napako (400) pri neveljavnem letu ali mesecu.
- **Kaj ni pokrito z unit testi:** prikazi na frontendu, gre za AC4 in AC5 pri dnevnem limitu ter AC4, AC5, AC7 in AC9 pri statistiki.
