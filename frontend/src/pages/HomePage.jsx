import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { addLog, completeTask, getHome, getTodayPicks } from "../api/taskApi";
import { getErrorMessage } from "../utils/task";
import TaskCard from "../components/TaskCard";
import DoneModal from "../components/DoneModal";
import "./HomePage.css";

// 홈 응답의 4묶음을 이 순서로 보여줌
const SECTIONS = [
  { key: "late", title: "늦음" },
  { key: "today", title: "오늘" },
  { key: "soon", title: "슬슬" },
  { key: "relaxed", title: "여유" },
];

function HomePage() {
  const [home, setHome] = useState(null);
  const [picks, setPicks] = useState([]); // 오늘의 몫
  const [doneTarget, setDoneTarget] = useState(null); // "방금 했어" 창을 연 할 일

  // 홈 4묶음과 오늘의 몫을 동시에 불러오기
  const loadHome = async () => {
    const [homeData, picksData] = await Promise.all([getHome(), getTodayPicks()]);
    setHome(homeData);
    setPicks(picksData);
  };

  // 화면이 처음 뜰 때 한 번 불러오기
  useEffect(() => {
    loadHome();
  }, []);

  // 할 일 완료 → 홈에서 빠짐
  const handleComplete = async (task) => {
    if (!confirm(`'${task.title}' 완료할까요?`)) return;
    try {
      await completeTask(task.id);
      loadHome();
    } catch (err) {
      alert(getErrorMessage(err, "완료하지 못했어요."));
    }
  };

  // 방금 했어 → 다음 날짜가 바뀌어서 다른 묶음으로 이동할 수 있음
  const handleDone = async (doneDate, memo) => {
    try {
      await addLog(doneTarget.id, { doneDate, memo });
      setDoneTarget(null);
      loadHome();
    } catch (err) {
      alert(getErrorMessage(err, "기록하지 못했어요.")); // 같은 날 중복(409), 미래 날짜(400) 등
    }
  };

  if (!home) {
    return <p className="loading">불러오는 중...</p>;
  }

  const isEmpty = SECTIONS.every((section) => home[section.key].length === 0);

  return (
    <div className="HomePage">
      {/* 오늘의 몫: 밀린 일이 많아도 오늘은 최대 3개만 */}
      {picks.length > 0 && (
        <section className="HomePage_picks">
          <h2>오늘의 몫</h2>
          <p className="muted">오늘은 이것만 해도 충분해요.</p>
          <div className="HomePage_list">
            {picks.map((task) => (
              <TaskCard
                key={task.id}
                task={task}
                onComplete={handleComplete}
                onDone={setDoneTarget}
              />
            ))}
          </div>
        </section>
      )}

      {isEmpty && (
        <div className="HomePage_empty">
          <p>아직 챙길 일이 없어요.</p>
          <Link to="/tasks/new" className="btn btn_primary">
            첫 할 일 추가하기
          </Link>
        </div>
      )}

      {SECTIONS.map((section) =>
        home[section.key].length > 0 && (
          <section key={section.key} className={`HomePage_section HomePage_section_${section.key}`}>
            <h2>
              {section.title} <span className="muted">{home[section.key].length}</span>
            </h2>
            <div className="HomePage_list">
              {home[section.key].map((task) => (
                <TaskCard
                  key={task.id}
                  task={task}
                  onComplete={handleComplete}
                  onDone={setDoneTarget}
                />
              ))}
            </div>
          </section>
        ),
      )}

      {doneTarget && (
        <DoneModal task={doneTarget} onClose={() => setDoneTarget(null)} onSubmit={handleDone} />
      )}
    </div>
  );
}

export default HomePage;
