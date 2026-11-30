import { login } from "./api/authApi";
import axiosInstance from "./api/axiosInstance";

// 3일차 2번 확인용 임시 화면 (3번에서 라우터와 화면으로 바꿀 예정)
function App() {
  const testLogin = async () => {
    await login({ email: "test@test.com", password: "12345678" });
    alert("로그인 성공, 토큰 저장됨");
  };

  const testHome = async () => {
    const res = await axiosInstance.get("/api/tasks/home");
    console.log(res.data);
    alert("홈 불러오기 성공 (콘솔 확인)");
  };

  return (
    <div>
      <button onClick={testLogin}>로그인 테스트</button>
      <button onClick={testHome}>홈 테스트</button>
    </div>
  );
}

export default App;
