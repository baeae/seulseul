import "./Pagination.css";

function Pagination({ page, totalPages, onChange }) {
  if (totalPages <= 1) return null;

  return (
    <div className="Pagination">
      <button
        type="button"
        className="btn btn_small"
        disabled={page === 0}
        onClick={() => onChange(page - 1)}
      >
        이전
      </button>
      <span className="muted">
        {page + 1} / {totalPages}
      </span>
      <button
        type="button"
        className="btn btn_small"
        disabled={page + 1 >= totalPages}
        onClick={() => onChange(page + 1)}
      >
        다음
      </button>
    </div>
  );
}

export default Pagination;
