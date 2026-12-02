import { useState } from "react";
import Header from "./Header";
import StranRegistracija from "./StranRegistracija";
import StranStatistika from "./StranStatistika";
import StranStroski from "./StranStroski";
import StranKategorije from "./StranKategorije";

function App(){
    const [stran, setStran] = useState("stroski");
    return (
        <div style={{ maxWidth: "1200px", margin: "0 auto", padding: "20px" }}>
            <Header aktivnaStran={stran} obIzbiri={setStran} />
            {stran === "registracija" && <StranRegistracija />}
            {stran === "statistika" && <StranStatistika />}
            {stran === "kategorije" && <StranKategorije />}
            {stran === "stroski" && <StranStroski />}
        </div>
    );
}

export default App;