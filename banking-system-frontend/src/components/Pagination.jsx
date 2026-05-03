export default function Pagination({ page, totalPages, onPageChange }) {
  if (totalPages <= 1) {
    return null;
  }

  const windowStart = Math.max(1, page - 2);
  const windowEnd = Math.min(totalPages, windowStart + 4);
  const pages = [];
  for (let value = windowStart; value <= windowEnd; value += 1) {
    pages.push(value);
  }

  return (
    <div className="paginationBar">
      <button className="ghostButton" type="button" onClick={() => onPageChange(page - 1)} disabled={page === 1}>
        Previous
      </button>
      <div className="paginationPages">
        {pages.map((value) => (
          <button
            key={value}
            className={`paginationButton ${value === page ? 'active' : ''}`}
            type="button"
            onClick={() => onPageChange(value)}
          >
            {value}
          </button>
        ))}
      </div>
      <button className="ghostButton" type="button" onClick={() => onPageChange(page + 1)} disabled={page === totalPages}>
        Next
      </button>
    </div>
  );
}
