import { useEffect, useState } from "react";
import * as zaledje from "./zaledje";

function StranKategorije() {
    const [kategorije, setKategorije] = useState([]);
    const [ime, setIme] = useState("");
    const [nadrejenaId, setNadrejenaId] = useState("");
    const [urejanjeId, setUrejanjeId] = useState(null);
    const [novoIme, setNovoIme] = useState("");
    const [kategorijaZaBrisanje, setKategorijaZaBrisanje] = useState(null);
    const [sporocilo, setSporocilo] = useState(null);
    const [nalaganje, setNalaganje] = useState(true);
    const [posiljanje, setPosiljanje] = useState(false);

    const naloziKategorije = async () => {
        setNalaganje(true);
        try {
            setKategorije(await zaledje.naloziKategorije());
        } catch (napaka) {
            console.error("Napaka pri nalaganju kategorij:", napaka);
            setSporocilo({ besedilo: napaka.message, uspeh: false });
            throw napaka;
        } finally {
            setNalaganje(false);
        }
    };

    useEffect(() => {
        let preklicano = false;
        zaledje.naloziKategorije()
            .then((nalozeneKategorije) => {
                if (!preklicano) setKategorije(nalozeneKategorije);
            })
            .catch((napaka) => {
                console.error("Napaka pri nalaganju kategorij:", napaka);
                if (!preklicano) setSporocilo({ besedilo: napaka.message, uspeh: false });
            })
            .finally(() => {
                if (!preklicano) setNalaganje(false);
            });
        return () => {
            preklicano = true;
        };
    }, []);

    const dodaj = async (dogodek) => {
        dogodek.preventDefault();
        setPosiljanje(true);
        setSporocilo(null);
        try {
            await zaledje.dodajKategorijo({
                ime,
                nadrejenaId: nadrejenaId ? Number(nadrejenaId) : null,
            });
            setIme("");
            setNadrejenaId("");
            await naloziKategorije();
            setSporocilo({ besedilo: "Kategorija uspešno dodana.", uspeh: true });
        } catch (napaka) {
            setSporocilo({ besedilo: napaka.message, uspeh: false });
        } finally {
            setPosiljanje(false);
        }
    };

    const shraniPreimenovanje = async (id) => {
        setPosiljanje(true);
        setSporocilo(null);
        try {
            await zaledje.preimenujKategorijo(id, novoIme);
            setUrejanjeId(null);
            await naloziKategorije();
            setSporocilo({ besedilo: "Kategorija uspešno preimenovana.", uspeh: true });
        } catch (napaka) {
            setSporocilo({ besedilo: napaka.message, uspeh: false });
        } finally {
            setPosiljanje(false);
        }
    };

    const potrdiBrisanje = async () => {
        setPosiljanje(true);
        setSporocilo(null);
        try {
            await zaledje.izbrisiKategorijo(kategorijaZaBrisanje.id);
            setKategorijaZaBrisanje(null);
            await naloziKategorije();
            setSporocilo({ besedilo: "Kategorija uspešno izbrisana.", uspeh: true });
        } catch (napaka) {
            setSporocilo({ besedilo: napaka.message, uspeh: false });
        } finally {
            setPosiljanje(false);
        }
    };

    const glavneKategorije = kategorije.filter((kategorija) => !kategorija.nadrejena);
    const podkategorijeZa = (id) => kategorije.filter((kategorija) => kategorija.nadrejena?.id === id);

    const prikaziKategorijo = (kategorija, podkategorija = false) => (
        <div className={`d-flex flex-wrap align-items-center justify-content-between gap-2 py-2 ${podkategorija ? "ms-4 border-top" : "border-bottom"}`} key={kategorija.id}>
            {urejanjeId === kategorija.id ? (
                <form
                    className="d-flex flex-grow-1 gap-2"
                    onSubmit={(dogodek) => {
                        dogodek.preventDefault();
                        shraniPreimenovanje(kategorija.id);
                    }}
                >
                    <input
                        className="form-control"
                        aria-label={`Novo ime za ${kategorija.naziv}`}
                        maxLength={60}
                        value={novoIme}
                        onChange={(dogodek) => setNovoIme(dogodek.target.value)}
                        autoFocus
                    />
                    <button className="btn btn-success btn-sm" disabled={posiljanje}>Shrani</button>
                    <button type="button" className="btn btn-outline-secondary btn-sm" onClick={() => setUrejanjeId(null)}>Prekliči</button>
                </form>
            ) : (
                <>
                    <span>{podkategorija ? "↳ " : ""}{kategorija.naziv}</span>
                    <div className="d-flex gap-2">
                        <button
                            type="button"
                            className="btn btn-outline-primary btn-sm"
                            onClick={() => {
                                setUrejanjeId(kategorija.id);
                                setNovoIme(kategorija.naziv);
                                setSporocilo(null);
                            }}
                        >
                            Preimenuj
                        </button>
                        <button type="button" className="btn btn-outline-danger btn-sm" onClick={() => setKategorijaZaBrisanje(kategorija)}>
                            Izbriši
                        </button>
                    </div>
                </>
            )}
        </div>
    );

    return (
        <div className="card" style={{ boxShadow: "30px 30px 18px rgba(0,0,0,0.05)" }}>
            <div className="card-header">
                <h5 className="mb-0">Upravljanje kategorij</h5>
            </div>
            <div className="card-body">
                <form className="row g-2 align-items-end mb-4" onSubmit={dodaj}>
                    <div className="col-md-5">
                        <label className="form-label" htmlFor="ime-kategorije">Ime kategorije</label>
                        <input
                            id="ime-kategorije"
                            className="form-control"
                            value={ime}
                            onChange={(dogodek) => setIme(dogodek.target.value)}
                            minLength={2}
                            maxLength={60}
                            required
                        />
                    </div>
                    <div className="col-md-5">
                        <label className="form-label" htmlFor="nadrejena-kategorija">Nadrejena kategorija</label>
                        <select
                            id="nadrejena-kategorija"
                            className="form-select"
                            value={nadrejenaId}
                            onChange={(dogodek) => setNadrejenaId(dogodek.target.value)}
                        >
                            <option value="">Brez (glavna kategorija)</option>
                            {glavneKategorije.map((kategorija) => (
                                <option key={kategorija.id} value={kategorija.id}>{kategorija.naziv}</option>
                            ))}
                        </select>
                    </div>
                    <div className="col-md-2 d-grid">
                        <button className="btn btn-primary" disabled={posiljanje}>Dodaj kategorijo</button>
                    </div>
                </form>

                {sporocilo && <p className={sporocilo.uspeh ? "text-success" : "text-danger"} role="alert">{sporocilo.besedilo}</p>}
                {nalaganje ? <p className="text-muted mb-0">Nalaganje kategorij ...</p> : (
                    glavneKategorije.length ? (
                        <div>
                            {glavneKategorije.map((kategorija) => (
                                <div key={kategorija.id}>
                                    {prikaziKategorijo(kategorija)}
                                    {podkategorijeZa(kategorija.id).map((podkategorija) => prikaziKategorijo(podkategorija, true))}
                                </div>
                            ))}
                        </div>
                    ) : <p className="text-muted mb-0">Kategorij še ni.</p>
                )}
            </div>

            {kategorijaZaBrisanje && (
                <>
                <div className="modal-backdrop fade show" />
                <div className="modal d-block" role="dialog" aria-modal="true" aria-labelledby="potrditev-brisanja">
                    <div className="modal-dialog modal-dialog-centered">
                        <div className="modal-content">
                            <div className="modal-header">
                                <h5 className="modal-title" id="potrditev-brisanja">Brisanje kategorije</h5>
                                <button type="button" className="btn-close" aria-label="Zapri" onClick={() => setKategorijaZaBrisanje(null)} />
                            </div>
                            <div className="modal-body">Ali res želite izbrisati kategorijo »{kategorijaZaBrisanje.naziv}«?</div>
                            <div className="modal-footer">
                                <button type="button" className="btn btn-outline-secondary" onClick={() => setKategorijaZaBrisanje(null)} disabled={posiljanje}>Prekliči</button>
                                <button type="button" className="btn btn-danger" onClick={potrdiBrisanje} disabled={posiljanje}>Potrdi brisanje</button>
                            </div>
                        </div>
                    </div>
                </div>
                </>
            )}
        </div>
    );
}

export default StranKategorije;
