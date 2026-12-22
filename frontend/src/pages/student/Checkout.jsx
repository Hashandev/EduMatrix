import { useEffect, useState } from "react";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import api, { errorMessage, fileUrl, uploadFile } from "../../api";
import { saveUser } from "../../auth";
import Icon from "../../components/Icon";
import { money } from "../../money";

// Student: buy a class or a study pack in 2 steps (Details -> Payment)
// URL: /student/checkout?type=CLASS&id=...  or  ?type=STUDY_PACK&id=...
export default function Checkout() {
  const [params] = useSearchParams();
  const type = params.get("type"); // "CLASS" or "STUDY_PACK"
  const id = params.get("id");
  const navigate = useNavigate();

  const [step, setStep] = useState(1);          // 1 = Details, 2 = Payment, 3 = Done
  const [item, setItem] = useState(null);       // { title, price }
  const [form, setForm] = useState(null);       // my profile details
  const [bank, setBank] = useState(null);       // bank account details
  const [method, setMethod] = useState("CARD"); // "CARD" or "BANK"
  const [slip, setSlip] = useState(null);       // { id, fileName } after upload
  const [uploading, setUploading] = useState(false);
  const [paying, setPaying] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    // The thing we are buying: a class or a study pack
    const url = type === "CLASS" ? "/classes/" + id : "/study-packs/" + id;
    api
      .get(url)
      .then((r) => {
        const price = type === "CLASS" ? r.data.monthlyFee : r.data.price;
        setItem({ title: r.data.title, price: price });
      })
      .catch((err) => setError(errorMessage(err)));

    api.get("/users/me").then((r) => setForm(r.data));

    // Bank details may not be added yet -> just leave them empty
    api
      .get("/bank-details")
      .then((r) => setBank(r.data))
      .catch(() => setBank(null));
  }, [type, id]);

  function handleChange(e) {
    setForm({ ...form, [e.target.name]: e.target.value });
  }

  // Step 1 -> save my details to my profile, then go to step 2
  async function handleDetails(e) {
    e.preventDefault();
    setError("");
    try {
      const response = await api.put("/users/me", form); // PUT /api/users/me
      saveUser(response.data);
      setStep(2);
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  // Bank transfer: upload the slip first and keep its id
  async function handleSlip(e) {
    const file = e.target.files[0];
    if (!file) return;
    setError("");
    setUploading(true);
    try {
      const saved = await uploadFile(file); // POST /api/files
      setSlip(saved);
    } catch (err) {
      setError(errorMessage(err));
    }
    setUploading(false);
  }

  // Step 2 -> make the payment
  async function handlePay() {
    setError("");
    setPaying(true);
    try {
      // A class: join it first (PENDING). 409 = already joined, that is fine.
      if (type === "CLASS") {
        try {
          await api.post("/enrollments", { classId: id });
        } catch (err) {
          if (!err.response || err.response.status !== 409) throw err;
        }
      }

      // POST /api/payments -> CARD is approved at once, BANK waits for the admin
      await api.post("/payments", {
        itemType: type,
        itemId: id,
        method: method,
        slipUrl: method === "BANK" ? fileUrl(slip.id) : null,
      });
      setStep(3);
    } catch (err) {
      setError(errorMessage(err));
    }
    setPaying(false);
  }

  // ---------- Step 3: done ----------
  if (step === 3) {
    const isCard = method === "CARD";
    return (
      <div className="card done-box">
        <span className={isCard ? "done-icon ok" : "done-icon wait"}>
          <Icon name={isCard ? "check" : "clock"} size={44} />
        </span>
        <h2>{isCard ? "Payment successful" : "Slip uploaded"}</h2>
        <p className="muted">
          {isCard && type === "CLASS" && "Your class is open now."}
          {isCard && type === "STUDY_PACK" && "We will pack your study pack and send it to your address."}
          {!isCard && "We will check your slip soon. You can see the status in Payment History."}
        </p>
        <div className="head-buttons center">
          {isCard && type === "CLASS" && <Link className="btn red-solid" to={"/student/classes/" + id}>Open class</Link>}
          {isCard && type === "STUDY_PACK" && <Link className="btn red-solid" to="/student/deliveries">Track delivery</Link>}
          {!isCard && type === "CLASS" && <Link className="btn red-solid" to="/student/my-classes">Go to My Classes</Link>}
          {!isCard && <Link className="btn light" to="/student/payments">Go to Payment History</Link>}
        </div>
      </div>
    );
  }

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Checkout</h1>
          <p>Check your details and complete your order.</p>
        </div>
      </div>

      {/* Step bar */}
      <div className="steps">
        <div className={step === 1 ? "step active" : "step"}><span>1</span> Details</div>
        <div className={step === 2 ? "step active" : "step"}><span>2</span> Payment</div>
      </div>

      {error && <div className="alert error">{error}</div>}

      <div className="checkout-grid">
        {/* Left side: the step */}
        <div>
          {step === 1 && form && (
            <form className="card form" onSubmit={handleDetails}>
              <div>
                <h3>Your details</h3>
                <p className="muted">Changes you make here are also saved to your profile.</p>
              </div>
              <div className="form-row">
                <div className="field">
                  <label>First name *</label>
                  <input name="firstName" value={form.firstName} onChange={handleChange} required />
                </div>
                <div className="field">
                  <label>Last name *</label>
                  <input name="lastName" value={form.lastName} onChange={handleChange} required />
                </div>
              </div>
              <div className="form-row">
                <div className="field">
                  <label>Email *</label>
                  <input type="email" name="email" value={form.email} onChange={handleChange} required />
                </div>
                <div className="field">
                  <label>Phone *</label>
                  <input name="phone" value={form.phone || ""} onChange={handleChange} required />
                </div>
              </div>
              <div className="field">
                <label>Address * (for study pack delivery)</label>
                <input name="address" value={form.address || ""} onChange={handleChange} required />
              </div>
              <div className="form-buttons spread">
                <button type="button" className="btn light" onClick={() => navigate(-1)}>Back</button>
                <button className="btn red-solid">Continue</button>
              </div>
            </form>
          )}

          {step === 2 && (
            <div className="card form">
              <h3>Payment method</h3>

              <label className={method === "CARD" ? "pay-option active" : "pay-option"}>
                <input type="radio" checked={method === "CARD"} onChange={() => setMethod("CARD")} />
                <div>
                  <b><Icon name="card" size={18} /> Card payment</b>
                  <p className="muted">Pay now with your card. Access opens at once.</p>
                  <p className="demo-note">Demo payment for this project. No real money is taken.</p>
                </div>
              </label>

              <label className={method === "BANK" ? "pay-option active" : "pay-option"}>
                <input type="radio" checked={method === "BANK"} onChange={() => setMethod("BANK")} />
                <div>
                  <b><Icon name="bank" size={18} /> Bank transfer</b>
                  <p className="muted">
                    Transfer the amount to our bank account and upload the slip.
                    Your order opens after the admin checks the slip.
                  </p>
                </div>
              </label>

              {method === "BANK" && (
                <div className="bank-box">
                  {bank ? (
                    <div className="bank-rows">
                      <div><span>Bank</span><b>{bank.bankName}</b></div>
                      <div><span>Branch</span><b>{bank.branch}</b></div>
                      <div><span>Account name</span><b>{bank.accountName}</b></div>
                      <div><span>Account number</span><b>{bank.accountNumber}</b></div>
                    </div>
                  ) : (
                    <p className="muted">Bank details are not added yet. Please contact the admin.</p>
                  )}
                  <label className="upload-box">
                    <Icon name="upload" size={24} />
                    {uploading ? "Uploading..." : slip ? slip.fileName : "Click to upload your slip (image or PDF)"}
                    <input type="file" accept="image/*,application/pdf" onChange={handleSlip} disabled={uploading} />
                  </label>
                </div>
              )}

              <div className="form-buttons spread">
                <button type="button" className="btn light" onClick={() => setStep(1)}>Back</button>
              </div>
            </div>
          )}
        </div>

        {/* Right side: the order */}
        <div className="card order-box">
          <h3>Your order</h3>
          {item ? (
            <>
              <div className="order-line">
                <span>{item.title}</span>
                <b>LKR {money(item.price)}</b>
              </div>
              <div className="order-total">
                <span>Total</span>
                <b>LKR {money(item.price)}</b>
              </div>
            </>
          ) : (
            <p className="muted">Loading...</p>
          )}

          {step === 2 && (
            <>
              <button
                className="btn red-solid wide"
                onClick={handlePay}
                disabled={paying || uploading || (method === "BANK" && !slip)}
              >
                {paying ? "Please wait..." : method === "CARD" ? "Pay now" : "Submit payment"}
              </button>
              {method === "BANK" && !slip && <p className="muted small-line">Upload your slip to continue.</p>}
            </>
          )}
          {step === 1 && <p className="muted small-line">Check your details, then continue to payment.</p>}
        </div>
      </div>
    </div>
  );
}
