import { useEffect, useState } from "react";
import { datumVNiz, datumVSlovenski, sestaviDatum } from "./pomozneFunkcije";
import { Vsebina } from "./PrikazStatistike";
import * as zaledje from "./zaledje";

//zavihek Obdobje: poraba po kategorijah za zadnje 3 mesece, tekoce leto ali poljubno obdobje
const NACINI = [
    { id: "zadnji3", naziv: "Zadnji 3 meseci" },
    { id: "leto", naziv: "To leto" },
    { id: "poMeri", naziv: "Po meri" },
];

//zadnji 3 meseci: od prvega dne predprejsnjega meseca do zadnjega dne tekocega meseca
const zadnjiTriMeseci = () => {
    const danes = new Date();
    const od = new Date(danes.getFullYear(), danes.getMonth() - 2, 1); //Date sam pravilno prestavi v prejsnje leto
    const doDatuma = new Date(danes.getFullYear(), danes.getMonth() + 1, 0); //dan 0 naslednjega meseca = zadnji dan tekocega
    return { od: datumVNiz(od), doDatuma: datumVNiz(doDatuma) };
};

//tekoce koledarsko leto od 1. 1. do 31. 12.
const tekoceLeto = () => {
    const leto = new Date().getFullYear();
    return { od: sestaviDatum(leto, 1, 1), doDatuma: sestaviDatum(leto, 12, 31) };
};

function StatistikaObdobje() {
    const [nacin, setNacin] = useState("zadnji3"); //privzeto zadnji 3 meseci
    const [odPoMeri, setOdPoMeri] = useState("");
    const [doPoMeri, setDoPoMeri] = useState("");
    const [shranjenRezultat, setShranjenRezultat] = useState(null); //{ kljuc, vrstice } ali { kljuc, napaka: true }

    //obdobje, ki ga pokazemo (null, ce vnos se ni popoln); oblika LLLL-MM-DD se primerja kot niz
    let obdobje = null;
    let opozorilo = null;
    if (nacin === "zadnji3") {
        obdobje = zadnjiTriMeseci();
    } else if (nacin === "leto") {
        obdobje = tekoceLeto();
    } else if (odPoMeri && doPoMeri) {
        if (odPoMeri > doPoMeri) {
            opozorilo = "Začetni datum ne sme biti po končnem."; //backenda ne kličemo
        } else {
            obdobje = { od: odPoMeri, doDatuma: doPoMeri };
        }
    }
    const kljuc = obdobje ? `${obdobje.od}|${obdobje.doDatuma}` : "";

    useEffect(() => {
        if (!kljuc) {
            return; //brez veljavnega obdobja ne klicemo backenda
        }
        const [od, doDatuma] = kljuc.split("|");
        let preklicano = false; //pocasen odgovor za prejsnje obdobje ne sme prepisati trenutnega
        zaledje.naloziObdobje(od, doDatuma)
            .then((vrstice) => {
                if (!preklicano) setShranjenRezultat({ kljuc, vrstice });
            })
            .catch((napaka) => {
                console.error("Napaka pri nalaganju statistike obdobja:", napaka);
                if (!preklicano) setShranjenRezultat({ kljuc, napaka: true });
            });
        return () => {
            preklicano = true;
        };
    }, [kljuc]);

    const rezultat = kljuc && shranjenRezultat?.kljuc === kljuc ? shranjenRezultat : null;

    return (
        <div className="card" style={{ boxShadow: "30px 30px 18px rgba(0,0,0,0.05)" }}>
            <div className="card-header d-flex flex-wrap justify-content-between align-items-center gap-2">
                <h5 className="mb-0">Statistika porabe za obdobje</h5>
                <div className="d-flex flex-wrap align-items-center gap-2">
                    <label htmlFor="izbira-obdobja" className="form-label mb-0">
                        Obdobje:
                    </label>
                    <select
                        id="izbira-obdobja"
                        className="form-select form-select-sm"
                        style={{ width: "auto" }}
                        value={nacin}
                        onChange={(e) => setNacin(e.target.value)}
                    >
                        {NACINI.map((n) => (
                            <option key={n.id} value={n.id}>
                                {n.naziv}
                            </option>
                        ))}
                    </select>
                    {nacin === "poMeri" && (
                        <>
                            <input
                                type="date"
                                aria-label="Začetni datum"
                                className="form-control form-control-sm"
                                style={{ width: "auto" }}
                                value={odPoMeri}
                                onChange={(e) => setOdPoMeri(e.target.value)}
                            />
                            <span>–</span>
                            <input
                                type="date"
                                aria-label="Končni datum"
                                className="form-control form-control-sm"
                                style={{ width: "auto" }}
                                value={doPoMeri}
                                onChange={(e) => setDoPoMeri(e.target.value)}
                            />
                        </>
                    )}
                </div>
            </div>
            <div className="card-body">
                {obdobje && (
                    <p className="text-muted">
                        {datumVSlovenski(obdobje.od)} – {datumVSlovenski(obdobje.doDatuma)}
                    </p>
                )}
                {opozorilo ? (
                    <p className="text-danger">{opozorilo}</p>
                ) : (
                    <Vsebina
                        mesecJeIzbran={obdobje !== null}
                        sporociloBrezIzbire="Izberi začetni in končni datum."
                        rezultat={rezultat}
                    />
                )}
            </div>
        </div>
    );
}

export default StatistikaObdobje;