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

## Registracija uporabnika (PU11)
**Odgovorni član:** Omar Gušmirović

Testi so razdeljeni na tri plasti registracije: preverjanje vnosa, logika storitve in HTTP endpoint. Noben ne potrebuje baze ali zagona celotne aplikacije.\
Uporabljene anotacije: `@Test`, `@DisplayName`, `@ParameterizedTest`, `@ValueSource`, `@BeforeEach`, `@WebMvcTest`, `@MockBean`, `@Autowired`

### RegistracijaZahtevaTest (preverjanje vnosa)
Testiranje zapisa `RegistracijaZahteva`: validator preveri anotacije (`@NotBlank`, `@Email`, `@Pattern`, `@Size`) in poenotenje vnosa.

| **Test** | **Vhod** | **Pričakovano** | **Zakaj je pomemben** |
|:---:|:---:|:---:|:---:|
| `veljavenVnosNimaNapak` (AC1) | `Luka`, `luka`, `luka@example.com`, `geslo1234` | brez napak | pozitiven primer, pravilen obrazec mora skozi |
| `imeInEpostaSePretvoritaVMaleCrke` (AC2, AC3) | ` Ana `, ` ANA@example.com ` | `ana`, `ana@example.com` | prepreči, da bi `Ana` in `ana` bila dva različna računa |
| `presledkiVGesluOstanejo` | geslo ` geslo1234 ` | geslo ostane nespremenjeno | uporabnik se mora kasneje prijaviti s točno tistim, kar je vpisal |
| `prekratkoGeslo` (AC4) | geslo s 7 znaki | `"Geslo mora imeti vsaj 8 znakov"` | negativen primer, robna dolžina gesla |
| `manjkajoceIme` (AC6, parametričen, 2 zagona) | `""` in `"   "` | `"Ime je obvezno"` | obvezno polje, tudi kadar vsebuje samo presledke |
| `neveljavnaEposta` (AC7) | `luka@` | `"E-poštni naslov ni veljaven"` | negativen primer, napačna oblika e-pošte |
| `neveljavnoUporabniskoIme` (AC8, parametričen, 3 zagoni) | `lu ka`, `lu`, `špela` | sporočilo o dovoljenih znakih in dolžini | presledek, prekratko ime in šumnik niso dovoljeni |
| `praznoUporabniskoImeJaviSamoEnoNapako` | prazno uporabniško ime | samo `"Uporabniško ime je obvezno"` | uporabnik ne dobi dveh nasprotujočih si sporočil hkrati |
| `toStringNeIzpiseGesla` | zahteva z geslom `geslo1234` | `toString()` gesla ne vsebuje | varnost, geslo ne sme priti v log |

### StoritevUporabnikTest (logika registracije)
Testiranje razreda `StoritevUporabnik`: baza je nadomeščena z Mockito mock objekti, kodirnik gesel je pravi bcrypt.

| **Test** | **Vhod** | **Pričakovano** | **Zakaj je pomemben** |
|:---:|:---:|:---:|:---:|
| `uspesnaRegistracija` (AC1, AC9) | veljavna zahteva | vloga `Uporabnik`, v bazo se shrani bcrypt hash (`$2a$...`), ki ustreza geslu | geslo se nikoli ne shrani v čisti obliki, vloge si uporabnik ne izbere sam |
| `zasedenoUporabniskoIme` (AC2) | uporabniško ime že obstaja | 409, `"Uporabniško ime je že zasedeno"`, nič se ne shrani | negativen primer, ni podvojenih računov |
| `zasedenaEposta` (AC3) | e-pošta že obstaja | 409, `"E-poštni naslov je že v uporabi"`, nič se ne shrani | negativen primer, ena e-pošta pripada enemu računu |
| `hkratnaRegistracijaVrne409` | baza ob shranjevanju vrne kršitev UNIQUE | 409 namesto 500 | robni primer, dva uporabnika se hkrati registrirata z istim imenom |
| `gesloZVecKot72BajtiJeZavrnjeno` | 37 × `č` (74 bajtov) | 400, nič se ne shrani | bcrypt upošteva samo prvih 72 bajtov, zato bi daljše geslo tiho odrezal |
| `gesloZNatanko72BajtiJeSprejeto` | 72 × `a` (72 bajtov) | registracija uspe | robni primer, meja je še dovoljena |

### KontrolerUporabnikTest (endpoint POST /registracija)
Testiranje razreda `KontrolerUporabnik` z `@WebMvcTest` in `MockMvc`: naloži se samo kontroler, storitev je nadomeščena z `@MockBean`.

| **Test** | **Vhod** | **Pričakovano** | **Zakaj je pomemben** |
|:---:|:---:|:---:|:---:|
| `uspehVrne201BrezGeslaInPrezrePoslanoVlogo` (AC1, AC9) | veljavno JSON telo z dodano `vloga: {id: 2}` | 201, vloga `Uporabnik`, v odgovoru ni `geslo` ne `gesloHash` | pravilen HTTP status, geslo ne zapusti strežnika |
| `neveljavenVnosVrne400InNeKliceStoritve` (AC4) | geslo s 7 znaki | 400, `{"message": "Geslo mora imeti vsaj 8 znakov"}`, storitev ni poklicana | neveljaven vnos se ustavi že pri validaciji |
| `zasedenoImeVrne409` (AC2) | storitev vrže napako 409 | 409, `{"message": "Uporabniško ime je že zasedeno"}` | frontend dobi napako v pričakovani obliki in jo lahko prikaže |

### ANALIZA USPEŠNOSTI (Omar Gušmirović)
- **Rezultat:** vseh 18 testnih metod (9 za vnos, 6 za storitev, 3 za endpoint; skupaj 21 zagonov zaradi parametričnih testov) uspešno prehaja (`./mvnw test` -> `BUILD SUCCESS`).
- **Odkrite napake v kodi:** testi niso odkrili napak v kodi registracije, zato popravki niso bili potrebni. Potrdili so, da varovala, ki so bila v kodo dodana že ob razvoju, delujejo: zavrnitev gesla, daljšega od 72 bajtov, vrnitev 409 namesto 500 pri hkratni registraciji in to, da geslo ni izpisano v `toString()` ali vrnjeno v odgovoru.
- **Kaj testi zagotavljajo:** geslo se vedno shrani samo kot bcrypt hash, uporabnik dobi vedno vlogo `Uporabnik`, podvojeni računi niso mogoči, ob napačnem vnosu pa uporabnik dobi jasno sporočilo in ustrezen HTTP status (400 ali 409).
- **Kaj ni pokrito z unit testi:** preverjanje, ali se gesli ujemata (AC5), ki poteka na frontendu in se preveri ročno v brskalniku, ter dejanske omejitve UNIQUE v PostgreSQL, ki so v testih nadomeščene z mock objekti.
