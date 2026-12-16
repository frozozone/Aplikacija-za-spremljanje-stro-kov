//vse klice na backend (zaledje) imamo na enem mestu
const NASLOV_ZALEDJA = "http://localhost:8080";

const preberiSporociloNapake = async (odgovor) => {
  try {
    const telo = await odgovor.json();
    return telo.message ?? `Napaka ${odgovor.status}`;
  } catch {
    return `Napaka ${odgovor.status}`; //odgovor nima telesa
  }
};

const preberiTelo = async (odgovor) => {
  const besedilo = await odgovor.text();
  return besedilo ? JSON.parse(besedilo) : null; //brisanje ne vrne nicesar
};

const posljiZahtevo = async (pot, nastavitve = {}) => {
  let odgovor;
  try {
    odgovor = await fetch(NASLOV_ZALEDJA + pot, {
      headers: { "Content-Type": "application/json" },
      ...nastavitve,
    });
  } catch {
    throw new Error("Strežnik ni dosegljiv. Ali backend teče?");
  }
  if (!odgovor.ok) {
    const napaka = new Error(await preberiSporociloNapake(odgovor));
    napaka.status = odgovor.status; //status shranimo, da lahko klicatelj loci vrste napak (npr. 404 pri dnevnem limitu)
    throw napaka;
  }
  return preberiTelo(odgovor);
};

const posljiJson = (pot, metoda, podatki) =>
  posljiZahtevo(pot, { method: metoda, body: JSON.stringify(podatki) });

export const naloziKategorije = () => posljiZahtevo("/kategorije");
export const dodajKategorijo = (kategorija) => posljiJson("/kategorije", "POST", kategorija);
export const preimenujKategorijo = (id, ime) => posljiJson(`/kategorije/${id}`, "PUT", { ime });
export const izbrisiKategorijo = (id) => posljiZahtevo(`/kategorije/${id}`, { method: "DELETE" });
export const naloziNacinePlacila = () => posljiZahtevo("/nacin-placila");

//nalozi eno stran stroskov, po zelji filtrirano po kategoriji
export const naloziStroske = (stran, velikost, kategorijaId) => {
  let pot = `/strosek?page=${stran}&size=${velikost}`;
  if (kategorijaId) { //filter dodamo samo ce je kategorija izbrana
    pot += `&kategorijaId=${kategorijaId}`;
  }
  return posljiZahtevo(pot);
};

export const dodajStrosek = (strosek) => posljiJson("/strosek", "POST", strosek);
export const posodobiStrosek = (id, strosek) => posljiJson(`/strosek/${id}`, "PUT", strosek);
export const izbrisiStrosek = (id) => posljiZahtevo(`/strosek/${id}`, { method: "DELETE" });
//dnevni limit za danes, napaka 404 pomeni, da priliv za tekoci mesec se ni vnesen
export const naloziDnevniLimit = () => posljiZahtevo("/dnevni-limit");
export const naloziPriliv = () => posljiZahtevo("/priliv");
//poraba po glavnih kategorijah za izbran mesec (mesec 1 do 12), napaka 400 pomeni neveljavno leto ali mesec
export const naloziStatistiko = (leto, mesec) => posljiZahtevo(`/statistika?leto=${leto}&mesec=${mesec}`);
//poraba po izbranem obdobju; napaka 400 pomeni manjkajoč datum ali neveljaven datumski interval
export const naloziObdobje = (od, doDatuma) => posljiZahtevo(`/statistika/obdobje?od=${od}&do=${doDatuma}`);
//skupna poraba po mesecih izbranega leta: { meseci: [12 x { mesec, vsota }], povprecje }, napaka 400 pomeni neveljavno leto
export const naloziMesece = (leto) => posljiZahtevo(`/statistika/meseci?leto=${leto}`);
//primerjava porabe po kategorijah med dvema mesecema v obliki LLLL-MM
export const naloziPrimerjavo = (mesecA, mesecB) =>
  posljiZahtevo(`/statistika/primerjava?mesecA=${encodeURIComponent(mesecA)}&mesecB=${encodeURIComponent(mesecB)}`);
//shrani priliv za tekoči mesec, ce obstaja ga backend posodobi
export const shraniPriliv = (znesek) => posljiJson("/priliv", "PUT", {znesek});
//ustvari nov racun, napaka 400 pomeni neveljaven vnos, 409 pa zasedeno uporabnisko ime ali e-posto
export const registriraj = (uporabnik) => posljiJson("/registracija", "POST", uporabnik);
