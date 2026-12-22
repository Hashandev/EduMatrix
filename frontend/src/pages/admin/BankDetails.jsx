import { useEffect, useState } from "react";
import api, { errorMessage } from "../../api";
import Icon from "../../components/Icon";

const EMPTY = { bankName: "", branch: "", accountName: "", accountNumber: "" };

// Admin: the bank account students pay into (one account)
export default function AdminBankDetails() {
  const [form, setForm] = useState(EMPTY);
  const [saved, setSaved] = useState(null); // what students see now (null = not added yet)
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  useEffect(() => {
    // GET /api/bank-details -> 404 the first time (nothing saved yet)
    api
      .get("/bank-details")
      .then((r) => {
        setForm(r.data);
        setSaved(r.data);
      })
      .catch(() => setSaved(null));
  }, []);

  function handleChange(e) {
    setForm({ ...form, [e.target.name]: e.target.value });
  }

  // PUT /api/bank-details -> add or change (there is only one)
  async function handleSave(e) {
    e.preventDefault();
    setError("");
    setSuccess("");
    try {
      const r = await api.put("/bank-details", form);
      setSaved(r.data);
      setSuccess("Bank details saved. Students see them on the Bank Details and checkout pages.");
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Bank Details</h1>
          <p>The account students transfer money into</p>
        </div>
      </div>

      {error && <div className="alert error">{error}</div>}
      {success && <div className="alert success">{success}</div>}

      <div className="profile-grid">
        {/* Left: what students see now */}
        <div className="card">
          <h3 style={{ marginBottom: 12 }}>Students see</h3>
          {saved ? (
            <div className="bank-rows">
              <div><span>Bank</span><b>{saved.bankName}</b></div>
              <div><span>Branch</span><b>{saved.branch}</b></div>
              <div><span>Account holder</span><b>{saved.accountName}</b></div>
              <div><span>Account number</span><b>{saved.accountNumber}</b></div>
            </div>
          ) : (
            <p className="muted">Nothing yet. Fill the form and save.</p>
          )}
        </div>

        {/* Right: the form */}
        <form className="card form" onSubmit={handleSave}>
          <div className="form-row">
            <div className="field">
              <label>Bank name</label>
              <input name="bankName" value={form.bankName} onChange={handleChange} placeholder="Bank of Ceylon (BOC)" required />
            </div>
            <div className="field">
              <label>Branch</label>
              <input name="branch" value={form.branch} onChange={handleChange} placeholder="Kandy" required />
            </div>
          </div>
          <div className="field">
            <label>Account holder name</label>
            <input name="accountName" value={form.accountName} onChange={handleChange} required />
          </div>
          <div className="field">
            <label>Account number</label>
            <input name="accountNumber" value={form.accountNumber} onChange={handleChange} required />
          </div>
          <div className="form-buttons">
            <button className="btn">
              <Icon name="bank" size={16} /> Save
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
