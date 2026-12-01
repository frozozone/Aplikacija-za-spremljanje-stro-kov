//gumba Stroški in Statistika preklapljata med razdelkoma, gumb desno preklaplja med stranjo s stroski in registracijo, kateri razdelek je odprt in kaj se zgodi ob kliku doloci App
function Header({ aktivnaStran, obIzbiri }){
    const jeRegistracija = aktivnaStran === "registracija";
    const razredGumba = (stran) => `btn btn-sm ${aktivnaStran === stran ? "btn-light" : "btn-outline-light"}`;
    return (
        <nav className="navbar navbar-dark justify-content-center mb-4 r-2" style={{ backgroundColor: "rgb(74, 80, 77)", borderRadius:"5px"}}>
            <div className="container-fluid justify-content-between">
                <span className="navbar-brand mb-0 h1">Spremljanje stroškov</span>
                <div className="d-flex gap-2">
                    <button type="button" className={razredGumba("stroski")} onClick={() => obIzbiri("stroski")}>Stroški</button>
                    <button type="button" className={razredGumba("statistika")} onClick={() => obIzbiri("statistika")}>Statistika</button>
                </div>
                <button type="button" className="btn btn-sm btn-outline-light" onClick={() => obIzbiri(jeRegistracija ? "stroski" : "registracija")}>
                    {jeRegistracija ? "Nazaj na stroške" : "Ustvari račun"}
                </button>
            </div>
        </nav>
    )
}

export default Header;