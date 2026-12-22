import { useEffect, useState } from "react";
import api, { errorMessage } from "../../api";
import Modal from "../../components/Modal";

function niceDate(text) {
  return text ? new Date(text).toLocaleString(undefined, { dateStyle: "medium", timeStyle: "short" }) : "-";
}

// Admin: students' questions. Reply to the waiting ones.
export default function HelpTickets() {
  const [tickets, setTickets] = useState([]);
  const [userNames, setUserNames] = useState({});
  const [tab, setTab] = useState("OPEN");
  const [search, setSearch] = useState("");
  const [replying, setReplying] = useState(null); // the ticket in the pop-up
  const [reply, setReply] = useState("");
  const [error, setError] = useState("");

  // GET /api/help -> every ticket, newest first
  function loadTickets() {
    api
      .get("/help")
      .then((r) => {
        const sorted = [...r.data].sort((a, b) => (b.createdAt || "").localeCompare(a.createdAt || ""));
        setTickets(sorted);
      })
      .catch((err) => setError(errorMessage(err)));
  }

  useEffect(() => {
    loadTickets();
    api.get("/users").then((r) => {
      const names = {};
      r.data.forEach((u) => (names[u.id] = u.firstName + " " + u.lastName));
      setUserNames(names);
    });
  }, []);

  function count(status) {
    return status === "ALL" ? tickets.length : tickets.filter((t) => t.status === status).length;
  }

  const shown = tickets.filter((t) => {
    const matchTab = tab === "ALL" || t.status === tab;
    const text = (t.question + " " + (userNames[t.userId] || "")).toLowerCase();
    return matchTab && text.includes(search.toLowerCase());
  });

  function openReply(ticket) {
    setReplying(ticket);
    setReply(ticket.reply || "");
  }

  // PUT /api/help/{id}/reply { reply }
  async function handleReply(e) {
    e.preventDefault();
    try {
      await api.put("/help/" + replying.id + "/reply", { reply: reply });
      setReplying(null);
      loadTickets();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Help Tickets</h1>
          <p>Questions from students</p>
        </div>
      </div>

      {error && <div className="alert error">{error}</div>}

      <div className="center-tabs">
        {[
          ["OPEN", "Waiting"],
          ["ANSWERED", "Answered"],
          ["ALL", "All"],
        ].map(([key, label]) => (
          <button key={key} className={tab === key ? "ctab active" : "ctab"} onClick={() => setTab(key)}>
            {label} <span className="count">{count(key)}</span>
          </button>
        ))}
      </div>

      <div className="card">
        <div className="toolbar">
          <input placeholder="Search question or student..." value={search} onChange={(e) => setSearch(e.target.value)} />
        </div>

        <table className="table">
          <thead>
            <tr>
              <th>Question</th>
              <th>Status</th>
              <th>Asked</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {shown.map((t) => (
              <tr key={t.id}>
                <td className="wrap-cell wide-cell">
                  <b>{t.question}</b>
                  <div className="muted">{userNames[t.userId] || "-"}</div>
                </td>
                <td>
                  <span className={t.status === "ANSWERED" ? "pill green" : "pill yellow"}>
                    {t.status === "ANSWERED" ? "Answered" : "Waiting"}
                  </span>
                </td>
                <td className="muted">{niceDate(t.createdAt)}</td>
                <td>
                  <div className="actions">
                    <button className="btn small" onClick={() => openReply(t)}>
                      {t.status === "ANSWERED" ? "Edit reply" : "Reply"}
                    </button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {shown.length === 0 && <p className="muted" style={{ padding: 12 }}>No tickets here.</p>}
      </div>

      <Modal open={replying !== null} title="Reply to ticket" onClose={() => setReplying(null)}>
        {replying && (
          <form className="form" onSubmit={handleReply}>
            <div className="ticket-q-box">
              <small className="muted">{userNames[replying.userId] || "Student"} · {niceDate(replying.createdAt)}</small>
              <p>{replying.question}</p>
            </div>
            <div className="field">
              <label>Your reply</label>
              <textarea rows="5" value={reply} onChange={(e) => setReply(e.target.value)} required />
            </div>
            <div className="form-buttons">
              <button type="button" className="btn light" onClick={() => setReplying(null)}>Cancel</button>
              <button className="btn">Send reply</button>
            </div>
          </form>
        )}
      </Modal>
    </div>
  );
}
