import { Outlet } from "react-router-dom";
import Header from "./components/Header";
import "./App.css";

// 레이아웃: 모든 화면 위에 Header, 아래 Outlet 자리에 주소에 맞는 화면이 들어감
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
