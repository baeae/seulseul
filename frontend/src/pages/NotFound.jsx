import { Link } from "react-router-dom";

function NotFound() {
  return (
    <div className="form">
      <h1>페이지를 찾을 수 없어요</h1>
      <Link to="/" className="link">
        홈으로 가기
      </Link>
    </div>
  );
}

export default NotFound;
