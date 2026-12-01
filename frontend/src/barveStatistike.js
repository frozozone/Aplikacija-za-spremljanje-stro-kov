//barva kategorije se izracuna iz njenega mesta med kategorijami in njihovega stevila (hsl)
//fiksnega seznama barv ni, zato nove kategorije dobijo barvo same, barve pa so enakomerno razporejene po krogu barv
//graf in tabela uporabljata isto funkcijo z istima argumentoma, zato je barva iste kategorije povsod enaka
const ZACETNI_ODTENEK = 210; //zacnemo pri modri

export const barvaKategorije = (indeks, stevilo) => {
    const odtenek = Math.round(ZACETNI_ODTENEK + (360 * indeks) / Math.max(stevilo, 1)) % 360;
    const svetlost = indeks % 2 === 0 ? 45 : 58; //sosednji izseki se loceno se po svetlosti
    return `hsl(${odtenek}, 65%, ${svetlost}%)`;
};