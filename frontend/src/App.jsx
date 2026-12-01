import { useState } from "react";
import Header from "./Header";
import StranRegistracija from "./StranRegistracija";
import StranStroski from "./StranStroski";

function App(){
  const [prikaziRegistracijo, setPrikaziRegistracijo] = useState(false); //false pomeni, da je odprta stran s stroski

  return (
    <div style={{ maxWidth: "1200px", margin: "0 auto", padding: "20px" }}>
      <Header
        napisGumba={prikaziRegistracijo ? "Nazaj na stroške" : "Ustvari račun"}
        obKliku={() => setPrikaziRegistracijo(!prikaziRegistracijo)}
      />
      {prikaziRegistracijo ? <StranRegistracija /> : <StranStroski />}
    </div>
  );
}

export default App;
