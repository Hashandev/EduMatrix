import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api, { errorMessage } from "../../api";
import Icon from "../../components/Icon";

// The 4 steps of a delivery, in order
export const STEPS = ["PENDING", "PACKED", "SENT", "DELIVERED"];

// Student: where are my study packs?
export default function Deliveries() {
  const [deliveries, setDeliveries] = useState(null); // null = loading
  const [error, setError] = useState("");

  useEffect(() => {
    api
      .get("/deliveries/me")
      .then((r) => setDeliveries(r.data))
      .catch((err) => setError(errorMessage(err)));
  }, []);

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Tracking and Delivery</h1>
          <p>Follow your study packs</p>
        </div>
      </div>

      {error && <div className="alert error">{error}</div>}
      {!error && deliveries === null && <p className="muted">Loading...</p>}

      {deliveries && deliveries.length === 0 && (
        <div className="card empty">
          <Icon name="truck" size={40} />
          <h3>No deliveries yet</h3>
          <p>When you buy a study pack, you can track it here.</p>
          <Link className="btn red-solid" to="/student/study-packs" style={{ marginTop: 14 }}>Browse Study Packs</Link>
        </div>
      )}

      {deliveries &&
        deliveries.map((d) => {
          const current = STEPS.indexOf(d.status); // 0, 1, 2 or 3
          return (
            <div key={d.id} className="card topic-card">
              <div className="delivery-head">
                <div>
                  <h3>{d.studyPackTitle}</h3>
                  <span className="muted">{d.address}</span>
                </div>
                <div className="muted">Tracking no: <b>{d.trackingNo || "-"}</b></div>
              </div>

              {/* Progress line: done steps are navy, the rest grey */}
              <div className="track">
                {STEPS.map((step, index) => (
                  <div key={step} className={index <= current ? "track-step done" : "track-step"}>
                    <span className="dot">{index < current ? "✓" : index + 1}</span>
                    <small>{step}</small>
                  </div>
                ))}
              </div>
            </div>
          );
        })}
    </div>
  );
}
