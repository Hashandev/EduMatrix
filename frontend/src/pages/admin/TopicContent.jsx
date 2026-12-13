import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import api, { errorMessage, fileUrl, uploadFile } from "../../api";
import Icon from "../../components/Icon";
import Modal from "../../components/Modal";

// The 3 kinds of content (used for the "Add content" cards and the list icons)
const TYPES = {
  LESSON: { label: "Lesson", text: "A video for students to watch", icon: "play", color: "blue" },
  ZOOM: { label: "Zoom class", text: "A live class with a Join button", icon: "video", color: "sky" },
  TUTE: { label: "Tute", text: "A PDF file to open or download", icon: "file", color: "orange" },
};

// "2026-12-20T18:30:00" -> "20 Dec 2026, 6:30 PM"
export function niceTime(text) {
  return new Date(text).toLocaleString(undefined, {
    day: "numeric",
    month: "short",
    year: "numeric",
    hour: "numeric",
    minute: "2-digit",
  });
}

// Admin: lessons, tutes and zoom classes of one topic
// URL: /admin/classes/:classId/topics/:topicId
export default function TopicContent() {
  const { classId, topicId } = useParams();
  const navigate = useNavigate();
  const [courseClass, setCourseClass] = useState(null);
  const [topic, setTopic] = useState(null);
  const [contents, setContents] = useState([]);
  const [choosing, setChoosing] = useState(false); // the "Add content" cards pop-up
  const [form, setForm] = useState(null);          // the lesson/tute/zoom form pop-up
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState("");

  // GET /api/topics/{topicId}/contents
  function loadContents() {
    api
      .get("/topics/" + topicId + "/contents")
      .then((response) => setContents(response.data))
      .catch((err) => setError(errorMessage(err)));
  }

  useEffect(() => {
    api.get("/classes/" + classId).then((r) => setCourseClass(r.data));
    api.get("/topics/" + topicId).then((r) => setTopic(r.data));
    loadContents();
  }, [classId, topicId]);

  // A card was clicked -> open an empty form of that type
  function startNew(type) {
    setChoosing(false);
    setForm({ type: type, title: "", description: "", videoUrl: "", fileId: "", fileName: "", zoomLink: "", zoomTime: "" });
  }

  // Edit -> open the form with the saved values
  function startEdit(item) {
    setForm({
      ...item,
      description: item.description || "",
      // <input type="datetime-local"> needs "2026-12-20T18:30"
      zoomTime: item.zoomTime ? item.zoomTime.slice(0, 16) : "",
    });
  }

  function handleChange(e) {
    setForm({ ...form, [e.target.name]: e.target.value });
  }

  // Tute: upload the PDF first, then keep its id and name in the form
  async function handlePdf(e) {
    const file = e.target.files[0];
    if (!file) return;
    setUploading(true);
    try {
      const saved = await uploadFile(file); // POST /api/files
      setForm({ ...form, fileId: saved.id, fileName: saved.fileName });
    } catch (err) {
      setError(errorMessage(err));
    }
    setUploading(false);
  }

  // New -> POST /api/topics/{topicId}/contents, edit -> PUT /api/contents/{id}
  async function handleSave(e) {
    e.preventDefault();
    if (form.type === "TUTE" && !form.fileId) {
      setError("Please upload a PDF file.");
      return;
    }
    const data = { ...form, zoomTime: form.zoomTime || null };
    try {
      if (form.id) {
        await api.put("/contents/" + form.id, data);
      } else {
        await api.post("/topics/" + topicId + "/contents", data);
      }
      setForm(null);
      setError("");
      loadContents();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  // DELETE /api/contents/{id}
  async function handleDelete(item) {
    if (!window.confirm("Delete " + item.title + "?")) return;
    try {
      await api.delete("/contents/" + item.id);
      loadContents();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  // DELETE /api/topics/{topicId} -> then go back to the topic list
  async function handleDeleteTopic() {
    if (!window.confirm("Delete this whole topic and everything inside it?")) return;
    try {
      await api.delete("/topics/" + topicId);
      navigate("/admin/classes/" + classId);
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  // Small grey line under each item, e.g. "Zoom class · 20 Dec 2026, 6:30 PM"
  function detail(item) {
    if (item.type === "LESSON") return "Lesson · " + item.videoUrl;
    if (item.type === "TUTE") return "Tute · " + item.fileName;
    return "Zoom class · " + niceTime(item.zoomTime);
  }

  return (
    <div>
      <div className="crumbs">
        <Link to="/admin/classes">Classes</Link>
        <Icon name="chevron" size={14} />
        <Link to={"/admin/classes/" + classId}>{courseClass ? courseClass.title : "..."}</Link>
        <Icon name="chevron" size={14} />
        <span>{topic ? topic.title : "..."}</span>
      </div>

      <div className="page-head">
        <div>
          <h1>{topic ? topic.title : ""}</h1>
          <p>{courseClass ? courseClass.title : ""}</p>
        </div>
        <div className="head-buttons">
          <Link className="btn light" to={"/admin/classes/" + classId}>
            <Icon name="back" size={16} /> Back to content
          </Link>
          <button className="btn red-solid" onClick={handleDeleteTopic}>Delete</button>
        </div>
      </div>

      {error && <div className="alert error">{error}</div>}

      <div className="card no-pad">
        <div className="card-head">
          <div>
            <h3>Content</h3>
            <p className="muted">Students see these in this order (oldest first).</p>
          </div>
          <button className="btn" onClick={() => setChoosing(true)}>
            <Icon name="plus" size={16} /> Add content
          </button>
        </div>

        {contents.length === 0 && <p className="muted" style={{ padding: 20 }}>Nothing here yet. Click "Add content".</p>}

        {contents.map((item) => (
          <div key={item.id} className="content-row">
            <div className={"type-box " + TYPES[item.type].color}>
              <Icon name={TYPES[item.type].icon} />
            </div>
            <div className="content-info">
              <b>{item.title}</b>
              <span className="muted">{detail(item)}</span>
            </div>
            {item.type === "TUTE" && (
              <a className="link-btn" href={fileUrl(item.fileId)} target="_blank" rel="noreferrer">Open PDF</a>
            )}
            <button className="icon-btn blue" title="Edit" onClick={() => startEdit(item)}>
              <Icon name="edit" />
            </button>
            <button className="icon-btn red" title="Delete" onClick={() => handleDelete(item)}>
              <Icon name="trash" />
            </button>
          </div>
        ))}
      </div>

      {/* Step 1: choose what to add */}
      <Modal open={choosing} title="Add content" onClose={() => setChoosing(false)}>
        <p className="muted" style={{ marginTop: -10, marginBottom: 16 }}>What would you like to add to this topic?</p>
        <div className="type-cards">
          {Object.keys(TYPES).map((key) => (
            <button key={key} className="type-card" onClick={() => startNew(key)}>
              <div className={"type-box " + TYPES[key].color}>
                <Icon name={TYPES[key].icon} />
              </div>
              <div>
                <b>{TYPES[key].label}</b>
                <span className="muted">{TYPES[key].text}</span>
              </div>
            </button>
          ))}
        </div>
      </Modal>

      {/* Step 2: fill the form for that type */}
      <Modal
        open={form !== null}
        title={form ? (form.id ? "Edit " : "Add ") + TYPES[form.type].label.toLowerCase() : ""}
        onClose={() => setForm(null)}
      >
        {form && (
          <form className="form" onSubmit={handleSave}>
            <div className="field">
              <label>Name</label>
              <input name="title" value={form.title} onChange={handleChange} required />
            </div>
            <div className="field">
              <label>Description</label>
              <textarea name="description" rows="3" value={form.description} onChange={handleChange} />
            </div>

            {form.type === "LESSON" && (
              <div className="field">
                <label>YouTube video link</label>
                <input
                  name="videoUrl"
                  value={form.videoUrl}
                  onChange={handleChange}
                  placeholder="https://www.youtube.com/watch?v=..."
                  required
                />
              </div>
            )}

            {form.type === "TUTE" && (
              <div className="field">
                <label>PDF file (max 10 MB)</label>
                <label className="upload-box">
                  <Icon name="upload" size={24} />
                  {uploading ? "Uploading..." : form.fileName ? form.fileName : "Click to choose a PDF"}
                  <input type="file" accept="application/pdf" onChange={handlePdf} disabled={uploading} />
                </label>
              </div>
            )}

            {form.type === "ZOOM" && (
              <div className="form-row">
                <div className="field">
                  <label>Zoom link</label>
                  <input name="zoomLink" value={form.zoomLink} onChange={handleChange} placeholder="https://zoom.us/j/..." required />
                </div>
                <div className="field">
                  <label>Date and time</label>
                  <input type="datetime-local" name="zoomTime" value={form.zoomTime} onChange={handleChange} required />
                </div>
              </div>
            )}

            <div className="form-buttons">
              <button type="button" className="btn light" onClick={() => setForm(null)}>Cancel</button>
              <button className="btn" disabled={uploading}>Save</button>
            </div>
          </form>
        )}
      </Modal>
    </div>
  );
}
