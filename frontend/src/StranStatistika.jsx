import { useState } from "react";
import StatistikaMesec from "./StatistikaMesec";
import StatistikaObdobje from "./StatistikaObdobje";
import StatistikaMeseci from "./StatistikaMeseci";
import StatistikaPrimerjava from "./StatistikaPrimerjava";

//zavihki strani Statistika, vsak ima svojo komponento
const ZAVIHKI = [
    { id: "mesec", naslov: "Mesec", Komponenta: StatistikaMesec },
    { id: "obdobje", naslov: "Obdobje", Komponenta: StatistikaObdobje },
    { id: "meseci", naslov: "Po mesecih", Komponenta: StatistikaMeseci },
    { id: "primerjava", naslov: "Primerjava", Komponenta: StatistikaPrimerjava },
];

function StranStatistika() {
    const [aktivniZavihek, setAktivniZavihek] = useState("mesec"); //privzet je zavihek Mesec
    const { Komponenta } = ZAVIHKI.find((z) => z.id === aktivniZavihek);

    return (
        <div>
            <ul className="nav nav-tabs mb-3">
                {ZAVIHKI.map((zavihek) => (
                    <li className="nav-item" key={zavihek.id}>
                        <button
                            type="button"
                            className={`nav-link ${zavihek.id === aktivniZavihek ? "active" : ""}`}
                            onClick={() => setAktivniZavihek(zavihek.id)}
                        >
                            {zavihek.naslov}
                        </button>
                    </li>
                ))}
            </ul>
            <Komponenta />
        </div>
    );
}

export default StranStatistika;