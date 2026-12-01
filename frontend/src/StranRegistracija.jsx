import { useState } from "react";
import * as zaledje from "./zaledje";

const PRAZEN_OBRAZEC = { ime: "", priimek: "", uporabniskoIme: "", email: "", geslo: "", ponovitevGesla: "" };

//polja obrazca po vrsti, kljuc je ime lastnosti v podatkih obrazca
const POLJA = [
  { kljuc: "ime", oznaka: "Ime", tip: "text", samodejnoIzpolni: "given-name" },
  { kljuc: "priimek", oznaka: "Priimek", tip: "text", samodejnoIzpolni: "family-name" },
  { kljuc: "uporabniskoIme", oznaka: "Uporabniško ime", tip: "text", samodejnoIzpolni: "username" },
  { kljuc: "email", oznaka: "E-pošta", tip: "email", samodejnoIzpolni: "email" },
  { kljuc: "geslo", oznaka: "Geslo (vsaj 8 znakov)", tip: "password", samodejnoIzpolni: "new-password" },
  { kljuc: "ponovitevGesla", oznaka: "Ponovitev gesla", tip: "password", samodejnoIzpolni: "new-password" },
];

function StranRegistracija() {
  const [podatki, setPodatki] = useState(PRAZEN_OBRAZEC);
  const [sporocilo, setSporocilo] = useState(null); //oblike { besedilo, uspeh }, null pomeni brez sporocila
  const [posiljanje, setPosiljanje] = useState(false); //med posiljanjem je gumb onemogocen, da se zahteva ne poslje dvakrat

  const posodobiPolje = (kljuc, vrednost) => {
    setPodatki((prejsnjiPodatki) => ({ ...prejsnjiPodatki, [kljuc]: vrednost }));
  };

  const registriraj = async (dogodek) => {
    dogodek.preventDefault(); //brskalnik ob oddaji obrazca ne sme osveziti strani
    const { ponovitevGesla, ...uporabnik } = podatki; //ponovitve gesla backend ne potrebuje
    if (uporabnik.geslo !== ponovitevGesla) {
      setSporocilo({ besedilo: "Gesli se ne ujemata", uspeh: false });
      return;
    }

    setPosiljanje(true);
    setSporocilo(null);
    try {
      await zaledje.registriraj(uporabnik);
      setPodatki(PRAZEN_OBRAZEC);
      setSporocilo({ besedilo: "Registracija je uspela. Zdaj se lahko prijavite.", uspeh: true });
    } catch (napaka) {
      setSporocilo({ besedilo: napaka.message, uspeh: false }); //vnesena polja ostanejo izpolnjena
    } finally {
      setPosiljanje(false);
    }
  };

  return (
    <div className="card mx-auto" style={{ maxWidth: "500px", boxShadow: "30px 30px 18px rgba(0,0,0,0.05)" }}>
      <div className="card-header">
        <h5 className="mb-0">Registracija</h5>
      </div>
      <div className="card-body">
        {/* noValidate izklopi sporocila brskalnika, da se izpisejo sporocila iz sprejemnih kriterijev */}
        <form onSubmit={registriraj} noValidate>
          {POLJA.map((polje) => (
            <div className="mb-3" key={polje.kljuc}>
              <label className="form-label" htmlFor={polje.kljuc}>{polje.oznaka}</label>
              <input
                id={polje.kljuc}
                type={polje.tip}
                autoComplete={polje.samodejnoIzpolni}
                className="form-control"
                value={podatki[polje.kljuc]}
                onChange={(e) => posodobiPolje(polje.kljuc, e.target.value)}
              />
            </div>
          ))}
          <button type="submit" className="btn btn-primary w-100" disabled={posiljanje}>
            Registracija
          </button>
        </form>
        {sporocilo && (
          <p className={`mt-3 mb-0 ${sporocilo.uspeh ? "text-success" : "text-danger"}`} role="alert">
            {sporocilo.besedilo}
          </p>
        )}
      </div>
    </div>
  );
}

export default StranRegistracija;
