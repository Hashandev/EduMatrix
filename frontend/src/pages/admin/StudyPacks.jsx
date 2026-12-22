import { useEffect, useState } from "react";
import api, { errorMessage, fileUrl, uploadFile } from "../../api";
import Icon from "../../components/Icon";
import Modal from "../../components/Modal";
import { money } from "../../money";

const EMPTY = { title: "", classId: "", description: "", price: "", imageId: null };

// Admin: add, edit and delete study packs
export default function AdminStudyPacks() {
  const [packs, setPacks] = useState([]);
  const [classes, setClasses] = useState([]);
  const [search, setSearch] = useState("");
  const [form, setForm] = useState(null); // null = pop-up closed
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState("");

  // GET /api/study-packs
  function loadPacks() {
    api
      .get("/study-packs")
      .then((r) => setPacks(r.data))
      .catch((err) => setError(errorMessage(err)));
  }

  useEffect(() => {
    loadPacks();
    api.get("/classes/all").then((r) => setClasses(r.data)); // for the class drop-down
  }, []);

  function className(classId) {
    const c = classes.find((x) => x.id === classId);
    return c ? c.title : "-";
  }

  const shown = packs.filter((p) => p.title.toLowerCase().includes(search.toLowerCase()));

  function handleChange(e) {
    setForm({ ...form, [e.target.name]: e.target.value });
  }

  // Upload the picture first, then keep its id in the form
  async function handleImage(e) {
    const file = e.target.files[0];
    if (!file) return;
    setUploading(true);
    try {
      const saved = await uploadFile(file);
      setForm({ ...form, imageId: saved.id });
    } catch (err) {
      setError(errorMessage(err));
    }
    setUploading(false);
  }

  // New -> POST, edit -> PUT /api/study-packs/{id}
  async function handleSave(e) {
    e.preventDefault();
    const data = { ...form, price: Number(form.price) };
    try {
      if (form.id) {
        await api.put("/study-packs/" + form.id, data);
      } else {
        await api.post("/study-packs", data);
      }
      setForm(null);
      loadPacks();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  // DELETE /api/study-packs/{id}
  async function handleDelete(pack) {
    if (!window.confirm("Delete " + pack.title + "?")) return;
    try {
      await api.delete("/study-packs/" + pack.id);
      loadPacks();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Study Packs</h1>
          <p>Every pack shows on the student's Study Packs page</p>
        </div>
        <button className="btn" onClick={() => setForm(EMPTY)}>
          <Icon name="plus" size={16} /> New study pack
        </button>
      </div>

      {error && <div className="alert error">{error}</div>}

      <div className="card">
        <div className="toolbar">
          <input placeholder="Search study packs..." value={search} onChange={(e) => setSearch(e.target.value)} />
        </div>

        <table className="table">
          <thead>
            <tr>
              <th></th>
              <th>Title</th>
              <th>Class</th>
              <th>Price</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {shown.map((p) => (
              <tr key={p.id}>
                <td className="thumb-cell">
                  {p.imageId ? (
                    <img className="thumb" src={fileUrl(p.imageId)} alt="" />
                  ) : (
                    <div className="thumb empty-thumb"><Icon name="image" /></div>
                  )}
                </td>
                <td>
                  <b>{p.title}</b>
                  <div className="muted">{p.description}</div>
                </td>
                <td>{className(p.classId)}</td>
                <td>LKR {money(p.price)}</td>
                <td>
                  <div className="actions">
                    <button className="link-btn" onClick={() => setForm(p)}>
                      <Icon name="edit" size={16} /> Edit
                    </button>
                    <button className="link-btn red" onClick={() => handleDelete(p)}>
                      <Icon name="trash" size={16} /> Delete
                    </button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {shown.length === 0 && <p className="muted" style={{ padding: 12 }}>No study packs yet.</p>}
      </div>

      <Modal open={form !== null} title={form && form.id ? "Edit study pack" : "New study pack"} onClose={() => setForm(null)}>
        {form && (
          <form className="form" onSubmit={handleSave}>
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
              <input name="title" value={form.title} onChange={handleChange} placeholder="Physics Unit 1 Paper Pack" required />
            </div>
            <div className="form-row">
              <div className="field">
                <label>Class</label>
                <select name="classId" value={form.classId} onChange={handleChange} required>
                  <option value="">Choose a class</option>
                  {classes.map((c) => (
                    <option key={c.id} value={c.id}>{c.title}</option>
                  ))}
                </select>
              </div>
              <div className="field">
                <label>Price (LKR)</label>
                <input type="number" min="0" name="price" value={form.price} onChange={handleChange} required />
              </div>
            </div>
            <div className="field">
              <label>Description</label>
              <textarea name="description" rows="3" value={form.description || ""} onChange={handleChange} />
            </div>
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
