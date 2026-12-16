import { useEffect, useState } from "react";
import { imenaMesecev, tekociMesec } from "./pomozneFunkcije";
import * as zaledje from "./zaledje";

const znesekVTabeli = (vrednost) => `${Number(vrednost).toFixed(2).replace(".", ",")} €`;
const znesekSPredznakom = (vrednost) => {
    const znesek = Number(vrednost);
    const predznak = znesek > 0 ? "+" : znesek < 0 ? "−" : "";
    return `${predznak}${Math.abs(znesek).toFixed(2).replace(".", ",")} €`;
};
const odstotekSPredznakom = (vrednost) => {
    const odstotek = Number(vrednost);
    const predznak = odstotek > 0 ? "+" : odstotek < 0 ? "−" : "";
    return `${predznak}${Math.abs(odstotek).toFixed(1).replace(".", ",")} %`;
};
const oznakaMeseca = (mesec) => {
    if (!mesec) return "Mesec";
    const [leto, stevilkaMeseca] = mesec.split("-").map(Number);
    return `${imenaMesecev[stevilkaMeseca - 1]} ${leto}`;
};
const vsotaVCentih = (vrstice, polje) =>
    vrstice.reduce((vsota, vrstica) => vsota + Math.round(Number(vrstica[polje]) * 100), 0);

function StatistikaPrimerjava() {
    const [mesecA, setMesecA] = useState(() => {
        const [leto, mesec] = tekociMesec().split("-").map(Number);
        const prejsnji = new Date(leto, mesec - 2, 1);
        return `${prejsnji.getFullYear()}-${String(prejsnji.getMonth() + 1).padStart(2, "0")}`;
    });
    const [mesecB, setMesecB] = useState(tekociMesec);
    const [shranjenRezultat, setShranjenRezultat] = useState(null);
    const kljuc = `${mesecA}|${mesecB}`;
    const istaObdobja = Boolean(mesecA && mesecB && mesecA === mesecB);
    const rezultat = shranjenRezultat?.kljuc === kljuc ? shranjenRezultat : null;

    useEffect(() => {
        if (!mesecA || !mesecB || mesecA === mesecB) {
            return;
        }
        let preklicano = false;
        zaledje.naloziPrimerjavo(mesecA, mesecB)
            .then((vrstice) => {
                if (!preklicano) setShranjenRezultat({ kljuc, vrstice });
            })
            .catch((napaka) => {
                console.error("Napaka pri nalaganju primerjave statistike:", napaka);
                if (!preklicano) setShranjenRezultat({ kljuc, napaka: true });
            });
        return () => {
            preklicano = true;
        };
    }, [mesecA, mesecB, kljuc]);

    const vsotaA = rezultat && !rezultat.napaka ? vsotaVCentih(rezultat.vrstice, "znesekA") : 0;
    const vsotaB = rezultat && !rezultat.napaka ? vsotaVCentih(rezultat.vrstice, "znesekB") : 0;
    const razlikaSkupaj = vsotaB - vsotaA;
    const spremembaSkupaj = vsotaA === 0 ? null : (razlikaSkupaj / vsotaA) * 100;

    return (
        <div className="card" style={{ boxShadow: "30px 30px 18px rgba(0,0,0,0.05)" }}>
            <div className="card-header">
                <h5 className="mb-0">Primerjava porabe po kategorijah</h5>
            </div>
            <div className="card-body">
                <div className="d-flex flex-wrap align-items-end gap-3 mb-3">
                    <div>
                        <label htmlFor="izbira-meseca-a" className="form-label">Prvi mesec</label>
                        <input
                            id="izbira-meseca-a"
                            type="month"
                            className="form-control"
                            value={mesecA}
                            onChange={(e) => setMesecA(e.target.value)}
                        />
                    </div>
                    <div>
                        <label htmlFor="izbira-meseca-b" className="form-label">Drugi mesec</label>
                        <input
                            id="izbira-meseca-b"
                            type="month"
                            className="form-control"
                            value={mesecB}
                            onChange={(e) => setMesecB(e.target.value)}
                        />
                    </div>
                </div>

                {istaObdobja ? (
                    <p className="text-danger">Izberite dva različna meseca.</p>
                ) : !mesecA || !mesecB ? (
                    <p className="text-muted">Izberi oba meseca za primerjavo.</p>
                ) : !rezultat ? (
                    <p className="text-muted">Nalaganje ...</p>
                ) : rezultat.napaka ? (
                    <p className="text-danger">Nalaganje statistike ni uspelo.</p>
                ) : (
                    <div className="table-responsive">
                        <table className="table table-hover align-middle">
                            <thead>
                                <tr>
                                    <th>Kategorija</th>
                                    <th className="text-end">{oznakaMeseca(mesecA)}</th>
                                    <th className="text-end">{oznakaMeseca(mesecB)}</th>
                                    <th className="text-end">Razlika</th>
                                    <th className="text-end">Sprememba</th>
                                </tr>
                            </thead>
                            <tbody>
                                {rezultat.vrstice.map((vrstica) => (
                                    <tr key={vrstica.kategorijaId}>
                                        <td>{vrstica.kategorija}</td>
                                        <td className="text-end">{znesekVTabeli(vrstica.znesekA)}</td>
                                        <td className="text-end">{znesekVTabeli(vrstica.znesekB)}</td>
                                        <td className="text-end">{znesekSPredznakom(vrstica.razlika)}</td>
                                        <td className="text-end">
                                            {vrstica.sprememba === null
                                                ? "novo"
                                                : odstotekSPredznakom(vrstica.sprememba)}
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                            <tfoot>
                                <tr className="fw-bold">
                                    <td>Skupaj</td>
                                    <td className="text-end">{znesekVTabeli(vsotaA / 100)}</td>
                                    <td className="text-end">{znesekVTabeli(vsotaB / 100)}</td>
                                    <td className="text-end">{znesekSPredznakom(razlikaSkupaj / 100)}</td>
                                    <td className="text-end">
                                        {spremembaSkupaj === null
                                            ? "novo"
                                            : odstotekSPredznakom(spremembaSkupaj)}
                                    </td>
                                </tr>
                            </tfoot>
                        </table>
                    </div>
                )}
            </div>
        </div>
    );
}

export default StatistikaPrimerjava;