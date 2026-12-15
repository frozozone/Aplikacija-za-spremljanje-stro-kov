import { useEffect, useState } from "react";
import { imenaMesecev, tekociMesec } from "./pomozneFunkcije";
import { Vsebina } from "./PrikazStatistike";
import * as zaledje from "./zaledje";

//zavihek Mesec (prej je bila to le stran Statistika): tabela in graf porabe po kategorijah za izbran mesec (US-4)
function StatistikaMesec() {
    const [mesec, setMesec] = useState(tekociMesec()); //LLLL-MM, privzeto tekoci mesec, "" ce uporabnik izbrise polje
    //rezultat si zapomni, za kateri mesec velja, zato ga pokazemo samo, ce ustreza trenutno izbranemu mesecu
    const [leto, stevilkaMeseca] = mesec.split("-").map(Number);
    const [shranjenRezultat, setShranjenRezultat] = useState(null); //{ mesec, vrstice } ali { mesec, napaka: true }

    useEffect(() => {
        if (!mesec) {
            return; //brez meseca ne klicemo backenda
        }
        const [leto, stevilkaMeseca] = mesec.split("-").map(Number);
        let preklicano = false; //pocasen odgovor za prejsnji mesec ne sme prepisati trenutnega
        zaledje.naloziStatistiko(leto, stevilkaMeseca)
            .then((vrstice) => {
                if (!preklicano) setShranjenRezultat({ mesec, vrstice });
            })
            .catch((napaka) => {
                console.error("Napaka pri nalaganju statistike:", napaka);
                if (!preklicano) setShranjenRezultat({ mesec, napaka: true });
            });
        return () => {
            preklicano = true;
        };
    }, [mesec]);

    const rezultat = shranjenRezultat?.mesec === mesec ? shranjenRezultat : null;

    return (
        <div className="card" style={{ boxShadow: "30px 30px 18px rgba(0,0,0,0.05)" }}>
            <div className="card-header d-flex flex-wrap justify-content-between align-items-center gap-2">
                <h5 className="mb-0">Statistika porabe po kategorijah</h5>
                <div className="d-flex align-items-center gap-2">
                    <label htmlFor="izbira-meseca" className="form-label mb-0">
                        Obdobje:
                    </label>
                    <select //spustni seznam za izbiro meseca
                        id="izbira-meseca"
                        className="form-select form-select-sm"
                        style={{ width: "auto" }}
                        value={stevilkaMeseca}
                        onChange={(e) => setMesec(`${leto}-${String(e.target.value).padStart(2, "0")}`)}
                    >
                        {imenaMesecev.map((ime, indeks) => (
                            <option key={indeks + 1} value={indeks + 1}>
                                {ime}
                            </option>
                        ))}
                    </select>
                    <select //spustni seznam za izbiro leta
                        className="form-select form-select-sm"
                        style={{ width: "auto" }}
                        value={leto}
                        onChange={(e) => setMesec(`${e.target.value}-${String(stevilkaMeseca).padStart(2, "0")}`)}
                    >
                        {Array.from({ length: 101 }, (_, i) => 2000 + i).map((l) => ( //uporabnik lahko izbere leto od 2000 do 2100
                            <option key={l} value={l}>{l}</option>
                        ))}
                    </select>
                </div>
            </div>
            {/* Prikaz ustrezne vsebine glede na stanje statistike. */}
            <div className="card-body">
                <Vsebina mesecJeIzbran={mesec !== ""} rezultat={rezultat} />
            </div>
        </div>
    );
}

export default StatistikaMesec;