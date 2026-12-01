import { useEffect, useState } from "react";
import { barvaKategorije } from "./barveStatistike";
import { tekociMesec } from "./pomozneFunkcije";
import * as zaledje from "./zaledje";

//v tabeli slovenski zapis (361,20 €, 43,1 %), na grafu in v opisu izseka pa s piko (141.80 €, 16.9 %)
const znesekVTabeli = (znesek) => `${Number(znesek).toFixed(2).replace(".", ",")} €`;
const odstotekVTabeli = (odstotek) => `${Number(odstotek).toFixed(1).replace(".", ",")} %`;
const znesekNaGrafu = (znesek) => `${Number(znesek).toFixed(2)} €`;
const odstotekNaGrafu = (odstotek) => `${Number(odstotek).toFixed(1)} %`;

//skupaj sestejemo v centih, da se ne kopicijo napake zaokrozevanja
const sestejZneske = (vrstice) => vrstice.reduce((vsota, v) => vsota + Math.round(Number(v.vsota) * 100), 0) / 100;

const VELIKOST = 240; //velikost grafa v slikovnih pikah
const POLMER = 90;
const DEBELINA = 44;
const OBSEG = 2 * Math.PI * POLMER;

//obrocni graf: vsak izsek je krog z crtkano obrobo (stroke-dasharray), ki pokrije samo svoj del obsega
//tako je tudi ena sama kategorija poln obroc
function ObrocniGraf({ vrstice, skupaj }) {
    const [opis, setOpis] = useState(null); //{ vrstica, x, y } ali null, ko miska ni nad izsekom
    const skupajVCentih = Math.round(skupaj * 100);
    //dolzina izseka na obodu kroga in zamik = koliksen del obsega so ze zasedli prejsnji izseki
    const dolzine = vrstice.map((v) => (Math.round(Number(v.vsota) * 100) / skupajVCentih) * OBSEG);
    const zamiki = dolzine.map((_, i) => dolzine.slice(0, i).reduce((vsota, d) => vsota + d, 0));

    const izseki = vrstice.map((vrstica, indeks) => {
        const dolzina = dolzine[indeks];
        return (
            <circle
                key={vrstica.kategorijaId}
                data-testid="izsek-grafa"
                cx={VELIKOST / 2}
                cy={VELIKOST / 2}
                r={POLMER}
                fill="none"
                stroke={barvaKategorije(indeks, vrstice.length)}
                strokeWidth={DEBELINA}
                strokeDasharray={`${dolzina} ${OBSEG - dolzina}`}
                strokeDashoffset={-zamiki[indeks]}
                transform={`rotate(-90 ${VELIKOST / 2} ${VELIKOST / 2})`} //zacne zgoraj, ne pri 3. uri
                onMouseMove={(e) => {
                    const okvir = e.currentTarget.ownerSVGElement.parentElement.getBoundingClientRect();
                    setOpis({ vrstica, x: e.clientX - okvir.left, y: e.clientY - okvir.top });
                }}
                onMouseLeave={() => setOpis(null)}
            />
        );
    });

    return (
        <div style={{ position: "relative", width: VELIKOST, maxWidth: "100%", margin: "0 auto" }}>
            <svg viewBox={`0 0 ${VELIKOST} ${VELIKOST}`} width="100%" role="img" aria-label="Poraba po kategorijah">
                {izseki}
                <text x={VELIKOST / 2} y={VELIKOST / 2} textAnchor="middle" fill="currentColor">
                    <tspan x={VELIKOST / 2} dy="-0.2em" fontSize="13">Skupaj</tspan>
                    <tspan x={VELIKOST / 2} dy="1.4em" fontSize="17" fontWeight="bold">{znesekNaGrafu(skupaj)}</tspan>
                </text>
            </svg>
            {opis && (
                <div
                    className="rounded px-2 py-1 small text-white"
                    style={{ position: "absolute", left: opis.x + 12, top: opis.y + 12, background: "rgba(33, 37, 41, 0.92)", pointerEvents: "none", whiteSpace: "nowrap", zIndex: 10 }}
                >
                    {opis.vrstica.kategorija}: {znesekNaGrafu(opis.vrstica.vsota)} ({odstotekNaGrafu(opis.vrstica.odstotek)})
                </div>
            )}
        </div>
    );
}

function TabelaStatistike({ vrstice, skupaj }) {
    return (
        <table className="table table-sm align-middle">
            <thead>
            <tr>
                <th>Kategorija</th>
                <th className="text-end">Poraba</th>
                <th className="text-end">Delež</th>
            </tr>
            </thead>
            <tbody>
            {vrstice.map((vrstica, indeks) => (
                <tr key={vrstica.kategorijaId}>
                    <td>
              <span
                  className="d-inline-block rounded-circle me-2"
                  style={{ width: 14, height: 14, backgroundColor: barvaKategorije(indeks, vrstice.length), verticalAlign: "middle" }}
              />
                        {vrstica.kategorija}
                    </td>
                    <td className="text-end">{znesekVTabeli(vrstica.vsota)}</td>
                    <td className="text-end">{odstotekVTabeli(vrstica.odstotek)}</td>
                </tr>
            ))}
            </tbody>
            <tfoot>
            <tr className="fw-bold">
                <td>Skupaj</td>
                <td className="text-end">{znesekVTabeli(skupaj)}</td>
                <td />
            </tr>
            </tfoot>
        </table>
    );
}

//izbere, kaj stran pokaze: sporocilo, nalaganje, napako, prazno stanje ali tabelo z grafom
function Vsebina({ mesecJeIzbran, rezultat }) {
    if (!mesecJeIzbran) { //uporabnik je izbrisal vrednost polja, klica na backend ni
        return <p className="text-danger">Izberi mesec.</p>;
    }
    if (!rezultat) {
        return <p className="text-muted">Nalaganje ...</p>;
    }
    if (rezultat.napaka) {
        return <p className="text-danger">Nalaganje statistike ni uspelo.</p>;
    }
    if (rezultat.vrstice.length === 0) {
        return <p className="text-muted">Za prikaz statistike ni dovolj podatkov.</p>;
    }
    const skupaj = sestejZneske(rezultat.vrstice);
    return (
        <div className="row g-4 align-items-center">
            <div className="col-lg-7">
                <TabelaStatistike vrstice={rezultat.vrstice} skupaj={skupaj} />
            </div>
            <div className="col-lg-5">
                <ObrocniGraf vrstice={rezultat.vrstice} skupaj={skupaj} />
            </div>
        </div>
    );
}
const meseci = [
    "Januar", "Februar", "Marec", "April",
    "Maj", "Junij", "Julij", "Avgust",
    "September", "Oktober", "November", "December"
];
function StranStatistika() {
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
                        {meseci.map((ime, indeks) => (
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

export default StranStatistika;