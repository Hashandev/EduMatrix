import { useEffect, useState } from "react";
import api, { errorMessage } from "../../api";
import Modal from "../../components/Modal";
import StatusPill from "../../components/StatusPill";
import { STEPS } from "../student/Deliveries";

// Admin: every study pack delivery, and change its status
export default function AdminDeliveries() {
  const [deliveries, setDeliveries] = useState([]);
  const [userNames, setUserNames] = useState({}); // { userId: "Nimal Perera" }
  const [tab, setTab] = useState("ALL");
  const [editing, setEditing] = useState(null); // { id, status, trackingNo } or null
  const [error, setError] = useState("");

  // GET /api/deliveries
  function loadDeliveries() {
    api
      .get("/deliveries")
      .then((r) => setDeliveries(r.data))
      .catch((err) => setError(errorMessage(err)));
  }

  useEffect(() => {
    loadDeliveries();
    api.get("/users").then((r) => {
      const names = {};
      r.data.forEach((u) => {
        names[u.id] = u.firstName + " " + u.lastName;
      });
      setUserNames(names);
    });
  }, []);

  const shown = deliveries.filter((d) => tab === "ALL" || d.status === tab);

  // PUT /api/deliveries/{id}/status  body: { status, trackingNo }
  async function handleSave(e) {
    e.preventDefault();
    try {
      await api.put("/deliveries/" + editing.id + "/status", {
        status: editing.status,
        trackingNo: editing.trackingNo,
      });
      setEditing(null);
      loadDeliveries();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Deliveries</h1>
          <p>Study packs to pack and send</p>
        </div>
      </div>

      {error && <div className="alert error">{error}</div>}

      <div className="card">
        <div className="toolbar tabs">
          {["ALL", ...STEPS].map((t) => (
            <button key={t} className={tab === t ? "tab active" : "tab"} onClick={() => setTab(t)}>
              {t}
            </button>
          ))}
        </div>

        <table className="table">
          <thead>
            <tr>
              <th>Student</th>
              <th>Study pack</th>
              <th>Address</th>
              <th>Tracking no</th>
              <th>Status</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {shown.map((d) => (
              <tr key={d.id}>
                <td><b>{userNames[d.userId] || d.userId}</b></td>
                <td>{d.studyPackTitle}</td>
                <td className="wrap-cell">{d.address}</td>
                <td>{d.trackingNo || "-"}</td>
                <td><StatusPill status={d.status} /></td>
                <td>
                  <div className="actions">
                    <button
                      className="btn light small"
                      onClick={() => setEditing({ id: d.id, status: d.status, trackingNo: d.trackingNo || "" })}
                    >
                      Update
                    </button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {shown.length === 0 && <p className="muted" style={{ padding: 12 }}>No deliveries.</p>}
      </div>

      <Modal open={editing !== null} title="Update delivery" onClose={() => setEditing(null)}>
        {editing && (
          <form className="form" onSubmit={handleSave}>
            <div className="field">
              <label>Status</label>
              <select value={editing.status} onChange={(e) => setEditing({ ...editing, status: e.target.value })}>
                {STEPS.map((s) => (
                  <option key={s} value={s}>{s}</option>
                ))}
              </select>
            </div>
            <div className="field">
              <label>Tracking number</label>
              <input
                value={editing.trackingNo}
                onChange={(e) => setEditing({ ...editing, trackingNo: e.target.value })}
                placeholder="e.g. SLPOST-123456"
              />
            </div>
            <div className="form-buttons">
              <button type="button" className="btn light" onClick={() => setEditing(null)}>Cancel</button>
              <button className="btn">Save</button>
            </div>
          </form>
        )}
      </Modal>
    </div>
  );
}
