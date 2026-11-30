import { Link, useLocation, useNavigate } from "react-router-dom";
import { logout } from "../api/authApi";
import "./Header.css";

function Header() {
  const navigate = useNavigate();
  useLocation(); // 주소가 바뀔 때마다 다시 그려서 로그인 상태를 새로 읽음
  const isLoggedIn = localStorage.getItem("token") !== null;

  // 로그아웃
  const handleLogout = () => {
    logout();
    navigate("/login");
  };

  return (
    <header className="Header">
      <Link to="/" className="Header_logo">
        슬슬
      </Link>
      {isLoggedIn && (
        <div className="Header_menu">
          <Link to="/tasks/new" className="btn btn_primary btn_small">
            + 추가
          </Link>
          <button type="button" className="btn btn_small" onClick={handleLogout}>
            로그아웃
          </button>
        </div>
      )}
    </header>
  );
}

export default Header;
