import { Outlet } from "react-router-dom";
import Header from "./components/Header";
import "./App.css";

function App() {
  return (
    <div className="App">
      <Header />
      <main className="AppMain">
        <Outlet />
      </main>
    </div>
  );
}

export default App;
