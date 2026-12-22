import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api, { errorMessage } from "../../api";
import Icon from "../../components/Icon";
import Modal from "../../components/Modal";

function niceDate(text) {
  return text ? new Date(text).toLocaleString(undefined, { dateStyle: "medium", timeStyle: "short" }) : "";
}

// Student: ask a question and see the admin's replies
export default function Help() {
  const [tickets, setTickets] = useState(null); // null = loading
  const [asking, setAsking] = useState(false); // pop-up open?
  const [question, setQuestion] = useState("");
  const [error, setError] = useState("");

  // GET /api/help/me -> my questions, newest first
  function loadTickets() {
    api
      .get("/help/me")
      .then((r) => {
        const sorted = [...r.data].sort((a, b) => (b.createdAt || "").localeCompare(a.createdAt || ""));
        setTickets(sorted);
      })
      .catch((err) => setError(errorMessage(err)));
  }

  useEffect(() => {
    loadTickets();
  }, []);

  // POST /api/help { question }
  async function handleAsk(e) {
    e.preventDefault();
    try {
      await api.post("/help", { question: question });
      setQuestion("");
      setAsking(false);
      loadTickets();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Help</h1>
          <p>Ask about a class, a payment or your account. We will reply here.</p>
        </div>
        <button className="btn red-solid" onClick={() => setAsking(true)}>
          <Icon name="plus" size={16} /> New ticket
        </button>
      </div>

      {error && <div className="alert error">{error}</div>}

      <div className="card no-pad">
        <div className="card-head">
          <h3>My tickets</h3>
        </div>

        {!error && tickets === null && <p className="muted" style={{ padding: 20 }}>Loading...</p>}

        {tickets && tickets.length === 0 && (
          <div className="empty">
            <p>No tickets yet. Ask about a class, a payment or your account, and we will reply here.</p>
            <button className="btn light" onClick={() => setAsking(true)} style={{ marginTop: 14 }}>
              <Icon name="help" size={16} /> Ask a question
            </button>
          </div>
        )}

        {tickets &&
          tickets.map((t) => (
            <div key={t.id} className="ticket">
              <div className="ticket-top">
                <span className={t.status === "ANSWERED" ? "pill green" : "pill yellow"}>
                  {t.status === "ANSWERED" ? "Answered" : "Waiting"}
                </span>
                <span className="muted small-line">{niceDate(t.createdAt)}</span>
              </div>
              <p className="ticket-q">{t.question}</p>
              {t.reply ? (
                <div className="ticket-reply">
                  <small>Reply from EduMatrix · {niceDate(t.repliedAt)}</small>
                  <p>{t.reply}</p>
                </div>
              ) : (
                <p className="muted small-line">We have not replied yet.</p>
              )}
            </div>
          ))}
      </div>

      <p className="muted small-line" style={{ marginTop: 16 }}>
        Paying by bank transfer? See <Link to="/student/bank-details">Bank Details</Link>. Your payments are in{" "}
        <Link to="/student/payments">Payment History</Link>.
      </p>

      <Modal open={asking} title="New ticket" onClose={() => setAsking(false)}>
        <form className="form" onSubmit={handleAsk}>
          <div className="field">
            <label>Your question</label>
            <textarea
              rows="5"
              value={question}
              onChange={(e) => setQuestion(e.target.value)}
              placeholder="e.g. I paid by bank transfer yesterday but my class is still pending."
              required
            />
          </div>
          <div className="form-buttons">
            <button type="button" className="btn light" onClick={() => setAsking(false)}>Cancel</button>
            <button className="btn red-solid">Send</button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
