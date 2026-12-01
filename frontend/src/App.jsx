import { useState } from "react";
import Header from "./Header";
import StranRegistracija from "./StranRegistracija";
import StranStatistika from "./StranStatistika";
import StranStroski from "./StranStroski";

function App(){
    const [stran, setStran] = useState("stroski"); //"stroski", "statistika" ali "registracija"
    return (
        <div style={{ maxWidth: "1200px", margin: "0 auto", padding: "20px" }}>
            <Header aktivnaStran={stran} obIzbiri={setStran} />
            {stran === "registracija" && <StranRegistracija />}
            {stran === "statistika" && <StranStatistika />}
            {stran === "stroski" && <StranStroski />}
        </div>
    );
}

export default App;