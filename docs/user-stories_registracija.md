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
