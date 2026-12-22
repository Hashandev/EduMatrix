import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api, { errorMessage, fileUrl } from "../../api";
import StatusPill from "../../components/StatusPill";

// Student: the classes I joined
export default function MyClasses() {
  const [enrollments, setEnrollments] = useState(null); // null = loading
  const [classes, setClasses] = useState({}); // { classId: class }
  const [error, setError] = useState("");

  useEffect(() => {
    Promise.all([api.get("/enrollments/me"), api.get("/classes")])
      .then(([enrollRes, classRes]) => {
        setEnrollments(enrollRes.data);
        const map = {};
        classRes.data.forEach((c) => {
          map[c.id] = c;
        });
        setClasses(map);
      })
      .catch((err) => setError(errorMessage(err)));
  }, []);

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>My Classes</h1>
          <p>Classes you have joined</p>
        </div>
        <Link className="btn light" to="/student/buy-class">Buy a class</Link>
      </div>

      {error && <div className="alert error">{error}</div>}
      {!error && enrollments === null && <p className="muted">Loading...</p>}

      {enrollments && enrollments.length === 0 && (
        <div className="card empty">
          <h3>You have not joined a class yet.</h3>
          <p>Find a class and join it.</p>
          <Link className="btn red-solid" to="/student/buy-class" style={{ marginTop: 14 }}>Buy a class</Link>
        </div>
      )}

      <div className="list-cards">
        {enrollments &&
          enrollments.map((e) => {
            const c = classes[e.classId]; // can be missing if the class is now a draft
            return (
              <div key={e.id} className="card row-card">
                {c && c.imageId ? (
                  <img className="thumb big" src={fileUrl(c.imageId)} alt="" />
                ) : (
                  <div className="thumb big empty-thumb">{c ? c.subject : ""}</div>
                )}
                <div className="content-info">
                  <b>{e.classTitle}</b>
                  <span className="muted">{c ? "Teacher: " + c.teacher : ""}</span>
                  <span><StatusPill status={e.status} /></span>
                </div>
                {e.status === "ACTIVE" ? (
                  <Link className="btn red-solid" to={"/student/classes/" + e.classId}>Open class</Link>
                ) : (
                  <span className="muted">Waiting for payment approval</span>
                )}
              </div>
            );
          })}
      </div>
    </div>
  );
}
