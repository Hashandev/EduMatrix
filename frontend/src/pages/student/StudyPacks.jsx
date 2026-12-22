import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api, { errorMessage } from "../../api";
import ShopCard from "../../components/ShopCard";

// Student: every study pack, with a button that fits the student's state
export default function StudyPacks() {
  const [packs, setPacks] = useState(null); // null = loading
  const [classNames, setClassNames] = useState({}); // { classId: "title" }
  const [payments, setPayments] = useState([]);
  const [error, setError] = useState("");

  useEffect(() => {
    Promise.all([api.get("/study-packs"), api.get("/classes"), api.get("/payments/me?size=100")])
      .then(([packRes, classRes, payRes]) => {
        setPacks(packRes.data);
        const names = {};
        classRes.data.forEach((c) => {
          names[c.id] = c.title;
        });
        setClassNames(names);
        setPayments(payRes.data);
      })
      .catch((err) => setError(errorMessage(err)));
  }, []);

  // The newest payment the student made for this pack (or undefined)
  function paymentFor(pack) {
    return payments.find((p) => p.itemType === "STUDY_PACK" && p.itemId === pack.id && p.status !== "REJECTED");
  }

  function button(pack) {
    const payment = paymentFor(pack);
    if (payment && payment.status === "APPROVED") {
      return <Link className="btn light wide" to="/student/deliveries">Bought · Track delivery</Link>;
    }
    if (payment && payment.status === "PENDING") {
      return <button className="btn light wide" disabled>Payment pending</button>;
    }
    return <Link className="btn red-solid wide" to={"/student/checkout?type=STUDY_PACK&id=" + pack.id}>Buy Now</Link>;
  }

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Study Packs</h1>
          <p>Printed notes and papers, delivered to your home.</p>
        </div>
        <Link className="btn light" to="/student/buy-class">Browse Classes</Link>
      </div>

      {error && <div className="alert error">{error}</div>}
      {!error && packs === null && <p className="muted">Loading...</p>}
      {packs && packs.length === 0 && (
        <div className="card empty"><h3>No study packs yet</h3><p>New study packs will show here.</p></div>
      )}

      <div className="shop-grid">
        {packs &&
          packs.map((pack) => (
            <ShopCard
              key={pack.id}
              imageId={pack.imageId}
              fallback="Study Pack"
              title={pack.title}
              price={pack.price}
              text={pack.description || "Details will be shared soon."}
            >
              {button(pack)}
              <span className="muted small-line">Class: {classNames[pack.classId] || "-"}</span>
            </ShopCard>
          ))}
      </div>
    </div>
  );
}
