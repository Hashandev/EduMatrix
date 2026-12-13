import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import api, { errorMessage } from "../api";
import { saveLogin } from "../auth";

export default function Register() {
  const navigate = useNavigate();
  // One object for all the form fields (like a Python dict)
  const [form, setForm] = useState({
    firstName: "",
    lastName: "",
    email: "",
    password: "",
    phone: "",
    address: "",
  });
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  // Update one field: { ...form } copies the old values, then we change one key
  function handleChange(e) {
    setForm({ ...form, [e.target.name]: e.target.value });
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");
    if (form.password.length < 8) {
      setError("Password must be at least 8 characters.");
      return;
    }
    setLoading(true);
    try {
      // POST /api/auth/register -> creates a STUDENT and returns { token, user }
      const response = await api.post("/auth/register", form);
      saveLogin(response.data.token, response.data.user);
      navigate("/student");
    } catch (err) {
      setError(errorMessage(err));
    }
    setLoading(false);
  }

  return (
    <div className="auth-page">
      <div className="auth-left">
        <span className="logo">E</span>
        <h1>Join EduMatrix</h1>
        <p>Create your student account and start learning today.</p>
      </div>

      <div className="auth-right">
        <form className="auth-box form" onSubmit={handleSubmit}>
          <div>
            <h2>Create account</h2>
            <p className="muted">It only takes a minute</p>
          </div>

          {error && <div className="alert error">{error}</div>}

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
            <label>Password (8+ characters)</label>
            <input type="password" name="password" value={form.password} onChange={handleChange} required />
          </div>
          <div className="field">
            <label>Phone</label>
            <input name="phone" value={form.phone} onChange={handleChange} />
          </div>
          <div className="field">
            <label>Address (for study pack delivery)</label>
            <input name="address" value={form.address} onChange={handleChange} />
          </div>

          <button className="btn" disabled={loading}>
            {loading ? "Creating..." : "Register"}
          </button>
          <p className="switch">
            Have an account? <Link to="/login">Log in</Link>
          </p>
        </form>
      </div>
    </div>
  );
}
