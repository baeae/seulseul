import axiosInstance from "./axiosInstance";

// 회원가입
export const signup = async (member) => {
  // member : {email, password, nickname}
  const res = await axiosInstance.post("/api/auth/signup", member);
  return res.data;
};

// 로그인: 받은 토큰을 브라우저에 저장
export const login = async (loginInfo) => {
  // loginInfo : {email, password}
  const res = await axiosInstance.post("/api/auth/login", loginInfo);
  localStorage.setItem("token", res.data.token);
  return res.data;
};

// 로그아웃
export const logout = () => {
  localStorage.removeItem("token");
};
