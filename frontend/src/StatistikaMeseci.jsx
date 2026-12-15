import { useEffect, useState } from "react";
import * as zaledje from "./zaledje";

//slovenski zapis zneska (838,03 €), v pomozneFunkcije.js je samo zapis s piko
const znesekZVejico = (znesek) => `${Number(znesek).toFixed(2).replace(".", ",")} €`;

const KRATKA_IMENA = ["Jan", "Feb", "Mar", "Apr", "Maj", "Jun", "Jul", "Avg", "Sep", "Okt", "Nov", "Dec"];
const DOLGA_IMENA = [
    "Januar", "Februar", "Marec", "April", "Maj", "Junij",
    "Julij", "Avgust", "September", "Oktober", "November", "December",
];
const LETA = Array.from({ length: 101 }, (_, i) => 2000 + i); //od 2000 do 2100, enako kot backend

const SIRINA_STOLPCA = 64; //prostor za en mesec, stolpec je ozji, da je med stolpci razmik
const SIRINA = SIRINA_STOLPCA * 12;
const VISINA_GRAFA = 200; //najvisji stolpec je visok toliko
const ROB_ZGORAJ = 24; //prostor za znesek nad najvisjim stolpcem
const ROB_SPODAJ = 24; //prostor za imena mesecev
const VISINA = ROB_ZGORAJ + VISINA_GRAFA + ROB_SPODAJ;
const BARVA_STOLPCA = "hsl(210, 65%, 58%)";
const BARVA_NAJVISJEGA = "hsl(20, 80%, 55%)";

//pred klicem mora biti preverjeno, da vsota ni povsod 0, sicer bi delili z 0
function StolpcniGraf({ leto, meseci }) {
    const najvecja = Math.max(...meseci.map((m) => Number(m.vsota)));

    const stolpci = meseci.map((m, indeks) => {
        const vsota = Number(m.vsota);
        const visina = (vsota / najvecja) * VISINA_GRAFA; //najvisji stolpec ima polno visino, ostali sorazmerno
        const x = indeks * SIRINA_STOLPCA;
        const y = ROB_ZGORAJ + VISINA_GRAFA - visina; //svg steje y od zgoraj navzdol
        const sredina = x + SIRINA_STOLPCA / 2;
        return (
            <g key={m.mesec}>
                <rect
                    x={x + 10}
                    y={y}
                    width={SIRINA_STOLPCA - 20}
                    height={visina}
                    rx="3"
                    fill={vsota === najvecja ? BARVA_NAJVISJEGA : BARVA_STOLPCA}
                >
                    <title>{`${DOLGA_IMENA[indeks]}: ${znesekZVejico(vsota)}`}</title>
                </rect>
                <text x={sredina} y={y - 6} textAnchor="middle" fontSize="11" fill="currentColor">
                    {znesekZVejico(vsota)}
                </text>
                <text x={sredina} y={VISINA - 6} textAnchor="middle" fontSize="12" fill="currentColor">
                    {KRATKA_IMENA[indeks]}
                </text>
            </g>
        );
    });

    //na ozkem zaslonu se graf ne skrci pod naravno sirino (napisi bi bili premajhni), ampak se ga vodoravno drsa
    return (
        <div style={{ overflowX: "auto" }}>
            <svg
                viewBox={`0 0 ${SIRINA} ${VISINA}`}
                width="100%"
                style={{ minWidth: SIRINA, maxWidth: 1000, display: "block", margin: "0 auto" }}
                role="img"
                aria-label={`Poraba po mesecih v letu ${leto}, najvišja mesečna poraba ${znesekZVejico(najvecja)}`}
            >
                <line x1="0" y1={ROB_ZGORAJ + VISINA_GRAFA} x2={SIRINA} y2={ROB_ZGORAJ + VISINA_GRAFA} stroke="#adb5bd" />
                {stolpci}
            </svg>
        </div>
    );
}

//izbere, kaj se pokaze: nalaganje, napako, prazno leto ali graf s povprecjem
function Vsebina({ leto, rezultat }) {
    if (!rezultat) {
        return <p className="text-muted">Nalaganje ...</p>;
    }
    if (rezultat.napaka) {
        return <p className="text-danger">Nalaganje statistike ni uspelo.</p>;
    }
    const vseNic = rezultat.meseci.every((m) => Number(m.vsota) === 0);
    if (vseNic) { //preverimo pred risanjem, ker bi bila najvecja vsota 0
        return <p className="text-muted">Za prikaz statistike ni dovolj podatkov.</p>;
    }
    return (
        <>
            <StolpcniGraf leto={leto} meseci={rezultat.meseci} />
            <p className="mt-3 mb-0 fw-bold">Povprečje na mesec: {znesekZVejico(rezultat.povprecje)}</p>
        </>
    );
}

function StatistikaMeseci() {
    const [leto, setLeto] = useState(new Date().getFullYear()); //privzeto tekoce leto
    //rezultat si zapomni, za katero leto velja, zato ga pokazemo samo, ce ustreza trenutno izbranemu letu
    const [shranjenRezultat, setShranjenRezultat] = useState(null); //{ leto, meseci, povprecje } ali { leto, napaka: true }

    useEffect(() => {
        let preklicano = false; //pocasen odgovor za prejsnje leto ne sme prepisati trenutnega
        zaledje.naloziMesece(leto)
            .then((odgovor) => {
                if (!preklicano) setShranjenRezultat({ leto, meseci: odgovor.meseci, povprecje: odgovor.povprecje });
            })
            .catch((napaka) => {
                console.error("Napaka pri nalaganju statistike po mesecih:", napaka);
                if (!preklicano) setShranjenRezultat({ leto, napaka: true });
            });
        return () => {
            preklicano = true;
        };
    }, [leto]);

    const rezultat = shranjenRezultat?.leto === leto ? shranjenRezultat : null;

    return (
        <div className="card" style={{ boxShadow: "30px 30px 18px rgba(0,0,0,0.05)" }}>
            <div className="card-header d-flex flex-wrap justify-content-between align-items-center gap-2">
                <h5 className="mb-0">Poraba po mesecih</h5>
                <div className="d-flex align-items-center gap-2">
                    <label htmlFor="izbira-leta-meseci" className="form-label mb-0">
                        Leto:
                    </label>
                    <select
                        id="izbira-leta-meseci"
                        className="form-select form-select-sm"
                        style={{ width: "auto" }}
                        value={leto}
                        onChange={(e) => setLeto(Number(e.target.value))}
                    >
                        {LETA.map((l) => (
                            <option key={l} value={l}>{l}</option>
                        ))}
                    </select>
                </div>
            </div>
            <div className="card-body">
                <Vsebina leto={leto} rezultat={rezultat} />
            </div>
        </div>
    );
}

export default StatistikaMeseci;
