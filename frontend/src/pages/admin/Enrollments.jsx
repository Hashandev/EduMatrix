import { useEffect, useState } from "react";
import api, { errorMessage } from "../../api";
import StatusPill from "../../components/StatusPill";

// Admin: see who joined which class.
// An enrollment becomes ACTIVE when the admin approves the payment (Payments page).
export default function Enrollments() {
  const [enrollments, setEnrollments] = useState([]);
  const [userNames, setUserNames] = useState({}); // { userId: "Kasun Silva" }
  const [tab, setTab] = useState("ALL");
  const [error, setError] = useState("");

  useEffect(() => {
    // GET /api/enrollments and GET /api/users at the same time
    Promise.all([api.get("/enrollments"), api.get("/users")])
      .then(([enrollmentResponse, userResponse]) => {
        setEnrollments(enrollmentResponse.data);
        // Make a dictionary: id -> full name (enrollments only have userId)
        const names = {};
        userResponse.data.forEach((u) => {
          names[u.id] = u.firstName + " " + u.lastName;
        });
        setUserNames(names);
      })
      .catch((err) => setError(errorMessage(err)));
  }, []);

  const shown = enrollments.filter((e) => tab === "ALL" || e.status === tab);

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Enrollments</h1>
          <p>Classes students have joined</p>
        </div>
      </div>

      {error && <div className="alert error">{error}</div>}

      <div className="card">
        <div className="toolbar tabs">
          {["ALL", "ACTIVE", "PENDING"].map((t) => (
            <button key={t} className={tab === t ? "tab active" : "tab"} onClick={() => setTab(t)}>
              {t}
            </button>
          ))}
        </div>

        <table className="table">
          <thead>
            <tr>
              <th>Student</th>
              <th>Class</th>
              <th>Joined</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            {shown.map((e) => (
              <tr key={e.id}>
                <td><b>{userNames[e.userId] || e.userId}</b></td>
                <td>{e.classTitle}</td>
                <td>{e.joinedDate ? new Date(e.joinedDate).toLocaleDateString() : "-"}</td>
                <td><StatusPill status={e.status} /></td>
              </tr>
            ))}
          </tbody>
        </table>
        {shown.length === 0 && <p className="muted" style={{ padding: 12 }}>No enrollments.</p>}
      </div>
    </div>
  );
}
