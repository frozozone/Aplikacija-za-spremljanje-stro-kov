export const danasnjiDatum = () => { //vrne danasnji datum v obliki LLLL-MM-DD
  const datum = new Date();
  const leto = datum.getFullYear();
  const mesec = String(datum.getMonth() + 1).padStart(2, '0'); //+1 ker getMonth vraca 0-11
  const dan = String(datum.getDate()).padStart(2, '0');
  return `${leto}-${mesec}-${dan}`;
};
export const tekociMesec = () => danasnjiDatum().slice(0, 7); //vrne tekoci mesec v obliki LLLL-MM (kot ga uporablja <input type="month">)
export const trenutniCas = () => {
  const datum = new Date();
  const ure = String(datum.getHours()).padStart(2, '0'); //.padStart(2,'0') da dobimo 01,09 namesto 1,9
  const minute = String(datum.getMinutes()).padStart(2, '0');
  return `${ure}:${minute}`;
};

export const prikaziZnesek = (znesek) => `${Number(znesek).toFixed(2)} €`;

const ZAMIK_PODKATEGORIJE = "\u00A0\u00A0\u00A0"; //navadne presledke brskalnik v <option> skrci, nedeljive pa ne

//glavne kategorije ostanejo po abecedi, pod vsako pa so zamaknjene njene podkategorije
export const urediKategorijeHierarhicno = (kategorije) => {
  const glavneKategorije = kategorije.filter((k) => !k.nadrejena);
  return glavneKategorije.flatMap((glavna) => [
    { id: glavna.id, oznaka: glavna.naziv },
    ...kategorije
      .filter((k) => k.nadrejena?.id === glavna.id)
      .map((podkategorija) => ({ id: podkategorija.id, oznaka: `${ZAMIK_PODKATEGORIJE}↳ ${podkategorija.naziv}` })),
  ]);
};

export const prazenObrazecStroska = () => ({
  naziv: "",
  znesek: "",
  kategorijaId: "",
  nacinPlacilaId: "",
  datum: danasnjiDatum(),
  cas: trenutniCas(),
  opis: "",
});

//strosek iz backenda pretvori v obliko, ki jo uporabljajo polja obrazca
export const strosekVObrazec = (strosek) => ({
  naziv: strosek.naziv ?? "",
  znesek: strosek.znesek ?? "",
  kategorijaId: strosek.kategorija?.id ?? "",
  nacinPlacilaId: strosek.nacinPlacila?.id ?? "",
  datum: strosek.datum ?? "",
  cas: strosek.cas ?? "",
  opis: strosek.opis ?? "",
});

//podatke iz obrazca pretvori v obliko, ki jo pricakuje backend (za kategorijo in nacin placila je dovolj id)
export const obrazecVStrosek = (podatki) => ({
  naziv: podatki.naziv,
  znesek: parseFloat(podatki.znesek),
  datum: podatki.datum,
  cas: podatki.cas || null,
  opis: podatki.opis.trim() || null,
  kategorija: { id: Number(podatki.kategorijaId) },
  nacinPlacila: { id: Number(podatki.nacinPlacilaId) },
});

//vrne sporocilo napake ali null, ce je obrazec v redu (ostala polja preveri backend)
export const najdiNapakoObrazca = (podatki) => {
  const znesek = Number(podatki.znesek);
  if (!Number.isFinite(znesek) || znesek <= 0) {
    return "Znesek mora biti večji od 0";
  }
  if (!podatki.kategorijaId) {
    return "Izberi kategorijo! Če strošek ne spada nikamor, izberi Drugo.";
  }
  if (!podatki.nacinPlacilaId) {
    return "Izberi način plačila!";
  }
  return null;
};

//imena mesecev za spustne sezname in grafe (indeks 0 = januar)
export const imenaMesecev = [
  "Januar", "Februar", "Marec", "April", "Maj", "Junij", "Julij", "Avgust", "September", "Oktober", "November", "December",
];
//v tabeli slovenski zapis (361,20 €, 43,1 %), na grafu in v opisu izseka pa s piko (141.80 €, 16.9 %)
export const znesekVTabeli = (znesek) => `${Number(znesek).toFixed(2).replace(".", ",")} €`;
export const odstotekVTabeli = (odstotek) => `${Number(odstotek).toFixed(1).replace(".", ",")} %`;
export const znesekNaGrafu = (znesek) => `${Number(znesek).toFixed(2)} €`;
export const odstotekNaGrafu = (odstotek) => `${Number(odstotek).toFixed(1)} %`;
//skupaj sestejemo v centih, da se ne kopicijo napake zaokrozevanja
export const sestejZneske = (vrstice) => vrstice.reduce((vsota, v) => vsota + Math.round(Number(v.vsota) * 100), 0) / 100;
//datum iz delov (leto, mesec 1 do 12, dan) v obliki LLLL-MM-DD; namenoma brez toISOString(), ker ta uporablja cas UTC in zamakne datum
export const sestaviDatum = (leto, mesec, dan) =>
    `${leto}-${String(mesec).padStart(2, "0")}-${String(dan).padStart(2, "0")}`;
//Date v obliki LLLL-MM-DD po lokalnem casu (getMonth vraca 0-11)
export const datumVNiz = (datum) => sestaviDatum(datum.getFullYear(), datum.getMonth() + 1, datum.getDate());
//2026-10-01 -> 1. 10. 2026
export const datumVSlovenski = (niz) => {
  const [leto, mesec, dan] = niz.split("-").map(Number);
  return `${dan}. ${mesec}. ${leto}`;
};