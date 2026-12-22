import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api, { errorMessage, fileUrl, uploadFile } from "../../api";
import Icon from "../../components/Icon";
import Modal from "../../components/Modal";
import StatusPill from "../../components/StatusPill";

// Empty form for a new class (new classes are PUBLISHED, so students see them at once)
const EMPTY = {
  title: "",
  subject: "",
  teacher: "",
  description: "",
  monthlyFee: "",
  imageId: null,
  status: "PUBLISHED",
};

export default function Classes() {
  const [classes, setClasses] = useState([]);
  const [search, setSearch] = useState("");
  const [statusFilter, setStatusFilter] = useState("ALL");
  const [form, setForm] = useState(null); // null = pop-up closed
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState("");

  // GET /api/classes/all -> every class, drafts too
  function loadClasses() {
    api
      .get("/classes/all")
      .then((response) => setClasses(response.data))
      .catch((err) => setError(errorMessage(err)));
  }

  useEffect(() => {
    loadClasses();
  }, []);

  const shown = classes.filter((c) => {
    const text = (c.title + " " + c.subject + " " + c.teacher).toLowerCase();
    const matchSearch = text.includes(search.toLowerCase());
    const matchStatus = statusFilter === "ALL" || c.status === statusFilter;
    return matchSearch && matchStatus;
  });

  function handleChange(e) {
    setForm({ ...form, [e.target.name]: e.target.value });
  }

  // Open the pop-up (new class or edit) without an old error message
  function openForm(values) {
    setError("");
    setForm(values);
  }

  // Close the pop-up and remove its error message
  function closeForm() {
    setError("");
    setForm(null);
  }

  // Upload the thumbnail first, then keep its id in the form
  async function handleImage(e) {
    const file = e.target.files[0];
    if (!file) return;
    setError("");
    setUploading(true);
    try {
      const saved = await uploadFile(file); // POST /api/files
      // Use the newest form (current), so text typed during the upload is kept.
      // If the pop-up was closed or shows another class, do not change it.
      setForm((current) =>
        current && current.id === form.id ? { ...current, imageId: saved.id } : current
      );
    } catch (err) {
      setError(errorMessage(err));
    }
    setUploading(false);
  }

  // New class -> POST /api/classes, edit -> PUT /api/classes/{id}
  async function handleSave(e) {
    e.preventDefault();
    setError("");
    const data = { ...form, monthlyFee: Number(form.monthlyFee) };
    try {
      if (form.id) {
        await api.put("/classes/" + form.id, data);
      } else {
        await api.post("/classes", data);
      }
      setForm(null);
      loadClasses();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  // DELETE /api/classes/{id} (also deletes its topics and content)
  async function handleDelete(c) {
    if (!window.confirm("Delete " + c.title + "? All its topics, lessons and tutes will be deleted too.")) return;
    try {
      await api.delete("/classes/" + c.id);
      loadClasses();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Classes</h1>
          <p>Published classes show on the student's Buy Class page</p>
        </div>
        <button className="btn" onClick={() => openForm(EMPTY)}>
          <Icon name="plus" size={16} /> New class
        </button>
      </div>

      {/* When the pop-up is open, the error shows inside it instead */}
      {error && !form && <div className="alert error">{error}</div>}

      <div className="card">
        <div className="toolbar">
          <input placeholder="Search classes..." value={search} onChange={(e) => setSearch(e.target.value)} />
          <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
            <option value="ALL">All status</option>
            <option value="PUBLISHED">Published</option>
            <option value="DRAFT">Draft</option>
          </select>
        </div>

        <table className="table">
          <thead>
            <tr>
              <th></th>
              <th>Title</th>
              <th>Subject</th>
              <th>Teacher</th>
              <th>Price</th>
              <th>Status</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {shown.map((c) => (
              <tr key={c.id}>
                <td className="thumb-cell">
                  {c.imageId ? (
                    <img className="thumb" src={fileUrl(c.imageId)} alt="" />
                  ) : (
                    <div className="thumb empty-thumb"><Icon name="image" /></div>
                  )}
                </td>
                <td>
                  <b>{c.title}</b>
                  <div className="muted">{c.description}</div>
                </td>
                <td>{c.subject}</td>
                <td>{c.teacher}</td>
                <td>LKR {c.monthlyFee.toLocaleString(undefined, { minimumFractionDigits: 2 })}</td>
                <td><StatusPill status={c.status} /></td>
                <td>
                  <div className="actions">
                    <Link className="link-btn" to={"/admin/classes/" + c.id}>
                      <Icon name="list" size={16} /> Content
                    </Link>
                    <button className="link-btn" onClick={() => openForm(c)}>
                      <Icon name="edit" size={16} /> Edit
                    </button>
                    <button className="link-btn red" onClick={() => handleDelete(c)}>
                      <Icon name="trash" size={16} /> Delete
                    </button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {shown.length === 0 && <p className="muted" style={{ padding: 12 }}>No classes yet.</p>}
      </div>

      <Modal open={form !== null} title={form && form.id ? "Edit class" : "New class"} onClose={closeForm}>
        {form && (
          <form className="form" onSubmit={handleSave}>
            {error && <div className="alert error">{error}</div>}
            <div className="image-pick">
              {form.imageId ? (
                <img className="thumb big" src={fileUrl(form.imageId)} alt="" />
              ) : (
                <div className="thumb big empty-thumb"><Icon name="image" size={28} /></div>
              )}
              <label className="btn light">
                <Icon name="upload" size={16} /> {uploading ? "Uploading..." : "Choose image"}
                <input type="file" accept="image/*" onChange={handleImage} hidden />
              </label>
            </div>

            <div className="field">
              <label>Title</label>
              <input name="title" value={form.title} onChange={handleChange} placeholder="2027 A/L Physics Theory" required />
            </div>
            <div className="form-row">
              <div className="field">
                <label>Subject</label>
                <input name="subject" value={form.subject} onChange={handleChange} required />
              </div>
              <div className="field">
                <label>Teacher</label>
                <input name="teacher" value={form.teacher} onChange={handleChange} required />
              </div>
            </div>
            <div className="form-row">
              <div className="field">
                <label>Monthly fee (LKR)</label>
                <input type="number" min="0" name="monthlyFee" value={form.monthlyFee} onChange={handleChange} required />
              </div>
              <div className="field">
                <label>Status</label>
                <select name="status" value={form.status} onChange={handleChange}>
                  <option value="PUBLISHED">Published</option>
                  <option value="DRAFT">Draft (hidden)</option>
                </select>
              </div>
            </div>
            <div className="field">
              <label>Description</label>
              <textarea name="description" rows="3" value={form.description || ""} onChange={handleChange} />
            </div>
            <div className="form-buttons">
              <button type="button" className="btn light" onClick={closeForm}>Cancel</button>
              <button className="btn" disabled={uploading}>Save</button>
            </div>
          </form>
        )}
      </Modal>
    </div>
  );
}
