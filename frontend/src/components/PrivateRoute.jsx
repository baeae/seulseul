import { Navigate } from "react-router-dom";

// 토큰이 없으면 화면을 보여주지 않고 바로 로그인 화면으로
// (토큰이 만료된 경우는 API가 401을 주고, axiosInstance 응답 인터셉터가 처리)
function PrivateRoute({ children }) {
  const token = localStorage.getItem("token");
  if (!token) {
    return <Navigate to="/login" replace />;
  }
  return children;
}

export default PrivateRoute;
