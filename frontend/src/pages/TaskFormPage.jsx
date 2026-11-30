import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { createTask } from "../api/taskApi";
import { today } from "../utils/date";
import { TYPE_LABEL, getErrorMessage } from "../utils/task";
import "./TaskFormPage.css";

const TYPES = ["ONCE", "REPEAT", "DAY"];

// 추가 화면: 종류(할 일 / 반복하는 일 / 챙길 날)를 고르면 입력칸이 바뀜
function TaskFormPage() {
  const navigate = useNavigate();
  const [type, setType] = useState("ONCE");
  const [form, setForm] = useState({
    title: "",
    memo: "",
    dueDate: "", // ONCE
    intervalDays: "", // REPEAT
    lastDoneDate: "", // REPEAT (선택)
    eventDate: "", // DAY
    yearly: true, // DAY
    remindBeforeDays: "7", // DAY
  });
  const [error, setError] = useState("");

  // 체크박스는 value가 아니라 checked로 읽음
  const changeValue = (e) => {
    const { name, type: inputType, value, checked } = e.target;
    setForm({ ...form, [name]: inputType === "checkbox" ? checked : value });
  };

  // 화면 입력값 → 백엔드 TaskCreateRequest 모양 (고른 종류의 항목만 보냄)
  const toRequest = () => {
    const request = { type, title: form.title, memo: form.memo || null };
    if (type === "ONCE") {
      request.dueDate = form.dueDate;
    }
    if (type === "REPEAT") {
      request.intervalDays = Number(form.intervalDays);
      request.lastDoneDate = form.lastDoneDate || null;
    }
    if (type === "DAY") {
      request.eventDate = form.eventDate;
      request.yearly = form.yearly;
      request.remindBeforeDays = form.remindBeforeDays === "" ? null : Number(form.remindBeforeDays);
    }
    return request;
  };

  const submitTask = async (e) => {
    e.preventDefault();
    try {
      await createTask(toRequest());
      navigate("/");
    } catch (err) {
      setError(getErrorMessage(err, "등록하지 못했어요."));
    }
  };

  return (
    <form className="form" onSubmit={submitTask}>
      <h1>추가</h1>

      {/* 종류 토글 */}
      <div className="TaskFormPage_types">
        {TYPES.map((t) => (
          <button
            key={t}
            type="button"
            className={`btn ${type === t ? "btn_primary" : ""}`}
            onClick={() => setType(t)}
          >
            {TYPE_LABEL[t]}
          </button>
        ))}
      </div>

      <label className="field">
        제목
        <input name="title" type="text" value={form.title} onChange={changeValue} maxLength={100} required />
      </label>

      {type === "ONCE" && (
        <label className="field">
          마감일
          <input name="dueDate" type="date" value={form.dueDate} onChange={changeValue} required />
        </label>
      )}

      {type === "REPEAT" && (
        <>
          <label className="field">
            며칠마다 하나요?
            <input
              name="intervalDays"
              type="number"
              min={1}
              value={form.intervalDays}
              onChange={changeValue}
              placeholder="예: 7"
              required
            />
          </label>
          <label className="field">
            마지막으로 한 날 (선택)
            <input
              name="lastDoneDate"
              type="date"
              max={today()}
              value={form.lastDoneDate}
              onChange={changeValue}
            />
          </label>
        </>
      )}

      {type === "DAY" && (
        <>
          <label className="field">
            날짜
            <input name="eventDate" type="date" value={form.eventDate} onChange={changeValue} required />
          </label>
          <label className="check">
            <input name="yearly" type="checkbox" checked={form.yearly} onChange={changeValue} />
            매년 반복 (생일, 기념일)
          </label>
          <label className="field">
            며칠 전부터 챙길까요?
            <input
              name="remindBeforeDays"
              type="number"
              min={0}
              value={form.remindBeforeDays}
              onChange={changeValue}
            />
          </label>
        </>
      )}

      <label className="field">
        메모 (선택)
        <textarea name="memo" rows={3} value={form.memo} onChange={changeValue} maxLength={255} />
      </label>

      {error && <p className="error">{error}</p>}

      <div className="TaskFormPage_actions">
        <button type="button" className="btn" onClick={() => navigate(-1)}>
          취소
        </button>
        <button type="submit" className="btn btn_primary">
          등록하기
        </button>
      </div>
    </form>
  );
}

export default TaskFormPage;
