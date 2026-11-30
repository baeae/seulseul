import { useState } from "react";
import { today, yesterday } from "../utils/date";
import "./DoneModal.css";

// "방금 했어" 창: 오늘 / 어제 / 날짜 선택 + 메모
// 날짜를 골라서 onSubmit(doneDate, memo)로 넘겨주기만 하고, API 호출은 부른 화면이 함
function DoneModal({ task, onClose, onSubmit }) {
  const [dateOption, setDateOption] = useState("today");
  const [pickedDate, setPickedDate] = useState(today());
  const [memo, setMemo] = useState("");
  const [submitting, setSubmitting] = useState(false);

  const getDoneDate = () => {
    if (dateOption === "today") return today();
    if (dateOption === "yesterday") return yesterday();
    return pickedDate;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    await onSubmit(getDoneDate(), memo);
    setSubmitting(false);
  };

  return (
    <div className="DoneModal_overlay" onClick={onClose}>
      {/* 창 안쪽을 눌렀을 때는 닫히지 않게 */}
      <form className="DoneModal form" onClick={(e) => e.stopPropagation()} onSubmit={handleSubmit}>
        <h2>{task.title}</h2>
        <p className="muted">언제 했나요?</p>

        <div className="DoneModal_options">
          <button
            type="button"
            className={`btn ${dateOption === "today" ? "btn_primary" : ""}`}
            onClick={() => setDateOption("today")}
          >
            오늘
          </button>
          <button
            type="button"
            className={`btn ${dateOption === "yesterday" ? "btn_primary" : ""}`}
            onClick={() => setDateOption("yesterday")}
          >
            어제
          </button>
          <button
            type="button"
            className={`btn ${dateOption === "pick" ? "btn_primary" : ""}`}
            onClick={() => setDateOption("pick")}
          >
            날짜 선택
          </button>
        </div>

        {dateOption === "pick" && (
          <label className="field">
            날짜
            <input
              type="date"
              value={pickedDate}
              max={today()}
              onChange={(e) => setPickedDate(e.target.value)}
              required
            />
          </label>
        )}

        <label className="field">
          메모 (선택)
          <input
            type="text"
            value={memo}
            maxLength={255}
            placeholder="예: 락스로 청소"
            onChange={(e) => setMemo(e.target.value)}
          />
        </label>

        <div className="DoneModal_actions">
          <button type="button" className="btn" onClick={onClose}>
            취소
          </button>
          <button type="submit" className="btn btn_primary" disabled={submitting}>
            기록하기
          </button>
        </div>
      </form>
    </div>
  );
}

export default DoneModal;
