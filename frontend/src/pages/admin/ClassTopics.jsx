import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import api, { errorMessage } from "../../api";
import Icon from "../../components/Icon";
import Modal from "../../components/Modal";

// Admin: the topics of one class (Classes -> Content)
// URL: /admin/classes/:classId
export default function ClassTopics() {
  const { classId } = useParams(); // the id from the URL
  const [courseClass, setCourseClass] = useState(null);
  const [topics, setTopics] = useState([]);
  const [search, setSearch] = useState("");
  const [form, setForm] = useState(null); // null = pop-up closed
  const [error, setError] = useState("");

  // GET /api/classes/{classId}/topics
  function loadTopics() {
    api
      .get("/classes/" + classId + "/topics")
      .then((response) => setTopics(response.data))
      .catch((err) => setError(errorMessage(err)));
  }

  useEffect(() => {
    api.get("/classes/" + classId).then((r) => setCourseClass(r.data));
    loadTopics();
  }, [classId]);

  const shown = topics.filter((t) => t.title.toLowerCase().includes(search.toLowerCase()));

  // New topic -> POST, edit -> PUT /api/topics/{id}
  async function handleSave(e) {
    e.preventDefault();
    try {
      if (form.id) {
        await api.put("/topics/" + form.id, form);
      } else {
        await api.post("/classes/" + classId + "/topics", form);
      }
      setForm(null);
      loadTopics();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  // DELETE /api/topics/{id}
  async function handleDelete(topic) {
    if (!window.confirm("Delete " + topic.title + " and everything inside it?")) return;
    try {
      await api.delete("/topics/" + topic.id);
      loadTopics();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  return (
    <div>
      <div className="crumbs">
        <Link to="/admin/classes">Classes</Link>
        <Icon name="chevron" size={14} />
        <span>{courseClass ? courseClass.title : "..."}</span>
        <Icon name="chevron" size={14} />
        <span>Topics</span>
      </div>

      <div className="page-head">
        <div>
          <h1>Class Content</h1>
          <p>{courseClass ? courseClass.title : ""}</p>
        </div>
        <button className="btn" onClick={() => setForm({ title: "", visible: true })}>
          <Icon name="plus" size={16} /> Add topic
        </button>
      </div>

      {error && <div className="alert error">{error}</div>}

      <div className="card">
        <div className="toolbar">
          <input placeholder="Search topics..." value={search} onChange={(e) => setSearch(e.target.value)} />
        </div>

        <table className="table">
          <thead>
            <tr>
              <th>Title</th>
              <th>Lessons</th>
              <th>Zoom classes</th>
              <th>Tutes</th>
              <th>Visible</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {shown.map((t) => (
              <tr key={t.id}>
                <td><b>{t.title}</b></td>
                <td>{t.lessonCount}</td>
                <td>{t.zoomCount}</td>
                <td>{t.tuteCount}</td>
                <td>
                  {t.visible ? (
                    <span className="ok-icon"><Icon name="check" size={22} /></span>
                  ) : (
                    <span className="muted"><Icon name="eyeOff" size={20} /></span>
                  )}
                </td>
                <td>
                  <div className="actions">
                    <Link className="link-btn" to={"/admin/classes/" + classId + "/topics/" + t.id}>
                      <Icon name="list" size={16} /> Lessons &amp; content
                    </Link>
                    <button className="link-btn" onClick={() => setForm(t)}>
                      <Icon name="edit" size={16} /> Edit
                    </button>
                    <button className="link-btn red" onClick={() => handleDelete(t)}>
                      <Icon name="trash" size={16} /> Delete
                    </button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        <p className="muted" style={{ padding: "14px 12px 0" }}>Showing {shown.length} result(s)</p>
      </div>

      <Modal open={form !== null} title={form && form.id ? "Edit topic" : "Add topic"} onClose={() => setForm(null)}>
        {form && (
          <form className="form" onSubmit={handleSave}>
            <div className="field">
              <label>Title</label>
              <input
                value={form.title}
                onChange={(e) => setForm({ ...form, title: e.target.value })}
                placeholder="Unit 01 - Mechanics"
                required
              />
            </div>
            <label className="check-row">
              <input
                type="checkbox"
                checked={form.visible}
                onChange={(e) => setForm({ ...form, visible: e.target.checked })}
              />
              Visible to students
            </label>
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
