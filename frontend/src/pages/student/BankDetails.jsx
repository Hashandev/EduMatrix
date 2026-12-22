import { useEffect, useState } from "react";
import api from "../../api";
import Icon from "../../components/Icon";

// Student: the bank account to pay into
export default function BankDetails() {
  const [bank, setBank] = useState(undefined); // undefined = loading, null = not added yet
  const [copied, setCopied] = useState(false);

  useEffect(() => {
    // GET /api/bank-details -> 404 if the admin has not added it yet
    api
      .get("/bank-details")
      .then((r) => setBank(r.data))
      .catch(() => setBank(null));
  }, []);

  // Copy the account number (like pyperclip.copy() in Python)
  async function copyNumber() {
    await navigator.clipboard.writeText(bank.accountNumber);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000); // show "Copied" for 2 seconds
  }

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Bank Details</h1>
          <p>Use this account for bank transfer payments, then upload your slip on the checkout page.</p>
        </div>
      </div>

      {bank === undefined && <p className="muted">Loading...</p>}

      {bank === null && (
        <div className="card empty">
          <Icon name="bank" size={40} />
          <h3>Bank details are not added yet</h3>
          <p>Please ask the admin, or use card payment.</p>
        </div>
      )}

      {bank && (
        <div className="bank-card">
          <div className="bank-logo"><Icon name="bank" size={30} /></div>
          <div className="bank-info">
            <h3>{bank.bankName}</h3>
            <span className="muted">{bank.branch} branch</span>
            <div className="bank-cols">
              <div>
                <small>Account holder</small>
                <b>{bank.accountName}</b>
              </div>
              <div>
                <small>Account number</small>
                <div className="copy-row">
                  <b className="acc-no">{bank.accountNumber}</b>
                  <button className="btn light small" onClick={copyNumber}>
                    {copied ? "Copied ✓" : "Copy"}
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
