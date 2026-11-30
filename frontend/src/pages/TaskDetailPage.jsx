import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import {
  addLog,
  cancelCompleteTask,
  changeInterval,
  completeTask,
  deleteLog,
  getIntervalSuggestion,
  getLogs,
  getTask,
} from "../api/taskApi";
import { TYPE_LABEL, getErrorMessage } from "../utils/task";
import DoneModal from "../components/DoneModal";
import "./TaskDetailPage.css";

// 상세 화면: 종류별 정보 + (할 일) 완료/취소, (반복하는 일) 방금 했어 + 기록 이력
function TaskDetailPage() {
  const { id } = useParams(); // 주소 /tasks/:id 의 id
  const [task, setTask] = useState(null);
  const [logs, setLogs] = useState(null); // {content: [...], page: {number, totalPages, ...}}
  const [page, setPage] = useState(0);
  const [showDone, setShowDone] = useState(false);
  const [suggestion, setSuggestion] = useState(null); // 주기 제안
  const [keepInterval, setKeepInterval] = useState(false); // "그대로"를 눌렀는지
  const [error, setError] = useState("");

  // 할 일 + (반복하는 일이면) 기록 이력, 주기 제안 불러오기
  const loadTask = async (pageNumber) => {
    try {
      const data = await getTask(id);
      setTask(data);
      if (data.type === "REPEAT") {
        const [logsData, suggestionData] = await Promise.all([
          getLogs(id, pageNumber),
          getIntervalSuggestion(id),
        ]);
        setLogs(logsData);
        setSuggestion(suggestionData);
      }
    } catch (err) {
      setError(getErrorMessage(err, "할 일을 불러오지 못했어요.")); // 남의 할 일(403), 없음(404)
    }
  };

  // 주소의 id나 페이지가 바뀔 때마다 다시 불러오기
  useEffect(() => {
    loadTask(page);
  }, [id, page]);

  const handleComplete = async () => {
    try {
      await completeTask(id);
      loadTask(page);
    } catch (err) {
      alert(getErrorMessage(err, "완료하지 못했어요."));
    }
  };

  const handleCancelComplete = async () => {
    try {
      await cancelCompleteTask(id);
      loadTask(page);
    } catch (err) {
      alert(getErrorMessage(err, "완료를 취소하지 못했어요."));
    }
  };

  // 방금 했어 → 첫 페이지로 (새 기록이 맨 위에 보이게)
  const handleDone = async (doneDate, memo) => {
    try {
      await addLog(id, { doneDate, memo });
      setShowDone(false);
      if (page === 0) {
        loadTask(0);
      } else {
        setPage(0);
      }
    } catch (err) {
      alert(getErrorMessage(err, "기록하지 못했어요."));
    }
  };

  // 주기 제안 받아들이기 → 주기만 바뀌고 기록은 그대로
  const handleChangeInterval = async () => {
    try {
      await changeInterval(id, suggestion.suggestedInterval);
      loadTask(page);
    } catch (err) {
      alert(getErrorMessage(err, "주기를 바꾸지 못했어요."));
    }
  };

  // 기록 삭제 → 마지막으로 한 날이 다시 계산됨 (백엔드)
  const handleDeleteLog = async (log) => {
    if (!confirm(`${log.doneDate} 기록을 지울까요?`)) return;
    try {
      await deleteLog(id, log.id);
      loadTask(page);
    } catch (err) {
      alert(getErrorMessage(err, "기록을 지우지 못했어요."));
    }
  };

  if (error) {
    return (
      <div className="form">
        <p className="error">{error}</p>
        <Link to="/" className="link">
          홈으로 가기
        </Link>
      </div>
    );
  }

  if (!task) {
    return <p className="loading">불러오는 중...</p>;
  }

  return (
    <div className="TaskDetailPage">
      <Link to="/" className="link TaskDetailPage_back">
        ← 홈으로
      </Link>

      <div className="TaskDetailPage_head">
        <span className="muted">{TYPE_LABEL[task.type]}</span>
        <h1>{task.title}</h1>
        {task.memo && <p className="TaskDetailPage_memo">{task.memo}</p>}
      </div>

      {/* 종류별 정보 */}
      <dl className="TaskDetailPage_info">
        {task.type === "ONCE" && (
          <>
            <dt>마감일</dt>
            <dd>{task.dueDate}</dd>
            <dt>상태</dt>
            <dd>{task.completedAt ? `완료 (${task.completedAt.slice(0, 10)})` : "진행 중"}</dd>
          </>
        )}
        {task.type === "REPEAT" && (
          <>
            <dt>주기</dt>
            <dd>{task.intervalDays}일마다</dd>
            <dt>마지막으로 한 날</dt>
            <dd>{task.lastDoneDate || "아직 기록 없음"}</dd>
          </>
        )}
        {task.type === "DAY" && (
          <>
            <dt>날짜</dt>
            <dd>{task.eventDate}</dd>
            <dt>반복</dt>
            <dd>{task.yearly ? "매년" : "한 번"}</dd>
            <dt>미리 챙기기</dt>
            <dd>{task.remindBeforeDays}일 전부터</dd>
          </>
        )}
      </dl>

      {/* 종류별 버튼 */}
      {task.type === "ONCE" &&
        (task.completedAt ? (
          <button type="button" className="btn" onClick={handleCancelComplete}>
            완료 취소
          </button>
        ) : (
          <button type="button" className="btn btn_primary" onClick={handleComplete}>
            완료
          </button>
        ))}

      {task.type === "REPEAT" && (
        <>
          <button type="button" className="btn btn_primary" onClick={() => setShowDone(true)}>
            방금 했어
          </button>

          {/* 주기 제안 카드: 실제 평균이 설정과 20% 이상 다를 때만 */}
          {suggestion?.suggestedInterval && !keepInterval && (
            <div className="TaskDetailPage_suggest">
              <p>
                실제로는 평균 <strong>{suggestion.averageInterval.toFixed(1)}일</strong>마다 해요.
                <br />
                {suggestion.suggestedInterval}일로 바꿀까요?
              </p>
              <div className="TaskDetailPage_suggestActions">
                <button type="button" className="btn btn_small" onClick={() => setKeepInterval(true)}>
                  그대로
                </button>
                <button type="button" className="btn btn_primary btn_small" onClick={handleChangeInterval}>
                  {suggestion.suggestedInterval}일로 바꾸기
                </button>
              </div>
            </div>
          )}

          <section className="TaskDetailPage_logs">
            <h2>기록</h2>
            {logs && logs.content.length === 0 && <p className="muted">아직 기록이 없어요.</p>}
            {logs &&
              logs.content.map((log) => (
                <div key={log.id} className="TaskDetailPage_log">
                  <div>
                    <p>{log.doneDate}</p>
                    {log.memo && <p className="muted">{log.memo}</p>}
                  </div>
                  <button
                    type="button"
                    className="btn btn_small btn_danger"
                    onClick={() => handleDeleteLog(log)}
                  >
                    삭제
                  </button>
                </div>
              ))}

            {/* 페이지 버튼 (10개씩) */}
            {logs && logs.page.totalPages > 1 && (
              <div className="TaskDetailPage_paging">
                <button
                  type="button"
                  className="btn btn_small"
                  disabled={page === 0}
                  onClick={() => setPage(page - 1)}
                >
                  이전
                </button>
                <span className="muted">
                  {page + 1} / {logs.page.totalPages}
                </span>
                <button
                  type="button"
                  className="btn btn_small"
                  disabled={page + 1 >= logs.page.totalPages}
                  onClick={() => setPage(page + 1)}
                >
                  다음
                </button>
              </div>
            )}
          </section>
        </>
      )}

      {showDone && (
        <DoneModal task={task} onClose={() => setShowDone(false)} onSubmit={handleDone} />
      )}
    </div>
  );
}

export default TaskDetailPage;
