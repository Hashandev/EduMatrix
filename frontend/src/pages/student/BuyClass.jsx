import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api, { errorMessage } from "../../api";
import ShopCard from "../../components/ShopCard";

// Student: every PUBLISHED class, with a button that fits the student's state
export default function BuyClass() {
  const [classes, setClasses] = useState(null); // null = loading
  const [enrollments, setEnrollments] = useState([]);
  const [payments, setPayments] = useState([]);
  const [error, setError] = useState("");

  useEffect(() => {
    // Three calls at the same time
    Promise.all([api.get("/classes"), api.get("/enrollments/me"), api.get("/payments/me?size=100")])
      .then(([classRes, enrollRes, payRes]) => {
        setClasses(classRes.data);
        setEnrollments(enrollRes.data);
        setPayments(payRes.data);
      })
      .catch((err) => setError(errorMessage(err)));
  }, []);

  // The button for one class
  function button(c) {
    const enrollment = enrollments.find((e) => e.classId === c.id);
    if (enrollment && enrollment.status === "ACTIVE") {
      return <Link className="btn red-solid wide" to={"/student/classes/" + c.id}>Open class</Link>;
    }
    const pending = payments.find((p) => p.itemType === "CLASS" && p.itemId === c.id && p.status === "PENDING");
    if (pending) {
      return <button className="btn light wide" disabled>Payment pending</button>;
    }
    return <Link className="btn red-solid wide" to={"/student/checkout?type=CLASS&id=" + c.id}>Buy Now</Link>;
  }

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Buy Classes</h1>
          <p>Browse published classes and join one.</p>
        </div>
        <Link className="btn light" to="/student/study-packs">Browse Study Packs</Link>
      </div>

      {error && <div className="alert error">{error}</div>}
      {!error && classes === null && <p className="muted">Loading...</p>}
      {classes && classes.length === 0 && (
        <div className="card empty"><h3>No classes yet</h3><p>New classes will show here.</p></div>
      )}

      <div className="shop-grid">
        {classes &&
          classes.map((c) => (
            <ShopCard
              key={c.id}
              imageId={c.imageId}
              fallback={c.subject}
              title={c.title}
              price={c.monthlyFee}
              text={c.description || "Class details will be shared soon."}
            >
              {button(c)}
              <span className="muted small-line">Teacher: {c.teacher}</span>
            </ShopCard>
          ))}
      </div>
    </div>
  );
}
