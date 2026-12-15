import { useState } from "react";
import { barvaKategorije } from "./barveStatistike";
import { znesekVTabeli, odstotekVTabeli, znesekNaGrafu, odstotekNaGrafu, sestejZneske } from "./pomozneFunkcije";

//skupni deli prikaza statistike (obrocni graf, tabela in izbira, kaj pokazati); uporabljata jih zavihka Mesec in Obdobje, datoteka izvaza samo komponente, pomožne funkcije so v pomozneFunkcije.js (drugače se ESLint pritozi)
const VELIKOST = 240; //velikost grafa v slikovnih pikah
const POLMER = 90;
const DEBELINA = 44;
const OBSEG = 2 * Math.PI * POLMER;

//obrocni graf: vsak izsek je krog z crtkano obrobo (stroke-dasharray), ki pokrije samo svoj del obsega, tako je tudi ena sama kategorija poln obroc
export function ObrocniGraf({ vrstice, skupaj }) {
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

export function TabelaStatistike({ vrstice, skupaj }) {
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

//skupna za zavihka Mesec in Obdobje: izbere, kaj stran pokaže: sporočilo, nalaganje, napako, prazno stanje ali tabelo z grafom
export function Vsebina({ mesecJeIzbran, sporociloBrezIzbire = "Izberi mesec.", rezultat }) {
    if (!mesecJeIzbran) { //uporabnik je izbrisal vrednost polja, klica na backend ni
        return <p className="text-danger">{sporociloBrezIzbire}</p>;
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