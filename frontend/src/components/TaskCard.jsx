import { useNavigate } from "react-router-dom";
import { TYPE_LABEL, getDaysText } from "../utils/task";
import "./TaskCard.css";

// 홈의 할 일 카드 하나. 종류에 따라 버튼만 바뀜
// - 할 일(ONCE): 완료
// - 반복하는 일(REPEAT): 방금 했어
// - 챙길 날(DAY): 버튼 없음
function TaskCard({ task, onComplete, onDone }) {
  const navigate = useNavigate();

  return (
    <div className={`TaskCard TaskCard_${task.status}`}>
      <button
        type="button"
        className="TaskCard_info"
        onClick={() => navigate(`/tasks/${task.id}`)}
      >
        <span className="TaskCard_type">{TYPE_LABEL[task.type]}</span>
        <span className="TaskCard_title">{task.title}</span>
        <span className="TaskCard_days">
          {getDaysText(task.type, task.daysLeft)} · {task.nextDate}
        </span>
      </button>

      {task.type === "ONCE" && (
        <button type="button" className="btn btn_small" onClick={() => onComplete(task)}>
          완료
        </button>
      )}
      {task.type === "REPEAT" && (
        <button type="button" className="btn btn_primary btn_small" onClick={() => onDone(task)}>
          방금 했어
        </button>
      )}
    </div>
  );
}

export default TaskCard;
