import { useEffect, useState } from "react";
import api, { errorMessage } from "../../api";

// Student: my exam results
export default function MyPerformance() {
  const [results, setResults] = useState(null); // null = loading
  const [error, setError] = useState("");

  useEffect(() => {
    api
      .get("/results/me")
      .then((r) => {
        // newest exam first ("2026-12-08" text compares correctly)
        const sorted = [...r.data].sort((a, b) => (b.examDate || "").localeCompare(a.examDate || ""));
        setResults(sorted);
      })
      .catch((err) => setError(errorMessage(err)));
  }, []);

  // Small numbers for the 3 cards (like sum() / max() in Python)
  const count = results ? results.length : 0;
  const total = results ? results.reduce((sum, r) => sum + r.marks, 0) : 0;
  const average = count > 0 ? (total / count).toFixed(1) : "-";
  const best = count > 0 ? Math.max(...results.map((r) => r.marks)) : "-";

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>My Performance</h1>
          <p>Your exam marks</p>
        </div>
      </div>

      {error && <div className="alert error">{error}</div>}

      <div className="stat-cards">
        <div className="stat-card"><span>Exams taken</span><b>{count}</b></div>
        <div className="stat-card"><span>Average marks</span><b>{average}</b></div>
        <div className="stat-card"><span>Best marks</span><b>{best}</b></div>
      </div>

      <div className="card">
        <table className="table">
          <thead>
            <tr>
              <th>Class</th>
              <th>Exam</th>
              <th>Date</th>
              <th>Marks</th>
            </tr>
          </thead>
          <tbody>
            {results &&
              results.map((r) => (
                <tr key={r.id}>
                  <td>{r.classTitle}</td>
                  <td><b>{r.examName}</b></td>
                  <td>{r.examDate || "-"}</td>
                  <td><b>{r.marks}</b></td>
                </tr>
              ))}
          </tbody>
        </table>
        {results && results.length === 0 && <p className="muted" style={{ padding: 12 }}>No results yet.</p>}
        {!error && results === null && <p className="muted" style={{ padding: 12 }}>Loading...</p>}
      </div>
    </div>
  );
}
