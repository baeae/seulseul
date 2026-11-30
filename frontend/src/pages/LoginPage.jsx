import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { login } from "../api/authApi";
import { getErrorMessage } from "../utils/task";

function LoginPage() {
  const navigate = useNavigate();
  const [form, setForm] = useState({ email: "", password: "" });
  const [error, setError] = useState("");

  //입력할 때마다 상태 수정
  const changeValue = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  //로그인
  const submitLogin = async (e) => {
    e.preventDefault();
    try {
      await login(form);
      navigate("/");
    } catch (err) {
      setError(getErrorMessage(err, "로그인에 실패했어요."));
    }
  };

  return (
    <form className="form" onSubmit={submitLogin}>
      <h1>로그인</h1>
      <label className="field">
        이메일
        <input name="email" type="email" value={form.email} onChange={changeValue} required />
      </label>
      <label className="field">
        비밀번호
        <input name="password" type="password" value={form.password} onChange={changeValue} required />
      </label>

      {error && <p className="error">{error}</p>}

      <button type="submit" className="btn btn_primary">
        로그인
      </button>
      <Link to="/signup" className="link">
        아직 회원이 아니라면 회원가입
      </Link>
    </form>
  );
}

export default LoginPage;
