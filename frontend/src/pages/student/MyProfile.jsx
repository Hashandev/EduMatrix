import { useEffect, useState } from "react";
import api, { errorMessage } from "../../api";
import { saveUser } from "../../auth";

// Student ID shown on the card, made from the last 6 letters of the user id
function studentId(id) {
  return "EM-" + id.slice(-6).toUpperCase();
}

export default function MyProfile() {
  const [form, setForm] = useState(null); // null = still loading
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  // Runs once when the page opens: GET /api/users/me
  useEffect(() => {
    api
      .get("/users/me")
      .then((response) => setForm(response.data))
      .catch((err) => setError(errorMessage(err)));
  }, []);

  function handleChange(e) {
    setForm({ ...form, [e.target.name]: e.target.value });
  }

  async function handleSave(e) {
    e.preventDefault();
    setError("");
    setSuccess("");
    try {
      // PUT /api/users/me -> save my new details
      const response = await api.put("/users/me", form);
      setForm(response.data);
      saveUser(response.data); // so the top bar shows the new name
      setSuccess("Profile saved.");
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  if (!form) {
    return error ? <div className="alert error">{error}</div> : <p className="muted">Loading...</p>;
  }

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>My Profile</h1>
          <p>Your student ID and personal details</p>
        </div>
      </div>

      <div className="profile-grid">
        <div className="id-card">
          <small>Student ID</small>
          <div className="id">{studentId(form.id)}</div>
          <div className="row"><span>Name</span><b>{form.firstName} {form.lastName}</b></div>
          <div className="row"><span>Email</span><b>{form.email}</b></div>
          <div className="row"><span>Phone</span><b>{form.phone || "-"}</b></div>
        </div>

        <form className="card form" onSubmit={handleSave}>
          {error && <div className="alert error">{error}</div>}
          {success && <div className="alert success">{success}</div>}

          <div className="form-row">
            <div className="field">
              <label>First name</label>
              <input name="firstName" value={form.firstName} onChange={handleChange} required />
            </div>
            <div className="field">
              <label>Last name</label>
              <input name="lastName" value={form.lastName} onChange={handleChange} required />
            </div>
          </div>
          <div className="field">
            <label>Email</label>
            <input type="email" name="email" value={form.email} onChange={handleChange} required />
          </div>
          <div className="field">
            <label>Phone</label>
            <input name="phone" value={form.phone || ""} onChange={handleChange} />
          </div>
          <div className="field">
            <label>Address</label>
            <textarea name="address" rows="3" value={form.address || ""} onChange={handleChange} />
          </div>
          <div className="form-buttons">
            <button className="btn">Save changes</button>
          </div>
        </form>
      </div>
    </div>
  );
}
