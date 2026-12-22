import { useEffect, useState } from "react";
import api, { errorMessage } from "../../api";
import StatusPill from "../../components/StatusPill";
import { money } from "../../money";

const PER_PAGE = 10; // rows on one page

function niceDate(text) {
  return text ? new Date(text).toLocaleString(undefined, { dateStyle: "medium", timeStyle: "short" }) : "-";
}

// Admin: every payment. Check bank slips and Approve / Reject them.
export default function Payments() {
  const [payments, setPayments] = useState([]);
  const [userNames, setUserNames] = useState({}); // { userId: "Nimal Perera" }
  const [itemNames, setItemNames] = useState({}); // { itemId: "class or pack title" }
  const [tab, setTab] = useState("ALL");
  const [search, setSearch] = useState("");
  const [page, setPage] = useState(1);
  const [error, setError] = useState("");

  // GET /api/payments -> every payment, newest first
  function loadPayments() {
    api
      .get("/payments")
      .then((r) => setPayments(r.data))
      .catch((err) => setError(errorMessage(err)));
  }

  useEffect(() => {
    loadPayments();
    // Names for the table (payments only keep ids)
    Promise.all([api.get("/users"), api.get("/classes/all"), api.get("/study-packs")]).then(
      ([userRes, classRes, packRes]) => {
        const users = {};
        userRes.data.forEach((u) => (users[u.id] = u.firstName + " " + u.lastName));
        setUserNames(users);
        const items = {};
        classRes.data.forEach((c) => (items[c.id] = c.title));
        packRes.data.forEach((p) => (items[p.id] = p.title));
        setItemNames(items);
      }
    );
  }, []);

  // How many payments have this status (for the numbers on the tabs)
  function count(status) {
    return status === "ALL" ? payments.length : payments.filter((p) => p.status === status).length;
  }

  // Filter by tab and search text
  const filtered = payments.filter((p) => {
    const matchTab = tab === "ALL" || p.status === tab;
    const text = ((userNames[p.userId] || "") + " " + (itemNames[p.itemId] || "")).toLowerCase();
    return matchTab && text.includes(search.toLowerCase());
  });

  // Only the rows of the current page (like list[start:end] in Python)
  const pageCount = Math.max(1, Math.ceil(filtered.length / PER_PAGE));
  const start = (page - 1) * PER_PAGE;
  const shown = filtered.slice(start, start + PER_PAGE);

  function changeTab(t) {
    setTab(t);
    setPage(1);
  }

  // PUT /api/payments/{id}/approve  or  /reject
  async function decide(payment, action) {
    const who = userNames[payment.userId] || "this student";
    if (!window.confirm(action === "approve" ? "Approve the payment of " + who + "?" : "Reject the payment of " + who + "?")) return;
    try {
      await api.put("/payments/" + payment.id + "/" + action);
      loadPayments();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Payments</h1>
          <p>Check bank slips and approve them. Card payments are approved at once.</p>
        </div>
      </div>

      {error && <div className="alert error">{error}</div>}

      <div className="center-tabs">
        {[
          ["ALL", "All"],
          ["PENDING", "Pending approval"],
          ["APPROVED", "Approved"],
          ["REJECTED", "Rejected"],
        ].map(([key, label]) => (
          <button key={key} className={tab === key ? "ctab active" : "ctab"} onClick={() => changeTab(key)}>
            {label} <span className="count">{count(key)}</span>
          </button>
        ))}
      </div>

      <div className="card">
        <div className="toolbar">
          <input
            placeholder="Search student or item..."
            value={search}
            onChange={(e) => {
              setSearch(e.target.value);
              setPage(1);
            }}
          />
        </div>

        <table className="table">
          <thead>
            <tr>
              <th>Student</th>
              <th>Item</th>
              <th>Total</th>
              <th>Payment</th>
              <th>Slip</th>
              <th>Status</th>
              <th>Placed</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {shown.map((p) => (
              <tr key={p.id}>
                <td><b>{userNames[p.userId] || "-"}</b></td>
                <td>
                  {itemNames[p.itemId] || "Item removed"}
                  <div className="muted">{p.itemType === "CLASS" ? "Class" : "Study pack"}</div>
                </td>
                <td>LKR {money(p.amount)}</td>
                <td>{p.method === "CARD" ? "Card" : "Bank transfer"}</td>
                <td>
                  {p.slipUrl ? (
                    <a className="link-btn" href={p.slipUrl} target="_blank" rel="noreferrer">View</a>
                  ) : (
                    <span className="muted">—</span>
                  )}
                </td>
                <td><StatusPill status={p.status} /></td>
                <td className="muted">{niceDate(p.createdAt)}</td>
                <td>
                  {p.status === "PENDING" && (
                    <div className="actions">
                      <button className="btn small green-solid" onClick={() => decide(p, "approve")}>Approve</button>
                      <button className="btn danger small" onClick={() => decide(p, "reject")}>Reject</button>
                    </div>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {shown.length === 0 && <p className="muted" style={{ padding: 12 }}>No payments.</p>}

        <div className="pager">
          <span className="muted">
            Showing {filtered.length === 0 ? 0 : start + 1} to {Math.min(start + PER_PAGE, filtered.length)} of {filtered.length} results
          </span>
          <div className="pager-buttons">
            <button className="btn light small" disabled={page === 1} onClick={() => setPage(page - 1)}>Previous</button>
            <span>Page {page} of {pageCount}</span>
            <button className="btn light small" disabled={page === pageCount} onClick={() => setPage(page + 1)}>Next</button>
          </div>
        </div>
      </div>
    </div>
  );
}
