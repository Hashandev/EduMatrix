import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import api, { errorMessage } from "../api";
import { saveLogin, homePath } from "../auth";

export default function Login() {
  const navigate = useNavigate();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function handleSubmit(e) {
    e.preventDefault(); // stop the browser from reloading the page
    setError("");
    setLoading(true);
    try {
      // POST /api/auth/login -> { token, user }
      const response = await api.post("/auth/login", { email, password });
      saveLogin(response.data.token, response.data.user);
      navigate(homePath(response.data.user));
    } catch (err) {
      setError(errorMessage(err));
    }
    setLoading(false);
  }

  return (
    <div className="auth-page">
      <div className="auth-left">
        <span className="logo">E</span>
        <h1>EduMatrix</h1>
        <p>Your classes, study packs, results and an AI helper for your PDF notes, all in one place.</p>
      </div>

      <div className="auth-right">
        <form className="auth-box form" onSubmit={handleSubmit}>
          <div>
            <h2>Welcome back</h2>
            <p className="muted">Log in to your account</p>
          </div>

          {error && <div className="alert error">{error}</div>}

          <div className="field">
            <label>Email</label>
            <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
          </div>
          <div className="field">
            <label>Password</label>
            <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} required />
          </div>

          <button className="btn" disabled={loading}>
            {loading ? "Logging in..." : "Log in"}
          </button>
          <p className="switch">
            No account? <Link to="/register">Register</Link>
          </p>
        </form>
      </div>
    </div>
  );
}
