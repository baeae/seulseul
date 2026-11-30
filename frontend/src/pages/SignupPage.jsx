import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { signup } from "../api/authApi";
import { getErrorMessage } from "../utils/task";

function SignupPage() {
  const navigate = useNavigate();
  const [form, setForm] = useState({ email: "", password: "", nickname: "" });
  const [error, setError] = useState("");

  const changeValue = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  // 회원가입: 성공하면 로그인 화면으로 (이메일 중복이면 409 메시지가 그대로 보임)
  const submitSignup = async (e) => {
    e.preventDefault();
    try {
      await signup(form);
      alert("가입했어요. 로그인해 주세요.");
      navigate("/login");
    } catch (err) {
      setError(getErrorMessage(err, "회원가입에 실패했어요."));
    }
  };

  return (
    <form className="form" onSubmit={submitSignup}>
      <h1>회원가입</h1>
      <label className="field">
        이메일
        <input name="email" type="email" value={form.email} onChange={changeValue} maxLength={100} required />
      </label>
      <label className="field">
        비밀번호 (8자 이상)
        <input name="password" type="password" value={form.password} onChange={changeValue} minLength={8} required />
      </label>
      <label className="field">
        닉네임
        <input name="nickname" type="text" value={form.nickname} onChange={changeValue} maxLength={30} required />
      </label>

      {error && <p className="error">{error}</p>}

      <button type="submit" className="btn btn_primary">
        가입하기
      </button>
      <Link to="/login" className="link">
        이미 회원이라면 로그인
      </Link>
    </form>
  );
}

export default SignupPage;
