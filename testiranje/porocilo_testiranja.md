# POROČILO TESTIRANJA
Vsi testi so v `backend/src/test/java/com/example/backend/...`\
Zagon: `cd backend && ./mvnw test`

## IzracunDnevnegaLimitaTest (dnevni limit, US-2, PU9)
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

## IzracunStatistikeTest (statistika, US-4, PU6)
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

## Registracija uporabnika (PU11)
**Odgovorni član:** Omar Gušmirović

Testiranje razreda `StoritevUporabnik` (`StoritevUporabnikTest`), ki vsebuje logiko registracije. Baza je nadomeščena z Mockito mock objekti, zato testi ne potrebujejo PostgreSQL ali zagona aplikacije. Kodirnik gesel je pravi bcrypt.\
Uporabljene anotacije: `@Test`, `@DisplayName`

| **Test** | **Vhod** | **Pričakovano** | **Zakaj je pomemben** |
|:---:|:---:|:---:|:---:|
| `uspesnaRegistracija` (AC1, AC9) | veljavna zahteva | vloga `Uporabnik`, v bazo se shrani bcrypt hash (`$2a$...`), ki ustreza geslu | pozitiven primer: geslo se nikoli ne shrani v čisti obliki, vloge si uporabnik ne izbere sam |
| `zasedenoUporabniskoIme` (AC2) | uporabniško ime že obstaja | 409, `"Uporabniško ime je že zasedeno"`, nič se ne shrani | negativen primer, ni podvojenih računov |
| `zasedenaEposta` (AC3) | e-pošta že obstaja | 409, `"E-poštni naslov je že v uporabi"`, nič se ne shrani | negativen primer, ena e-pošta pripada enemu računu |
| `gesloZVecKot72BajtiJeZavrnjeno` | 37 × `č` (74 bajtov) | 400, `"Geslo je predolgo"`, nič se ne shrani | negativen robni primer: bcrypt upošteva samo prvih 72 bajtov, zato bi daljše geslo tiho odrezal |

### ANALIZA USPEŠNOSTI (Omar Gušmirović)
- **Rezultat:** vse 4 testne metode uspešno prehajajo (`./mvnw test` -> `BUILD SUCCESS`).
- **Odkrite napake v kodi:** testi niso odkrili napak v kodi registracije, zato popravki niso bili potrebni. Potrdili so, da varovala, dodana že ob razvoju, delujejo: geslo se shrani samo kot hash, podvojeno ime ali e-pošta se zavrne in predolgo geslo se zavrne, preden pride do bcrypta.
- **Kaj testi zagotavljajo:** geslo se vedno shrani samo kot bcrypt hash, uporabnik dobi vedno vlogo `Uporabnik`, podvojeni računi niso mogoči, ob napaki pa uporabnik dobi ustrezen HTTP status (400 ali 409) in sporočilo.
- **Kaj ni pokrito z unit testi:** preverjanje oblike vnosa (`@Valid` na `RegistracijaZahteva`) in HTTP endpoint `POST /registracija`, ki sta bila preverjena ročno (Swagger, brskalnik), preverjanje ujemanja gesel (AC5) na frontendu ter dejanske omejitve UNIQUE v PostgreSQL, ki so v testih nadomeščene z mock objekti.

## Upravljanje kategorij (PU10)
**Odgovorni član:** Patrik Martinec

Testi preverjajo poslovno logiko razreda `StoritevKategorija` z mock repozitoriji ter HTTP odgovore kontrolerja `KontrolerKategorija` z `MockMvc`. S tem ločeno preverimo pravila in statusne kode, ne da bi za unit teste potrebovali PostgreSQL ali Docker.\
Uporabljene anotacije: `@Test`, `@DisplayName`, `@ParameterizedTest`, `@ValueSource`, `@ExtendWith`, `@Mock`, `@InjectMocks`, `@WebMvcTest`, `@MockBean`, `@Autowired`

### StoritevKategorijaTest (poslovna logika)

| **Test** | **Vhod** | **Pričakovano** | **Zakaj je pomemben** |
|:---:|:---:|:---:|:---:|
| `dodajObrezeImeInShraniGlavnoKategorijo` | ime z odvečnimi presledki, brez nadrejene kategorije | shrani glavno kategorijo z obrezanim imenom | prepreči shranjevanje odvečnih presledkov |
| `dodajZavrnePodvojenoImeNeGledeNaVelikostCrk` | ime, ki že obstaja, z drugačno velikostjo črk | HTTP 409, shranjevanje se ne izvede | zagotavlja unikatnost imen |
| `preimenujShraniNovoImeInOhraniNadrejenoKategorijo` | obstoječa kategorija in novo prosto ime | novo ime se shrani, hierarhija ostane enaka | stroški so še naprej povezani z istim zapisom kategorije |
| `dodajNeDovoliPodkategorijePodPodkategorijo` | nadrejeni ID, ki pripada podkategoriji | HTTP 400, zapis se ne shrani | preprečuje več kot dva nivoja hierarhije |
| `izbrisiZavrneKategorijoKiSeUporabljaVStroskuPodkategorije` | glavna kategorija s stroškom v podkategoriji | HTTP 409, brisanje se ne izvede | zaščiti kategorije, ki so posredno v uporabi |
| `izbrisiZavrneGlavnoKategorijoKiImaPodkategorije` | glavna kategorija s podkategorijo | HTTP 409, brisanje se ne izvede | preprečuje osirotele podkategorije |
| `dodajPodkategorijoPodObstojecoGlavnoKategorijo` | ime in ID obstoječe glavne kategorije | podkategorija se shrani s pravilno povezavo | preverja uspešen vnos drugega nivoja |
| `neveljavnoImeZavrneDodajanje` (parametričen, 3 zagoni) | prazno, presledki ali en znak | HTTP 400, zapis se ne shrani | preverja obveznost imena in najmanjšo dolžino |
| `neobstojecaNadrejenaKategorijaVrne404` | neobstoječ nadrejeni ID | HTTP 404, zapis se ne shrani | preprečuje povezavo na neobstoječ zapis |
| `izbrisiNeuporabljenoKategorijo` | kategorija brez stroškov in podkategorij | kategorija se izbriše | pozitiven primer varnega brisanja |

### KontrolerKategorijaTest (HTTP endpointi)

| **Test** | **Vhod** | **Pričakovano** | **Zakaj je pomemben** |
|:---:|:---:|:---:|:---:|
| `dodajVrne201InKategorijo` | veljavno JSON telo za dodajanje | HTTP 201 in podatki nove kategorije | preverja pogodbo endpointa POST |
| `neveljavnoImeVrne400` | ime, sestavljeno samo iz presledkov | HTTP 400 z JSON sporočilom, storitev ni poklicana | validacija ustavi neveljaven zahtevek |
| `preimenovanjeVrne200` | veljavno ime in ID kategorije | HTTP 200 s posodobljenim imenom | preverja pogodbo endpointa PUT |
| `konfliktPriBrisanjuSeVrneKot409` | storitev zavrne brisanje | HTTP 409 z JSON sporočilom | preverja posredovanje poslovne napake |
| `uspesnoBrisanjeVrne204` | ID obstoječe kategorije | HTTP 204 brez telesa | preverja pogodbo endpointa DELETE |
| `prikazKategorijVrne200` | zahteva GET za seznam | HTTP 200 s seznamom kategorij | varuje pregled šifranta, ki ga uporablja frontend |

### ANALIZA USPEŠNOSTI (Patrik Martinec)
- **Rezultat:** vseh 16 testnih metod za kategorije (10 za storitev in 6 za kontroler; 18 zagonov skupaj zaradi treh vnosov parametričnega testa) uspešno prehaja.
- **Odkrite napake v kodi:** testi niso odkrili dodatnih napak v pravilih kategorij, zato popravek produkcijske kode ni bil potreben.
- **Kaj testi zagotavljajo:** pokriti so pozitivni in negativni scenariji dodajanja, preimenovanja, brisanja, unikatnosti imen, hierarhije ter statusnih kod 201, 200, 204, 400, 404 in 409.
- **Kaj ni pokrito z unit testi:** dejanske omejitve tujih ključev in unikatnosti v PostgreSQL so nadomeščene z mock repozitoriji; integracija z resnično bazo in ročni pregled uporabniškega vmesnika se preverita ločeno.
