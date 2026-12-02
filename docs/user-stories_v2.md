# US-4: Statistika porabe po kategorijah (PU6)
**Odgovorni član:** Mojca Ivanovič Kopecky\
**GitHub Issue:** [#20](https://github.com/frozozone/Aplikacija-za-spremljanje-stro-kov/issues/20)\
**Prioriteta:** Must Have\
**Ocenjena zahtevnost:** 8 (lestvica 1, 2, 3, 5, 8)\
**Status:** Done

| **Issue** | **Naloga**| **Prioriteta**| **Zahtevnost** |**Utemeljitev**| **Povezava merge-ov** |
|:---:|:---:|:---:|:---:|:---:|:---:|
|[#26](https://github.com/frozozone/Aplikacija-za-spremljanje-stro-kov/issues/26)| Backend: Statistika porabe po kategorijah | Must Have | 5 | Zahtevnejša obdelava podatkov iz baze, združevanje podkategorij v glavne kategorije, izračun skupne porabe in odstotkov, validacija parametrov ter enotski testi. | [Pull Request #28](https://github.com/frozozone/Aplikacija-za-spremljanje-stro-kov/pull/28) |\
|[#27](https://github.com/frozozone/Aplikacija-za-spremljanje-stro-kov/issues/27)| Frontend: Prikaz statistike porabe po kategorijah | Must Have | 3 | Izdelava uporabniškega vmesnika, izbira meseca in leta, prikaz tabele, izdelava obročnega SVG-grafa, dinamično določanje barv ter obravnava napak in praznih rezultatov. | [Pull Request #29](https://github.com/frozozone/Aplikacija-za-spremljanje-stro-kov/pull/29) |\

**Dodatni Pull Requesti (popravki):** [Pull Request #30](https://github.com/frozozone/Aplikacija-za-spremljanje-stro-kov/pull/30)

## Uporabniška zgodba (user story)
**_Kot_** študent z mesečnim prilivom **_želim_** v razdelku "Statistika" za izbran mesec v tabeli in na grafu videti, koliko denarja sem porabil v posamezni kategoriji in kolikšen delež skupne porabe to je, **_da_** imam vizualni pregled nad svojimi stroški.

## Sprejemni kriteriji (acceptance criteria)
- **AC1: Uspešen prikaz tabele**\
  **_Given:_** uporabnik `ana` ima za junij 2026 testne stroške (skupaj 838,03 €)\
  **_When:_** v glavi klikne `Statistika` ter v spustnih seznamih za mesec izbere `Junij` in za leto  `2026`\
  **_Then:_** tabela prikaže vrstice od največje do najmanjše porabe: `Stanovanje in gospodinjstvo 361,20 € (43,1 %)`, `Prevoz 141,80 € (16,9 %)`, `Hrana in pijača 106,35 € (12,7 %)`, `Naročnine in komunikacije 55,98 € (6,7 %)`, `Izobraževanje 51,80 € (6,2 %)`, `Zabava 44,50 € (5,3 %)`, `Zdravje in nega 29,40 € (3,5 %)`,`Šport in rekreacija 25,00 € (3,0 %)`, `Darila 22,00 € (2,6 %)`, v zadnji vrstici pa je `Skupaj 838,03 €`

- **AC2: Podkategorije se prištejejo glavni kategoriji**\
  **_Given:_** v juniju 2026 so stroški v podkategorijah Trgovina (47,85 €), Restavracije (48,30 €) in Kava in malica (6,70 €) ter strošek 3,50 € neposredno v kategoriji Hrana in pijača\
  **_When:_** uporabnik izbere junij 2026\
  **_Then:_** tabela ima eno vrstico `Hrana in pijača 106,35 €`, podkategorije se ne prikažejo kot ločene vrstice

- **AC3: Privzeti mesec je tekoči**\
  **_Given:_** uporabnik je na strani Stroški\
  **_When:_** klikne `Statistika`\
  **_Then:_** v spustnih seznamih za mesec in leto sta izbrana tekoči mesec in tekoče leto, prikazana je statistika zanj, brez dodatnega izbiranja

- **AC4: Graf ob tabeli**\
  **_Given:_** uporabnik ima za junij 2026 stroške v 9 kategorijah\
  **_When:_** izbere junij 2026\
  **_Then:_** poleg tabele je obročni (tortni) graf z 9 izseki, v sredini piše `Skupaj 838.03 €`, največji izsek je Stanovanje in gospodinjstvo (približno 43 % kroga), barva vsakega izseka pa je enaka barvni oznaki iste kategorije v tabeli

- **AC5: Opis izseka grafa**\
  **_Given:_** graf za junij 2026 je prikazan\
  **_When:_** uporabnik z miško pokaže na izsek Prevoz\
  **_Then:_** se prikaže opis `Prevoz: 141.80 € (16.9 %)`

- **AC6: Samo ena kategorija**\
  **_Given:_** v izbranem mesecu so stroški samo v eni glavni kategoriji (tudi če v več njenih podkategorijah)\
  **_When:_** uporabnik odpre statistiko\
  **_Then:_** graf je poln obroč v eni barvi, tabela pa ima eno vrstico z deležem 100,0 %

- **AC7: Menjava meseca**\
  **_Given:_** prikazana sta tabela in graf za junij 2026\
  **_When:_** uporabnik izbere drug mesec, v katerem so stroški\
  **_Then:_** se tabela in graf posodobita brez osveževanja strani

- **AC8: V izbranem mesecu ni stroškov**\
  **_Given:_** uporabnik nima nobenega stroška v januarju 2020\
  **_When:_** izbere januar 2020\
  **_Then:_** namesto tabele in grafa piše `Za prikaz statistike ni dovolj podatkov.`

- **AC9: Strežnik ne odgovori**\
  **_Given:_** backend ne teče ali vrne napako\
  **_When:_** uporabnik odpre `Statistika`\
  **_Then:_** v rdečem besedilu piše `Nalaganje statistike ni uspelo.`, tabele in grafa ni, aplikacija se ne sesuje

- **AC10: Neveljaven vnos**\
  **_Given:_** uporabnik kliče endpoint neposredno (npr. v Swaggerju)\
  **_When:_** pošlje `GET /statistika?leto=2026&mesec=13` (ali `mesec=abc`, ali samo `leto`)\
  **_Then:_** odgovor je 400 z `{"message": "Mesec mora biti med 1 in 12"}` (oziroma ustreznim sporočilom za drugo napako); v obrazcu neveljavnega vnosa ni mogoče izbrati, ker sta mesec (januar do december) in leto (2000 do 2100) izbrana iz spustnih seznamov

## Podrobnosti implementacije
**Baza:**
- Nove tabele ni. Statistika bere obstoječo tabelo `strosek` (povezano s `kategorija`, da se podkategorije lahko združijo z nadrejeno).
- Testni podatki za junij 2026 so že v `praktikum_baza.sql`, zato spremembe skripte niso potrebne.

**Backend:**
- `GET /statistika?leto=2026&mesec=6`: vrne 200 s seznamom, urejenim od največje do najmanjše vsote. Brez parametrov vrne tekoči mesec. Če v mesecu ni stroškov, vrne prazen seznam `[]`.
```json
[
  {"kategorijaId": 4, "kategorija": "Stanovanje in gospodinjstvo", "vsota": 361.20, "odstotek": 43.1},
  {"kategorijaId": 2, "kategorija": "Prevoz", "vsota": 141.80, "odstotek": 16.9}
]
```
- 400 z {"message": "..."} pri neveljavnem letu (izven 2000 do 2100), neveljavnem mesecu (izven 1 do 12), če je podan samo eden od parametrov, ali če ima parameter napačno obliko
- Izračun: vsote podkategorij se prištejejo glavni kategoriji, `odstotek = vsota / skupaj * 100`, zaokroženo na 1 decimalko (zaradi zaokroževanja se odstotki lahko ne seštejejo natanko v 100).
- Nove datoteke:
  - `controller/KontrolerStatistika.java`
  - `storitve/StoritevStatistika.java` (bere stroške privzetega uporabnika, ne računa)
  - `storitve/IzracunStatistike.java` (čist izračun in preverjanje meseca brez baze)
  - `storitve/StatistikaKategorije.java` (record ene vrstice)
  - `entitete/VsotaPoKategoriji.java` (record rezultata poizvedbe)
  - `IzracunStatistikeTest.java` (testi za AC1, AC2, AC6, AC8 in AC10)
- Spremenjeni datoteki: `entitete/StrosekBaza.java` (poizvedba `vsotaPoKategorijah`), `controller/ObravnavaNapak.java` (parameter napačne oblike vrne 400 v obliki `{"message": "..."}`).
- Dokler ni prijave, vse velja za privzetega uporabnika (ana).
- AC3, AC4, AC5, AC7 in AC9 se preverijo ročno v brskalniku.

**Frontend:**
- `App.jsx` preklaplja med razdelkoma Stroški in Statistika (in registracijo), `Header.jsx` ima gumba za preklop.
- `StranStatistika.jsx`: izbira meseca in leta (dva spustna seznama, privzeto tekoči mesec in tekoče leto), nalaganje, prikaz napake, prazno stanje ter graf ob tabeli. Tabela ima barvne oznake in vrstico `Skupaj`.
- Zastavica `preklicano` v `useEffect` prepreči, da bi počasen odgovor za prejšnji mesec prepisal trenutnega.
- `barveStatistike.js`: funkcija `barvaKategorije(indeks, stevilo)` izračuna barvo (`hsl`) iz mesta kategorije in števila kategorij, ki jo uporabljata graf in tabela. Fiksnega seznama barv ni, zato nove kategorije dobijo barvo same.
- Funkcija `naloziStatistiko` v `zaledje.js`.
- Obročni graf je narisan s SVG (brez dodatnih knjižnic)

**Dodatna razlaga:**
- Barve kategorij se izračunajo iz števila kategorij, zato jih ni treba ročno vzdrževati, ko se kategorije dodajajo.


# US-5: Registracija uporabnika (PU11)
**Odgovorni član:** Omar Gušmirović  
**Prioriteta:** Must have  
**Ocenjena zahtevnost:** 5 točk (lestvica 1, 2, 3, 5, 8)  
**GitHub Issue:** [#21](https://github.com/frozozone/Aplikacija-za-spremljanje-stro-kov/issues/21)

| Issue | Naloga | Prioriteta | Zahtevnost |
|---|---|---|---|
| [#21](https://github.com/frozozone/Aplikacija-za-spremljanje-stro-kov/issues/21) | US-5: Registracija uporabnika (celota) | Must have | 5 |
| [#22](https://github.com/frozozone/Aplikacija-za-spremljanje-stro-kov/issues/22) | Backend: endpoint POST /registracija | Must have | 2 |
| [#23](https://github.com/frozozone/Aplikacija-za-spremljanje-stro-kov/issues/23) | Frontend: obrazec za registracijo | Must have | 2 |
| [#24](https://github.com/frozozone/Aplikacija-za-spremljanje-stro-kov/issues/24) | Testi: registracija | Should have | 1 |

## Uporabniška zgodba

**_Kot_** študent, ki še nima računa, **_želim_** ustvariti svoj račun v aplikaciji, **_da_** lahko svoje stroške in mesečni priliv vodim ločeno od drugih uporabnikov.

## Pravila za vnos

| Polje | Pravilo |
|---|---|
| Ime, priimek | obvezno, največ 80 znakov |
| Uporabniško ime | obvezno, 3 do 50 znakov, samo črke brez šumnikov, številke, pika, podčrtaj in vezaj; velikost črk ni pomembna |
| E-pošta | obvezno, veljavna oblika, največ 254 znakov; velikost črk ni pomembna |
| Geslo | obvezno, vsaj 8 znakov in največ 72 bajtov (omejitev algoritma bcrypt) |
| Ponovitev gesla | obvezno, enaka geslu |

## Sprejemni kriteriji (Acceptance Criteria)

### AC1: Uspešna registracija

**_Given:_** uporabnik z uporabniškim imenom `luka` ali e-pošto `luka@example.com` še ne obstaja  
**_When:_** uporabnik vnese ime `Luka`, priimek `Horvat`, uporabniško ime `luka`, e-pošto `luka@example.com`, geslo in ponovitev gesla `geslo1234` ter klikne `Registracija`  
**_Then:_** izpiše se `"Registracija je uspela. Zdaj se lahko prijavite."`, v tabeli `uporabnik` je nov zapis z vlogo `Uporabnik`, v stolpcu `geslo_hash` pa je bcrypt hash in ne vneseno geslo

### AC2: Uporabniško ime je zasedeno (napaka)

**_Given:_** uporabnik `ana` že obstaja, ostala polja so pravilno izpolnjena  
**_When:_** uporabnik vnese uporabniško ime `Ana` in klikne `Registracija`  
**_Then:_** izpiše se `"Uporabniško ime je že zasedeno"`, nov račun ne nastane

### AC3: E-pošta je že v uporabi (napaka)

**_Given:_** uporabnik z e-pošto `ana@example.com` že obstaja, ostala polja so pravilno izpolnjena  
**_When:_** uporabnik vnese e-pošto `ANA@example.com` in klikne `Registracija`  
**_Then:_** izpiše se `"E-poštni naslov je že v uporabi"`, nov račun ne nastane

### AC4: Prekratko geslo (napaka)

**_Given:_** ostala polja so pravilno izpolnjena  
**_When:_** uporabnik v geslo in ponovitev vnese `abc1234` (7 znakov) in klikne `Registracija`  
**_Then:_** izpiše se `"Geslo mora imeti vsaj 8 znakov"`, nov račun ne nastane

### AC5: Gesli se ne ujemata (napaka)

**_Given:_** ostala polja so pravilno izpolnjena  
**_When:_** uporabnik vnese geslo `geslo1234` in ponovitev `geslo4321` ter klikne `Registracija`  
**_Then:_** izpiše se `"Gesli se ne ujemata"`, zahteva se na backend ne pošlje

### AC6: Manjkajoče obvezno polje (napaka)

**_Given:_** ostala polja so pravilno izpolnjena  
**_When:_** uporabnik pusti polje za ime prazno ali vanj vnese samo presledke in klikne `Registracija`  
**_Then:_** izpiše se `"Ime je obvezno"`, nov račun ne nastane, ostala vnesena polja ostanejo izpolnjena

### AC7: Neveljavna e-pošta (napaka)

**_Given:_** ostala polja so pravilno izpolnjena  
**_When:_** uporabnik vnese e-pošto `luka@` in klikne `Registracija`  
**_Then:_** izpiše se `"E-poštni naslov ni veljaven"`, nov račun ne nastane

### AC8: Neveljavno uporabniško ime (napaka)

**_Given:_** ostala polja so pravilno izpolnjena  
**_When:_** uporabnik vnese uporabniško ime `lu ka` ali `lu` in klikne `Registracija`  
**_Then:_** izpiše se `"Uporabniško ime mora imeti 3 do 50 znakov (črke brez šumnikov, številke, pika, podčrtaj, vezaj)"`, nov račun ne nastane

### AC9: Uporabnik si ne more sam dodeliti vloge

**_Given:_** uporabniško ime in e-pošta sta prosta, vsi podatki so veljavni  
**_When:_** nekdo v Swaggerju zahtevi za registracijo doda `"vloga": {"id": 2}` (Administrator)  
**_Then:_** račun nastane z vlogo `Uporabnik`

## Podrobnosti implementacije

### Baza

- sprememb sheme ni, uporabljata se obstoječi tabeli `uporabnik` in `vloga`
- `UNIQUE` na `uporabnisko_ime` in `email` je zadnja zaščita, če se dva hkrati registrirata z istimi podatki

### Backend

- `POST /registracija` ob uspehu vrne 201:
``` json
{"id": 4, "uporabniskoIme": "luka", "email": "luka@example.com", "ime": "Luka", "priimek": "Horvat", "vloga": "Uporabnik"}
```
- 400 pri neveljavnem vnosu, 409 pri zasedenem uporabniškem imenu ali e-pošti, oboje kot `{"message": "..."}` prek obstoječe datoteke `ObravnavaNapak.java`
- uporabniško ime in e-pošta se pred preverjanjem pretvorita v male črke, zato sta `Ana` in `ana` isto ime
- geslo se shrani samo kot bcrypt hash (`spring-security-crypto`), odgovor gesla in hasha ne vsebuje
- zahteva nima polja za vlogo, vloga je vedno `Uporabnik`
- `spring.mvc.log-resolved-exception=false`, da geslo ob neveljavnem vnosu ne pride v log
- nove datoteke:
```config/GesloConfig.java```,
```entitete/VlogaBaza.java```,
```storitve/RegistracijaZahteva.java```,
```storitve/UporabnikOdgovor.java```,
```storitve/StoritevUporabnik.java```,
```controller/KontrolerUporabnik.java```
- spremenjene datoteke: `entitete/UporabnikBaza.java`, `pom.xml`, `application.properties`

### Frontend

- nova komponenta `StranRegistracija.jsx`: obrazec, preverjanje ujemanja gesel in izpis sporočil
- gumb `Ustvari račun` v `Header.jsx` odpre registracijo, `Nazaj na stroške` pa jo zapre; preklop je v `App.jsx`
- nova funkcija `registriraj` v `zaledje.js`

### Testi

- `RegistracijaZahtevaTest.java`: pravila vnosa (AC1 do AC4, AC6 do AC8)
- `StoritevUporabnikTest.java`: hash, vloga in zasedenost (AC1 do AC3, AC9)
- `KontrolerUporabnikTest.java`: HTTP statusi in oblika odgovorov (AC1, AC2, AC4, AC9)
- AC5 se preveri ročno v brskalniku

### Dodatna razlaga

- prijave še ni, zato novi uporabnik po registraciji še ne dobi svojih stroškov; aplikacija še vedno uporablja privzetega uporabnika (ana)

# US-6: Upravljanje kategorij (PU10)
**Odgovorni član:** Patrik Martinec\
**GitHub Issue:** [#32](https://github.com/frozozone/Aplikacija-za-spremljanje-stro-kov/issues/32)\
**Prioriteta:** Must Have\
**Ocenjena zahtevnost:** 8 (lestvica 1, 2, 3, 5, 8)\
**Status:** In Progress

| **Issue** | **Naloga** | **Prioriteta** | **Zahtevnost** | **Utemeljitev** | **Povezava merge-ov** |
|:---:|:---:|:---:|:---:|:---:|:---:|
| [#X](https://github.com/frozozone/Aplikacija-za-spremljanje-stro-kov/issues/X) | Backend: CRUD operacije za kategorije in podkategorije | Must Have | 5 | Implementacija endpointov za dodajanje, preimenovanje in brisanje kategorij, preverjanje unikatnosti imen, preprečevanje brisanja kategorij z vezanimi stroški ali podkategorijami ter enotski testi. | [Pull Request #X](https://github.com/frozozone/Aplikacija-za-spremljanje-stro-kov/pull/X) |
| [#X](https://github.com/frozozone/Aplikacija-za-spremljanje-stro-kov/issues/X) | Frontend: Stran za upravljanje kategorij | Must Have | 3 | Izdelava vmesnika za hierarhični prikaz kategorij in podkategorij, obrazca za dodajanje, sprotno preimenovanje, potrditveno okno za brisanje ter izpis napak. | [Pull Request #X](https://github.com/frozozone/Aplikacija-za-spremljanje-stro-kov/pull/X) |

## Uporabniška zgodba (user story)
**_Kot_** administrator sistema **_želim_** dodajati nove kategorije in podkategorije ter preimenovati ali brisati obstoječe, **_da_** lahko urejam in prilagajam šifrant kategorij za beleženje stroškov v aplikaciji.

## Pravila za vnos

| Polje | Pravilo |
|---|---|
| Ime kategorije | obvezno, 2 do 60 znakov, ne sme vsebovati samo presledkov; unikatno (velikost črk ni pomembna) |
| Nadrejena kategorija (`nadrejenaId`) | neobvezno (`null` pomeni glavno kategorijo); če je podana, mora obstajati v bazi in ne sme biti podkategorija (največ 2 nivoja hierarhije) |

## Sprejemni kriteriji (acceptance criteria)

### AC1: Pregled obstoječih kategorij in podkategorij
**_Given:_** v bazi so shranjene glavne kategorije (npr. `Hrana in pijača`) in njihove podkategorije (npr. `Trgovina`, `Restavracije`)\
**_When:_** administrator v glavi klikne `Kategorije`\
**_Then:_** prikaže se seznam vseh glavnih kategorij z jasno prikazanimi pripadajočimi podkategorijami ter možnostma `Preimenuj` in `Izbriši` ob vsaki kategoriji

### AC2: Uspešno dodajanje nove glavne kategorije (Scenarij A)
**_Given:_** kategorija z imenom `Tehnologija` še ne obstaja\
**_When:_** administrator vnese ime `Tehnologija`, spustni seznam za nadrejeno kategorijo pusti prazen (`Brez (glavna kategorija)`) in klikne `Dodaj kategorijo`\
**_Then:_** kategorija `Tehnologija` se shrani v bazo kot glavna kategorija, seznam na strani se posodobi brez osveževanja, izpiše se potrditev `Kategorija uspešno dodana.`

### AC3: Uspešno dodajanje nove podkategorije (Scenarij A)
**_Given:_** glavna kategorija `Hrana in pijača` obstaja, podkategorija `Pekarna` pa še ne\
**_When:_** administrator vnese ime `Pekarna`, za nadrejeno kategorijo izbere `Hrana in pijača` in klikne `Dodaj kategorijo`\
**_Then:_** `Pekarna` se shrani v bazo z referenco na `Hrana in pijača` in se na seznamu prikaže kot njena podkategorija

### AC4: Dodajanje kategorije z imenom, ki že obstaja (Alternativni tok A5a - napaka)
**_Given:_** kategorija `Prevoz` že obstaja v bazi\
**_When:_** administrator vnese ime `prevoz` (ne glede na velikost črk) in klikne `Dodaj kategorijo`\
**_Then:_** zahteva se zavrne (HTTP 409), v rdečem besedilu se prikaže opozorilo `Kategorija s tem imenom že obstaja.`, nova kategorija ne nastane

### AC5: Uspešno preimenovanje kategorije (Scenarij B)
**_Given:_** na seznamu obstaja kategorija `Zabava` in ime `Prosti čas` še ni zasedeno\
**_When:_** administrator ob kategoriji `Zabava` klikne `Preimenuj`, vnese novo ime `Prosti čas` in potrdi spremembo\
**_Then:_** ime kategorije v bazi se posodobi na `Prosti čas`, seznam se takoj osveži, obstoječi stroški te kategorije pa ostanejo povezani z njo

### AC6: Neveljavno ime pri dodajanju ali preimenovanju (napaka)
**_Given:_** administrator dodaja novo kategorijo ali ureja obstoječo\
**_When:_** pusti polje za ime prazno, vnese samo presledke ali vnese manj kot 2 znaka (npr. `A`)\
**_Then:_** sprememba se ne shrani (HTTP 400), izpiše se opozorilo `Ime kategorije mora vsebovati med 2 in 60 znakov.`

### AC7: Uspešno brisanje neuporabljene kategorije (Scenarij C)
**_Given:_** kategorija `Testna kategorija` obstaja in nanjo ni vezan noben strošek niti podkategorija\
**_When:_** administrator klikne `Izbriši` in v potrditvenem oknu klikne `Potrdi brisanje`\
**_Then:_** kategorija se trajno izbriše iz baze in izgine s seznama

### AC8: Preklic brisanja kategorije (Alternativni tok C4a)
**_Given:_** administrator je ob kategoriji `Prevoz` kliknil `Izbriši` in odprto je potrditveno okno\
**_When:_** administrator klikne `Prekliči`\
**_Then:_** potrditveno okno se zapre, zahteva na strežnik se ne pošlje in kategorija `Prevoz` ostane nespremenjena

### AC9: Brisanje kategorije z vezanimi stroški (Izjema C6a - napaka)
**_Given:_** na kategorijo `Hrana in pijača` (ali katero od njenih podkategorij) je vezan vsaj en zabeležen strošek\
**_When:_** administrator klikne `Izbriši` in potrdi brisanje\
**_Then:_** strežnik zavrne brisanje (HTTP 409), v rdečem besedilu se prikaže opozorilo `Kategorije ni mogoče izbrisati, ker se uporablja pri zabeleženih stroških.`, kategorija ostane v bazi

### AC10: Brisanje glavne kategorije, ki ima podkategorije (napaka)
**_Given:_** glavna kategorija `Izobraževanje` nima neposrednih stroškov, ima pa podkategorijo `Knjige`\
**_When:_** administrator poskuša izbrisati glavno kategorijo `Izobraževanje`\
**_Then:_** strežnik zavrne brisanje (HTTP 409) in prikaže opozorilo `Kategorije ni mogoče izbrisati, ker vsebuje podkategorije. Najprej izbrišite podkategorije.`

## Podrobnosti implementacije

### Baza
- Sprememb sheme ni, uporablja se obstoječa tabela `kategorija` (stolpci `id`, `ime`, `nadrejena_id`) ter povezava s tabelo `strosek` (`kategorija_id`).
- Tuji ključ na `strosek.kategorija_id` deluje kot zadnja zaščita na nivoju baze pred brisanjem uporabljenih kategorij.

### Backend
- Endpointi v `KontrolerKategorija.java` (razširitev obstoječega ali nov kontroler za administracijo):
  - `GET /kategorije`: vrne seznam vseh kategorij in podkategorij.
  - `POST /kategorije`: ustvari novo kategorijo. Prejme `{"ime": "Pekarna", "nadrejenaId": 1}`, vrne `201 Created` s podatki nove kategorije.
  - `PUT /kategorije/{id}`: preimenuje obstoječo kategorijo. Prejme `{"ime": "Prosti čas"}`, vrne `200 OK` s posodobljeno kategorijo.
  - `DELETE /kategorije/{id}`: izbriše kategorijo, če ni vezana na stroške in nima podkategorij; vrne `204 No Content`.
- Validacija in statusne kode (prek obstoječe `ObravnavaNapak.java` v obliki `{"message": "..."}`):
  - `400 Bad Request`: prazno ali prekratko/predolgo ime, neveljaven `nadrejenaId` (npr. poskus dodajanja podkategorije pod drugo podkategorijo).
  - `404 Not Found`: kategorija s podanim `id` ne obstaja.
  - `409 Conflict`: ime že obstaja (primerjava brez upoštevanja velikih/malih črk in odvečnih presledkov), kategorija ima vezane stroške ali vsebuje podkategorije.
- Nove/spremenjene datoteke:
  - `controller/KontrolerKategorija.java`
  - `storitve/StoritevKategorija.java` (poslovna logika, preverjanje unikatnosti, vezanih stroškov in hierarhije)
  - `storitve/KategorijaZahteva.java` (DTO za vnos/preimenovanje)
  - `entitete/KategorijaBaza.java` (poizvedbe `existsByImeIgnoreCase`, `existsByNadrejenaId`)
  - `entitete/StrosekBaza.java` (poizvedba `existsByKategorijaId`)

### Frontend
- Nova komponenta `StranKategorije.jsx`:
  - Hierarhični prikaz glavnih kategorij in zamaknjenih podkategorij.
  - Obrazec na vrhu za dodajanje nove kategorije (vnosno polje za ime + spustni seznam za izbiro nadrejene glavne kategorije).
  - Možnost inline preimenovanja ob kliku na `Preimenuj` (vnosno polje s gumboma `Shrani` in `Prekliči`).
  - Potrditveno modalno okno ob kliku na `Izbriši` za preprečitev nenamernega brisanja.
- Posodobitev `Header.jsx` (nov gumb `Kategorije`) in `App.jsx` (preklop na pogled `StranKategorije`).
- Nove funkcije v `zaledje.js`: `dodajKategorijo`, `preimenujKategorijo`, `izbrisiKategorijo`.

### Testi
- `StoritevKategorijaTest.java`: enotski testi za dodajanje, preimenovanje, brisanje, zaznavo duplikatov in zavrnitev brisanja ob vezanih stroških ali podkategorijah (AC2, AC3, AC4, AC5, AC6, AC7, AC9, AC10).
- `KontrolerKategorijaTest.java`: preverjanje HTTP statusnih kod (`201`, `200`, `204`, `400`, `404`, `409`) in JSON odgovorov.
- AC1 in AC8 se preverita ročno v brskalniku.

### Dodatna razlaga
- Ker avtentikacija in avtorizacija še nista implementirani (prijava je v ločeni zgodbi), je zavihku `Kategorije` trenutno mogoče dostopati neposredno iz navigacijske vrstice brez prijave v administratorski račun.
