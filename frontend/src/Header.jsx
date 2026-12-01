//gumb preklaplja med stranjo s stroski in registracijo, napis in dejanje doloci App
function Header({ napisGumba, obKliku }){
    return (
        <nav className="navbar navbar-dark justify-content-center mb-4 r-2" style={{ backgroundColor: "rgb(74, 80, 77)", borderRadius:"5px"}}>
            <div className="container-fluid justify-content-between">
                <span className="navbar-brand mb-0 h1">Spremljanje stroškov</span>
                <button type="button" className="btn btn-sm btn-outline-light" onClick={obKliku}>{napisGumba}</button>
            </div>
        </nav>
    )
}

export default Header;
