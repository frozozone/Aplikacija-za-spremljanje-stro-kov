# Aplikacija za spremljanje stroškov

Projekt pri predmetu razvoj informacijskih sistemov. Gre za preprosto spletno aplikacijo, kjer si lahko zapisuješ svoje stroške (npr. kava, najemnina, bencin) in jih razvrstiš po kategorijah.

## O projektu

Ideja je, da imaš na enem mestu pregled, na kaj zapravljaš denar.

Kaj aplikacija dela:
- dodajanje novega stroška (naziv, znesek, datum, čas, kategorija, način plačila, opis),
- urejanje in brisanje stroškov,
- prikaz stroškov po straneh, najnovejši so na vrhu,
- filtriranje po kategoriji (filter po glavni kategoriji pokaže tudi stroške njenih podkategorij),
- iskanje po nazivu

Aplikacija ima tri dele: frontend (kar vidi uporabnik), backend (REST API) in bazo.
## Imena članov ekipe
- Omar Gušmirović
- Mojca Ivanovič Kopecky
- Patrik Martinec
## Vizija projekta

### Opis rešitve

Aplikacija je namenjena predvsem študentom, ki vsak mesec dobijo podoben znesek (npr. štipendija, žepnina, študentsko delo). Uporabna je tudi za vse druge, ki imajo reden mesečni priliv.

Problem, ki ga rešuje: sredi meseca ugotoviš, da ti je ostalo npr. 30 €, do naslednjega priliva pa je še 10 ali 15 dni.

Aplikacija ti zato vsak dan pove, koliko lahko še porabiš oz. dnevni limit, da ti denar zdrži do konca meseca. Za nazaj pa pokaže, za kaj si denar porabil.

Priporočeni dnevni limit se izračuna tako:

*dnevni limit = (mesečni priliv − porabljeno ta mesec) / preostali dnevi v mesecu*

Primer: če imaš 600 € priliva in si do 15. v mesecu porabil 300 €, ti za preostalih 15 dni ostane 300 €, torej 20 € na dan.

Dnevni limit se vsak dan izračuna na novo. Če danes porabiš manj, je jutri dnevni limit višji, če porabiš več, je nižji.

#### Ključne funkcionalnosti

Že narejeno:
- pregled stroškov po straneh (PU1),
- iskanje po nazivu in filtriranje po kategoriji (PU2),
- urejanje (PU3), dodajanje in brisanje stroškov (PU4) z izbiro kategorije (PU5)
- vnos mesečnega priliva (PU7), prikaz priporočenega dnevnega limita (PU9) in opozorilo pred shranjevanjem stroška, ki preseže dnevni limit (PU8)
- registracija uporabnika (PU11); prijave še ni
- upravljanje kategorij in podkategorij (PU10)
- pregled porabe po kategorijah za izbran mesec in za obdobje (zadnji 3 meseci, to leto ali po meri) ter poraba po mesecih izbranega leta s povprečjem na mesec, ki upošteva samo mesece s stroški (PU6); če v izbranem obdobju ni stroškov, se izpiše sporočilo "Za prikaz statistike ni dovolj podatkov."
- backend endpoint za primerjavo porabe po kategorijah med dvema mesecema (`GET /statistika/primerjava?mesecA=YYYY-MM&mesecB=YYYY-MM`), vključno z razliko in odstotno spremembo

Načrtovano:
- povezava zavihka Primerjava v frontend-u z endpointom `/statistika/primerjava` (zavihek za zdaj izpiše "V izdelavi")

### Obseg rešitve in morebitne omejitve

Aplikacija pokriva vnos stroškov, izračun dnevnega limita za tekoči koledarski mesec in pregled porabe za izbran mesec, poljubno obdobje ali po mesecih izbranega leta.

Omejitve:
- stroške uporabnik vnaša ročno, povezave z banko ni,
- podprta je ena valuta, dnevni limit se vedno računa za koledarski mesec,
- namenjena je rednim mesečnim prilivom; pri nerednih (npr. honorarji) limit ni smiseln,
- limit je samo priporočilo, aplikacija vnosa stroška ne prepreči,
- limit je točen šele, ko so vneseni večji stroški (npr. najemnina), zato jih je najbolje vnesti takoj na začetku meseca,
- varčevalnih ciljev ni; če želiš nekaj prihraniti, vpišeš ustrezno nižji priliv,
- napovedi porabe ni,
- prijave uporabnikov še ni, zato priliv in limit veljata za privzetega uporabnika

### Besednjak

| Izraz | Razlaga |
|---|---|
| **Strošek** | En vnos porabljenega denarja z nazivom, zneskom, datumom, kategorijo in načinom plačila (čas in opis sta neobvezna). Npr. "Kosilo, 12,00 €, 7. 6. 2026, Restavracije, plačilna kartica". |
| **Kategorija** | Glavna skupina, v katero razvrstiš strošek, da vidiš, za kaj zapravljaš. Npr. Hrana in pijača, Prevoz, Zabava. |
| **Podkategorija** | Natančnejša kategorija znotraj glavne kategorije; filter po glavni kategoriji pokaže tudi stroške njenih podkategorij. Npr. Prevoz > Gorivo. |
| **Način plačila** | Kako je bil strošek plačan. Npr. gotovina, plačilna kartica ali bančno nakazilo. |
| **Mesečni priliv** | Znesek, ki ga uporabnik redno dobi vsak mesec in iz katerega se računa dnevni limit. Npr. štipendija 600 €. |
| **Porabljeno ta mesec** | Vsota vseh uporabnikovih stroškov od začetka tekočega koledarskega meseca do danes. |
| **Preostali znesek** | Koliko denarja še ostane do konca meseca (mesečni priliv − porabljeno ta mesec). Npr. 600 € − 300 € = 300 €. |
| **Preostali dnevi** | Število dni, ki jih je treba še pokriti do konca tekočega meseca. Npr. v 30-dnevnem mesecu jih je po 15. dnevu še 15. |
| **Priporočeni dnevni limit** | Znesek, ki ga lahko porabiš na dan, da ti denar zdrži do konca meseca (preostali znesek / preostali dnevi); vsak dan se izračuna na novo. Npr. 300 € / 15 dni = 20 € na dan. |
| **Preseganje limita** | Ko bi z novim stroškom porabil več od priporočenega limita, te aplikacija opozori, vnosa pa ne prepreči. Npr. limit je 20 €, vneseš strošek 35 €. |
| **Uporabnik** | Oseba z računom v aplikaciji, ki vnaša in pregleduje svoje stroške ter mesečni priliv. |
| **Administrator** | Uporabnik z vlogo Administrator, ki poleg tega upravlja kategorije in podkategorije. |

## Diagram primerov uporabe (DPU)

Diagram prikazuje ključne funkcionalnosti v načrtovani različici aplikacije.

![Diagram primerov uporabe](docs/DPU/dpu.png)

**Že implementirane funkcionalnosti:**\
PU1: pregled stroškov\
PU2: iskanje in filtriranje stroškov\
PU3: dodajanje stroška\
PU4: urejanje in brisanje stroška\
PU5: izbira kategorije\
PU6: pregled statistike po kategorijah (za mesec ali obdobje) in porabe po mesecih izbranega leta\
PU7: vnos mesečnega priliva\
PU8: opozorilo o preseganju priporočenega dnevnega limita\
PU9: prikaz priporočenega dnevnega limita\
PU11: registracija uporabnika

**Načrtovane funkcionalnosti:**\
PU12: prijava uporabnika\
PU13: odjava uporabnika

Akterja:
- Neprijavljen uporabnik, ki se lahko registrira ali prijavi v aplikacijo.
- Prijavljen uporabnik, ki upravlja stroške in mesečni priliv, vidi priporočeni dnevni limit, statistiko porabe in se lahko odjavi.
- Administrator, ki upravlja kategorije

Povezave:
- `<<include>>`: dodajanje stroška (PU3) ter urejanje in brisanje stroška (PU4) vedno vključujeta izbiro kategorije (PU5)
- `<<extend>>`: iskanje in filtriranje stroškov (PU2) razširja pregled stroškov (PU1)
- `<<extend>>`: opozorilo o preseganju priporočenega dnevnega limita (PU8) razširja dodajanje stroška (PU3), vendar samo če strošek preseže dnevni limit

## Podroben opis primerov uporabe:
[Opis primerov uporabe](docs/DPU/Primeri_uporabe_PU-01_PU-10.pdf)
## Uporabniške zgodbe:
[Uporabniške zgodbe](docs/user-stories.md)\
[Uporabniške zgodbe 2](docs/user-stories_v2.md)\
[Scrum v1: US-7 Statistične analize porabe](docs/scrum_v1.md)
## Razredni diagram:
![Razredni diagram](docs/Razredni-diagram/Class_Diagram.svg)

[Diagram v polni velikosti](docs/Razredni-diagram/Class_Diagram.svg) · [Opis razrednega diagrama](docs/class_diagram.md)
## Uporabljene tehnologije
Backend:
- Java 21
- Spring Boot 3.2.5 (Spring Web, Spring Data JPA, Validation, Spring Security Crypto za bcrypt)
- Postgres: 16
- Swagger (springdoc-openapi 2.2.0)
- Maven 3.9.16 (prek Maven Wrapperja 3.3.4; Mavena ni treba namestiti posebej)

Frontend:
- React 19.3
- Vite 8.3
- Bootstrap 5.3
- ESLint 10.13

Baza in orodja:
- PostgreSQL 16 (teče v Dockerju)
- Docker Desktop
- Node.js 22 ali novejši
- VS Code in DataGrip

## Struktura projekta
```
.
├── backend/                                # Spring Boot aplikacija
│   ├── src/main/java/com/example/backend/
│   │   ├── BackendApplication.java         # zažene aplikacijo
│   │   ├── controller/                     # kontrolerji z endpointi
│   │   │   ├── KontrolerDnevniLimit.java 
│   │   │   ├── KontrolerKategorija.java    # pregled in upravljanje kategorij
│   │   │   ├── KontrolerNacinPlacila.java  # vrne seznam načinov plačila
│   │   │   ├── KontrolerPriliv.java
│   │   │   ├── KontrolerStatistika.java
│   │   │   ├── KontrolerStrosek.java       # dodajanje, branje, urejanje, brisanje stroškov
│   │   │   ├── KontrolerUporabnik.java     # registracija uporabnika
│   │   │   └── ObravnavaNapak.java         # napake iz kontrolerjev vrne kot {"message": "..."}
│   │   ├── entitete/                       # entitete (tabele) in dostop do baze
│   │   │   ├── Kategorija.java             # tabela kategorija (z nadrejeno kategorijo)
│   │   │   ├── KategorijaBaza.java         # JpaRepository + kategorije po abecedi
│   │   │   ├── NacinPlacila.java           # tabela nacin_placila
│   │   │   ├── NacinPlacilaBaza.java       # JpaRepository + načini plačila po abecedi
│   │   │   ├── Priliv.java
│   │   │   ├── PrilivBaza.java 
│   │   │   ├── Strosek.java                # tabela strosek
│   │   │   ├── StrosekBaza.java            # JpaRepository + findByKategorija
│   │   │   ├── Uporabnik.java              # tabela uporabnik
│   │   │   ├── UporabnikBaza.java          # JpaRepository + iskanje po uporabniškem imenu, zasedenost imena in e-pošte
│   │   │   ├── Vloga.java                  # tabela vloga
│   │   │   ├── VlogaBaza.java              # JpaRepository + iskanje po nazivu
│   │   │   ├── VsotaPoKategoriji.java
│   │   │   └── VsotaPoMesecu.java          # vsota stroškov v enem mesecu (rezultat poizvedbe)
│   │   ├── storitve/
│   │   │   ├── DnevniLimitOdgovor.java
│   │   │   ├── IzracunDnevnegaLimita.java
│   │   │   ├── IzracunMesecev.java         # dopolni mesece brez stroškov in izračuna povprečje
│   │   │   ├── IzracunPrimerjave.java       # združi kategorije ter izračuna razliko in spremembo
│   │   │   ├── IzracunStatistike.java
│   │   │   ├── KategorijaZahteva.java
│   │   │   ├── PrilivZahteva.java
│   │   │   ├── RegistracijaZahteva.java
│   │   │   ├── StatistikaKategorije.java
│   │   │   ├── StatistikaMesecev.java      # odgovor GET /statistika/meseci (12 mesecev in povprečje)
│   │   │   ├── PrimerjavaKategorij.java     # ena vrstica primerjave dveh mesecev
│   │   │   ├── StoritevDnevniLimit.java
│   │   │   ├── StoritevKategorija.java
│   │   │   ├── StoritevPriliv.java
│   │   │   ├── StoritevStatistika.java     # statistika in primerjava mesecev
│   │   │   ├── StoritevUporabnik.java
│   │   │   └── UporabnikOdgovor.java 
│   │   └── config/
│   │       ├── GesloConfig.java            # bcrypt kodirnik gesel
│   │       └── CorsConfig.java             # dovoli, da frontend kliče backend
│   ├── src/main/resources/
│   │   └── application.properties          # povezava na bazo, Swagger in privzeti uporabnik
│   ├── src/test/java/com/example/backend/  # unit testi (JUnit 5 + Mockito)
│   │   ├── controller/
│   │   │   └── KontrolerKategorijaTest.java    # endpointi kategorij
│   │   └── storitve/
│   │       ├── IzracunDnevnegaLimitaTest.java  # dnevni limit
│   │       ├── IzracunMesecevTest.java         # poraba po mesecih
│   │       ├── IzracunPrimerjaveTest.java      # primerjava kategorij med meseci
│   │       ├── IzracunStatistikeTest.java      # statistika za mesec in obdobje
│   │       ├── StoritevKategorijaTest.java     # upravljanje kategorij
│   │       └── StoritevUporabnikTest.java      # logika registracije
│   ├── mvnw, mvnw.cmd                      # Maven Wrapper
│   └── pom.xml                             # knjižnice backenda
├── frontend/                               # React aplikacija
│   ├── src/
│   │   ├── main.jsx                        # vstopna točka
│   │   ├── App.jsx                         # ogrodje strani, preklop med stroški in registracijo
│   │   ├── Header.jsx                      # glava strani
│   │   ├── StranStroski.jsx                # glavna stran: nalaganje podatkov, iskanje, filter, strani
│   │   ├── barveStatistike.js
│   │   ├── StranStatistika.jsx             # stran Statistika z zavihki
│   │   ├── StatistikaMesec.jsx             # zavihek Mesec: poraba po kategorijah za izbran mesec
│   │   ├── StatistikaObdobje.jsx           # zavihek Obdobje: zadnji 3 meseci, to leto ali po meri
│   │   ├── StatistikaMeseci.jsx            # zavihek Po mesecih: stolpčni graf in povprečje
│   │   ├── StatistikaPrimerjava.jsx        # zavihek Primerjava (še v izdelavi)
│   │   ├── PrikazStatistike.jsx            # skupna tabela in obročni graf za zavihka Mesec in Obdobje
│   │   ├── StranRegistracija.jsx           # obrazec za registracijo
│   │   ├── StranKategorije.jsx             # upravljanje kategorij in podkategorij
│   │   ├── TabelaStroskov.jsx              # tabela stroškov z gumboma za urejanje in brisanje
│   │   ├── ObrazecNovStrosek.jsx           # obrazec za dodajanje stroška
│   │   ├── ModalUrejanjeStroska.jsx        # okno za urejanje stroška
│   │   ├── OpozoriloLimitModal.jsx         # potrditev shranjevanja ob preseženem dnevnem limitu
│   │   ├── PoljaStroska.jsx                # polja, skupna obrazcu in oknu za urejanje
│   │   ├── IzbirniSeznam.jsx               # spustni seznam (kategorije, načini plačila)
│   │   ├── KarticaDnevniLimit.jsx
│   │   ├── ObrazecPriliv.jsx
│   │   ├── pomozneFunkcije.js              # datum, čas, preverjanje obrazca, izpis zneska
│   │   ├── zaledje.js                      # vsi klici na backend
│   │   └── index.css                       # stili
│   ├── vite.config.js                      # nastavitve Vite
│   └── package.json                        # knjižnice frontenda
├── baza/baza-setup/
│   ├── docker-compose.yml                  # zažene PostgreSQL v Dockerju
│   └── praktikum_baza.sql                  # ustvari tabele in vstavi testne podatke
├── docs/
│   ├── class_diagram.md
│   ├── scrum_v1.md                         # scrum za US-7 (statistične analize porabe)
│   ├── user-stories.md
│   ├── user-stories_v2.md
│   ├── DPU                                 # diagram primerov uporabe
|   │   ├── Primeri_uporabe_PU-01_PU-13.docx
|   │   ├── Primeri_uporabe_PU-01_PU-13.pdf
|   │   └── dpu.png
│   ├── Razredni-diagram
|   │   └── Class_Diagram.svg
│   ├── screenshoti/                        # screenshoti testiranja endpointov
│   └── brezveze/                           # poročilo vaje
├── testiranje/
│   └── porocilo_testiranja.md              # poročilo o unit testiranju
└── .env.example                            # predloga za okoljske spremenljivke (podatki za bazo)
```

**Opombe:**
- Vse `...Baza` datoteke dedujejo od `JpaRepository`, zato že imajo osnovne metode (`findAll`, `findById`, `save`, `deleteById`). `StrosekBaza` ima še `findByKategorija`, ki vrne stroške izbrane kategorije in vseh njenih podkategorij.
- Tabele v bazi so: `strosek`, `kategorija`, `nacin_placila`, `uporabnik` in `vloga`.
- `praktikum_baza.sql` je samo ime datoteke. S praktikumom nima zveze, ima le podobno konfiguracijo.

Kje so pomembne stvari:
- endpointi so v mapi backend/.../controller
- uporabnik, geslo in ime baze so v datoteki .env (ta ni v gitu), application.properties jih samo prebere
- klici na backend so v frontend/src/zaledje.js
- tabele in testni podatki so v praktikum_baza.sql

## Navodila za nameščanje in zagon

### Predpogoji

Na računalniku moraš imeti nameščeno:
- Git,
- Javo (JDK 21; na JDK 25 del testov pade, ker Mockito v tej različici tam ne deluje),
- Node.js 22 ali novejši (zraven pride tudi npm) naložimo v mapo frontend,
- Docker Desktop,
- po želji DataGrip za pregled baze

### 1. Prenos projekta
*git clone https://github.com/frozozone/Aplikacija-za-spremljanje-stro-kov.git*

*cd Aplikacija-za-spremljanje-stro-kov*

### 2. Okoljske spremenljivke

Uporabnik in geslo za bazo nista v gitu, ker ne spadata v javni repozitorij. Namesto tega so v datoteki .env v korenu projekta, ki jo moraš ustvariti sam.

V korenu projekta skopiraj predlogo:

*copy .env.example .env*

Nato odpri .env in vpiši svoje podatke, npr.:
- POSTGRES_USER=admin
- POSTGRES_PASSWORD=tvoje_geslo
- POSTGRES_DB=praktikum_baza

To datoteko uporabljata oba, Docker (ko ustvari bazo) in backend (ko se poveže na bazo), zato podatke vpišeš samo enkrat.

Poleg tega **mora biti** nastavljena sistemska spremenljivka JAVA_HOME, ki kaže na mapo, kjer je nameščena Java (npr. C:\Program Files\Java\jdk-21). Brez nje mvnw ne deluje. Preveriš jo z ukazom:

*echo %JAVA_HOME%*

### 3. Zagon baze
Docker Desktop mora biti prižgan. V mapi baza/baza-setup poženi:

*docker compose up -d*

Ob prvem zagonu se samodejno ustvarijo tabele in testni podatki. Z ukazom *docker ps* preveriš, ali container "praktikum" teče (status mora biti Up).

Za povezavo na bazo (npr. v DataGripu) uporabiš host localhost, port 5432 ter ime baze, uporabnika in geslo iz .env.

Če imaš na portu 5432 že kakšno drugo bazo, jo najprej ustavi.

Skripta praktikum_baza.sql se izvede samo, ko se container ustvari prvič. Če se skripta spremeni (npr. nove tabele), moraš container in njegove podatke pobrisati in ga ustvariti znova (vsi podatki v bazi se izgubijo):

*docker compose down -v*

*docker compose up -d*

Testni uporabniki v bazi (vsi imajo geslo *geslo123*, shranjeno kot bcrypt hash; prijave v aplikaciji še ni):
- admin - vloga Administrator (zaenkrat nima dodatnih pravic)
- ana - večina testnih stroškov
- marko - nekaj stroškov

Dokler prijava ni narejena, aplikacija prikaže stroške vseh uporabnikov, nove stroške pa shrani uporabniku, ki je nastavljen v application.properties (aplikacija.privzeti-uporabnik, privzeto ana).

### 4. Zagon backenda

V novem terminalu pojdi v mapo backend in poženi:

*mvnw spring-boot:run*

ALI

*mvn spring-boot:run* če imaš ustrezni Maven naložen

(Ukazi v teh navodilih so za cmd. Če uporabljaš PowerShell, npr. terminal v VS Code, je isto samo z drugo sintakso recimo: *.\mvnw spring-boot:run*.)

Backend teče na http://localhost:8080, seznam vseh endpointov pa je v Swaggerju na http://localhost:8080/swagger-ui.html

### 5. Zagon frontenda

V novem terminalu pojdi v mapo frontend in poženi:

*npm install* (če še nimaš) za node modules

*npm run dev*

Ukaz npm install je treba pognati samo prvič. Aplikacijo nato odpreš v brskalniku na **http://localhost:5173**

Vrstni red zagona je pomemben: najprej baza, nato backend, na koncu frontend.

## Testiranje

**Enotski testi zaledja:** testi so urejeni po paketih funkcionalnosti v mapi `backend/src/test/java/com/example/backend/`, poročilo o testiranju pa je v novi mapi `testiranje/`.

- Unit testi so v mapi [backend/src/test/java/com/example/backend/](backend/src/test/java/com/example/backend/) (JUnit 5, Mockito, Spring `@WebMvcTest`).
- Poročilo (opis testov, odgovorni člani in analiza uspešnosti) je v [testiranje/porocilo_testiranja.md](testiranje/porocilo_testiranja.md).

Testi ne potrebujejo baze ali Dockerja, ker je baza nadomeščena z mock objekti. Poženeš jih v mapi backend:

*mvnw test*

| Član | Funkcionalnost | Testne datoteke |
|---|---|---|
| Mojca Ivanovič Kopecky | dnevni limit, statistika za mesec in obdobje | `IzracunDnevnegaLimitaTest`, `IzracunStatistikeTest` |
| Omar Gušmirović | registracija uporabnika, poraba po mesecih | `StoritevUporabnikTest`, `IzracunMesecevTest` |
| Patrik Martinec | upravljanje kategorij | `StoritevKategorijaTest`, `KontrolerKategorijaTest` |

## Navodila za razvijalce

### Veje

V veji main je vedno koda, ki deluje. Za vsako novo stvar naredimo svojo vejo:
- feature/ime - nova funkcionalnost, npr. feature/filter-po-datumu
- hotfix/ime - popravek napake, npr. hotfix/brisanje-stroska

### Potek dela

1. Pred začetkom dela poberi najnovejšo verzijo:

   *git pull*

2. Naredi novo vejo in se prestavi vanjo:

   *git checkout -b feature/ime-funkcionalnosti*

3. Ko končaš s spremembami:

   *git status*

   *git add .*

   *git commit -m "feat: kratek opis"*

   *git push origin feature/ime-funkcionalnosti*

4. Ko vse deluje, vejo združiš v main (na GitHubu odpreš Pull Request ali pa lokalno):

   *git checkout main*

   *git merge feature/ime-funkcionalnosti*

   *git push*

### Commit sporočila

Prva vrstica naj bo kratka (do približno 50 znakov) in naj se začne s tipom spremembe:
- feat: nova funkcionalnost, npr. "feat: dodano filtriranje po kategoriji"
- fix: popravek napake, npr. "fix: brisanje stroška ne osveži tabele"
- docs: spremembe v dokumentaciji, npr. "docs: posodobljen README"
- refactor: preurejena koda, ki ne spremeni delovanja

### Nekaj pravil

- pred pushom preveri, da se projekt zažene (vsi trije terminali morajo delati)
- en commit naj bo ena smiselna sprememba, raje več manjših kot en ogromen
- ne pushaj datotek, ki so v .gitignore (node_modules, target, dist, .env, Word dokumenti in druge stvari, ki niso potrebne za projekt)
- gesel in drugih skrivnosti nikoli ne pišemo v kodo, ampak v .env

## Standardi kodiranja

- imena spremenljivk, metod in razredov so v slovenščini in smiselno in intuitivno poimenovane, npr. dodajStrosek, izbranaKategorija in brez okrajšav recimo dodStros namesto dodajStrosek
- če koda ni takoj jasna in intuitivna, je zraven kratek komentar, ki opiše delovanje drugače pa samo informativni komentar nad blokom kode (nepotrebni komentar ki opisuje to kar nam že pove sintaksa je odveč)
- če si nek velik blok kode mergal na main vejo ali pa pač delaš na njem, zapiši kdaj je bil merge izveden, in kdo ga je izvedel, ter kdo je kodo pisal recimo nekaj takega: ```//Merge 11.9.2026 Omar, feat: Filtriranje stroška po kategoriji"```
- datoteka ni daljša od 400 vrstic
- uporablja se camelCase poimenovanje recimo "dodajStrosek" (če sintaksa tega ne dovoli pa PascalCase recimo "DodajStrosek" namesto "dodajStrosek"
- funkcije so čim krajše in čim enostavnejše, morajo opravljiti eno funkcijo, če je možno funkcijo razbiti na več delov, potem pišeš več funkcij
- imena datotek so smiselna in intuitivna
- preden se nadaljuje z razvojem je treba kodo ki je bila napisana stestirati, najlažje skozi Swagger, potem v datagripu ali kje drugje pogledati kako se baza obnaša in na koncu še ročno se postaviti v scenarij in feature stestirati v čim več možnih situacijah.
- Pisanje SQL stavkov ali sintakse z velikimi črkami recimo: "SELECT * FROM strosek" namesto "select * from strosek"
- Komentari za to do recimo "TODO: Popravi izgled forma za dodajanje stroška"
- če je le možno se držimo exception handlinga torej try-catch stavkov, v večino primerih boljši način kot pa recimo ugnezdeni if stavki (enako stvar dosežemo z bolj pregledno kodo)
