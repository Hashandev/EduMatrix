import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api, { errorMessage } from "../../api";
import StatusPill from "../../components/StatusPill";
import { money } from "../../money";

// "2026-12-20T08:49:28Z" -> "Dec 20, 2026, 2:19 PM"
function niceDate(text) {
  return text ? new Date(text).toLocaleString(undefined, { dateStyle: "medium", timeStyle: "short" }) : "-";
}

// Student: every payment I made, newest first
export default function PaymentHistory() {
  const [payments, setPayments] = useState(null); // null = loading
  const [names, setNames] = useState({}); // { itemId: "title" }
  const [error, setError] = useState("");

  useEffect(() => {
    // My payments + class and study pack titles (payments only keep the item id)
    Promise.all([api.get("/payments/me?size=100"), api.get("/classes"), api.get("/study-packs")])
      .then(([payRes, classRes, packRes]) => {
        setPayments(payRes.data);
        const map = {};
        classRes.data.forEach((c) => (map[c.id] = c.title));
        packRes.data.forEach((p) => (map[p.id] = p.title));
        setNames(map);
      })
      .catch((err) => setError(errorMessage(err)));
  }, []);

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Payment History</h1>
          <p>Every payment you made for classes and study packs</p>
        </div>
        <Link className="btn light" to="/student/bank-details">Bank Details</Link>
      </div>

      {error && <div className="alert error">{error}</div>}

      <div className="card">
        <table className="table">
          <thead>
            <tr>
              <th>Item</th>
              <th>Type</th>
              <th>Amount</th>
              <th>Payment</th>
              <th>Status</th>
              <th>Placed</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {payments &&
              payments.map((p) => (
                <tr key={p.id}>
                  <td><b>{names[p.itemId] || "Item removed"}</b></td>
                  <td>{p.itemType === "CLASS" ? "Class" : "Study pack"}</td>
                  <td>LKR {money(p.amount)}</td>
                  <td>{p.method === "CARD" ? "Card" : "Bank transfer"}</td>
                  <td><StatusPill status={p.status} /></td>
                  <td className="muted">{niceDate(p.createdAt)}</td>
                  <td>
                    {p.slipUrl && (
                      <a className="link-btn" href={p.slipUrl} target="_blank" rel="noreferrer">View slip</a>
                    )}
                  </td>
                </tr>
              ))}
          </tbody>
        </table>
        {!error && payments === null && <p className="muted" style={{ padding: 12 }}>Loading...</p>}
        {payments && payments.length === 0 && (
          <div className="empty">
            <h3>No payments yet</h3>
            <p>When you buy a class or a study pack, it shows here.</p>
            <Link className="btn red-solid" to="/student/buy-class" style={{ marginTop: 14 }}>Buy a class</Link>
          </div>
        )}
      </div>

      <p className="muted small-line" style={{ marginTop: 14 }}>
        A bank transfer stays <b>PENDING</b> until the admin checks your slip. A rejected payment can be paid again.
      </p>
    </div>
  );
}
