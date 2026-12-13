import { useEffect, useState } from "react";
import api, { errorMessage } from "../../api";
import Icon from "../../components/Icon";
import Modal from "../../components/Modal";

const EMPTY = { userId: "", classId: "", examName: "", marks: "", examDate: "" };

export default function Results() {
  const [results, setResults] = useState([]);
  const [students, setStudents] = useState([]);
  const [classes, setClasses] = useState([]);
  const [form, setForm] = useState(null); // null = pop-up closed
  const [error, setError] = useState("");

  // GET /api/results
  function loadResults() {
    api
      .get("/results")
      .then((response) => setResults(response.data))
      .catch((err) => setError(errorMessage(err)));
  }

  useEffect(() => {
    loadResults();
    // Students and classes are needed for the drop-downs in the form
    api.get("/users").then((r) => setStudents(r.data.filter((u) => u.role === "STUDENT")));
    api.get("/classes/all").then((r) => setClasses(r.data));
  }, []);

  // Find a student's name from the id
  function studentName(userId) {
    const s = students.find((u) => u.id === userId);
    return s ? s.firstName + " " + s.lastName : userId;
  }

  function handleChange(e) {
    setForm({ ...form, [e.target.name]: e.target.value });
  }

  // POST /api/results
  async function handleSave(e) {
    e.preventDefault();
    try {
      await api.post("/results", { ...form, marks: Number(form.marks) });
      setForm(null);
      loadResults();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  // DELETE /api/results/{id}
  async function handleDelete(r) {
    if (!window.confirm("Delete this result?")) return;
    try {
      await api.delete("/results/" + r.id);
      loadResults();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Results</h1>
          <p>Exam marks of students</p>
        </div>
        <button className="btn" onClick={() => setForm(EMPTY)}>
          <Icon name="plus" size={16} /> Add result
        </button>
      </div>

      {error && <div className="alert error">{error}</div>}

      <div className="card">
        <table className="table">
          <thead>
            <tr>
              <th>Student</th>
              <th>Class</th>
              <th>Exam</th>
              <th>Date</th>
              <th>Marks</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {results.map((r) => (
              <tr key={r.id}>
                <td><b>{studentName(r.userId)}</b></td>
                <td>{r.classTitle}</td>
                <td>{r.examName}</td>
                <td>{r.examDate || "-"}</td>
                <td><b>{r.marks}</b></td>
                <td>
                  <div className="actions">
                    <button className="btn danger small" onClick={() => handleDelete(r)}>
                      <Icon name="trash" size={14} /> Delete
                    </button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {results.length === 0 && <p className="muted" style={{ padding: 12 }}>No results yet.</p>}
      </div>

      <Modal open={form !== null} title="Add result" onClose={() => setForm(null)}>
        {form && (
          <form className="form" onSubmit={handleSave}>
            <div className="field">
              <label>Student</label>
              <select name="userId" value={form.userId} onChange={handleChange} required>
                <option value="">Choose a student</option>
                {students.map((s) => (
                  <option key={s.id} value={s.id}>{s.firstName} {s.lastName} ({s.email})</option>
                ))}
              </select>
            </div>
            <div className="field">
              <label>Class</label>
              <select name="classId" value={form.classId} onChange={handleChange} required>
                <option value="">Choose a class</option>
                {classes.map((c) => (
                  <option key={c.id} value={c.id}>{c.title}</option>
                ))}
              </select>
            </div>
            <div className="form-row">
              <div className="field">
                <label>Exam name</label>
                <input name="examName" value={form.examName} onChange={handleChange} placeholder="Paper 01" required />
              </div>
              <div className="field">
                <label>Marks (0 - 100)</label>
                <input type="number" min="0" max="100" name="marks" value={form.marks} onChange={handleChange} required />
              </div>
            </div>
            <div className="field">
              <label>Exam date</label>
              <input type="date" name="examDate" value={form.examDate} onChange={handleChange} />
            </div>
            <div className="form-buttons">
              <button type="button" className="btn light" onClick={() => setForm(null)}>Cancel</button>
              <button className="btn">Save</button>
            </div>
          </form>
        )}
      </Modal>
    </div>
  );
}
