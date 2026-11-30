import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { getCompletedTasks, searchTasks } from "../api/taskApi";
import { TYPE_LABEL, getErrorMessage } from "../utils/task";
import Pagination from "../components/Pagination";
import "./TaskListPage.css";

const TYPE_OPTIONS = ["", "ONCE", "REPEAT", "DAY"];

const getSubText = (task) => {
  if (task.type === "ONCE") {
    return task.completedAt ? `완료 ${task.completedAt.slice(0, 10)}` : `마감 ${task.dueDate}`;
  }
  if (task.type === "REPEAT") {
    return `${task.intervalDays}일마다 · 마지막 ${task.lastDoneDate || "기록 없음"}`;
  }
  return `${task.eventDate}${task.yearly ? " · 매년" : ""}`;
};

function TaskListPage() {
  const [tab, setTab] = useState("all");
  const [keywordInput, setKeywordInput] = useState("");
  const [typeInput, setTypeInput] = useState("");
  const [search, setSearch] = useState({ keyword: "", type: "" });
  const [page, setPage] = useState(0);
  const [result, setResult] = useState(null);
  const [error, setError] = useState("");

  const loadList = async () => {
    try {
      const data =
        tab === "all"
          ? await searchTasks({ keyword: search.keyword, type: search.type, page })
          : await getCompletedTasks(page);
      setResult(data);
      setError("");
    } catch (err) {
      setError(getErrorMessage(err, "목록을 불러오지 못했어요."));
    }
  };

  useEffect(() => {
    loadList();
  }, [tab, search, page]);

  const changeTab = (nextTab) => {
    setTab(nextTab);
    setPage(0);
  };

  const submitSearch = (e) => {
    e.preventDefault();
    setSearch({ keyword: keywordInput, type: typeInput });
    setPage(0);
  };

  return (
    <div className="TaskListPage">
      <div className="TaskListPage_tabs">
        <button
          type="button"
          className={`btn ${tab === "all" ? "btn_primary" : ""}`}
          onClick={() => changeTab("all")}
        >
          전체
        </button>
        <button
          type="button"
          className={`btn ${tab === "completed" ? "btn_primary" : ""}`}
          onClick={() => changeTab("completed")}
        >
          완료
        </button>
      </div>

      {tab === "all" && (
        <form className="TaskListPage_search" onSubmit={submitSearch}>
          <input
            type="text"
            placeholder="제목 검색"
            value={keywordInput}
            onChange={(e) => setKeywordInput(e.target.value)}
          />
          <select value={typeInput} onChange={(e) => setTypeInput(e.target.value)}>
            {TYPE_OPTIONS.map((type) => (
              <option key={type} value={type}>
                {type === "" ? "전체 종류" : TYPE_LABEL[type]}
              </option>
            ))}
          </select>
          <button type="submit" className="btn btn_primary">
            검색
          </button>
        </form>
      )}

      {error && <p className="error">{error}</p>}
      {!result && !error && <p className="loading">불러오는 중...</p>}

      {result && (
        <>
          <p className="muted">총 {result.page.totalElements}개</p>

          {result.content.length === 0 && (
            <p className="TaskListPage_empty muted">
              {tab === "all" ? "조건에 맞는 할 일이 없어요." : "아직 완료한 할 일이 없어요."}
            </p>
          )}

          <div className="TaskListPage_list">
            {result.content.map((task) => (
              <Link key={task.id} to={`/tasks/${task.id}`} className="TaskListPage_item">
                <span className="TaskListPage_type">{TYPE_LABEL[task.type]}</span>
                <span className="TaskListPage_title">{task.title}</span>
                <span className="TaskListPage_sub">{getSubText(task)}</span>
              </Link>
            ))}
          </div>

          <Pagination page={page} totalPages={result.page.totalPages} onChange={setPage} />
        </>
      )}
    </div>
  );
}

export default TaskListPage;
