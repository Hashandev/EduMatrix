import { useEffect, useState } from "react";
import api, { errorMessage } from "../../api";
import Icon from "../../components/Icon";

export default function AiPdfQa() {
  const [documents, setDocuments] = useState([]);   // my uploaded PDFs
  const [selected, setSelected] = useState(null);   // the PDF we are asking about
  const [messages, setMessages] = useState([]);     // chat: [{ from: "me"/"bot", text, sources }]
  const [question, setQuestion] = useState("");
  const [uploading, setUploading] = useState(false);
  const [thinking, setThinking] = useState(false);
  const [error, setError] = useState("");

  // GET /api/ai/documents -> list of my PDFs
  function loadDocuments() {
    api
      .get("/ai/documents")
      .then((response) => setDocuments(response.data))
      .catch((err) => setError(errorMessage(err)));
  }

  useEffect(() => {
    loadDocuments();
  }, []);

  function selectDocument(doc) {
    setSelected(doc);
    setMessages([]); // new PDF = new chat
  }

  // POST /api/ai/documents (form-data, field "file")
  async function handleUpload(e) {
    const file = e.target.files[0];
    if (!file) return;
    setError("");
    setUploading(true);
    try {
      const formData = new FormData();
      formData.append("file", file);
      const response = await api.post("/ai/documents", formData);
      loadDocuments();
      selectDocument(response.data);
    } catch (err) {
      setError(errorMessage(err));
    }
    setUploading(false);
    e.target.value = ""; // so the same file can be chosen again
  }

  // DELETE /api/ai/documents/{id}
  async function handleDelete(doc) {
    if (!window.confirm("Delete " + doc.fileName + "?")) return;
    try {
      await api.delete("/ai/documents/" + doc.id);
      if (selected && selected.id === doc.id) setSelected(null);
      loadDocuments();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  // POST /api/ai/ask -> { answer, sources }
  async function handleAsk(e) {
    e.preventDefault();
    if (!question.trim() || !selected) return;

    const myQuestion = question;
    setQuestion("");
    // Show my message at once, then wait for the AI
    setMessages((old) => [...old, { from: "me", text: myQuestion }]);
    setThinking(true);
    try {
      const response = await api.post("/ai/ask", { documentId: selected.id, question: myQuestion });
      setMessages((old) => [
        ...old,
        { from: "bot", text: response.data.answer, sources: response.data.sources },
      ]);
    } catch (err) {
      setMessages((old) => [...old, { from: "bot", text: errorMessage(err) }]);
    }
    setThinking(false);
  }

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>AI PDF Q&amp;A</h1>
          <p>Upload your PDF notes and ask questions. The answer shows which page it came from.</p>
        </div>
      </div>

      {error && <div className="alert error">{error}</div>}

      <div className="ai-grid">
        {/* Left: upload + my PDFs */}
        <div className="card doc-list">
          <label className="upload-box">
            <Icon name="upload" size={26} />
            {uploading ? "Uploading..." : "Click to upload a PDF"}
            <input type="file" accept="application/pdf" onChange={handleUpload} disabled={uploading} />
          </label>

          {documents.length === 0 && <p className="muted">No PDFs yet.</p>}

          {documents.map((doc) => (
            <div
              key={doc.id}
              className={selected && selected.id === doc.id ? "doc active" : "doc"}
              onClick={() => selectDocument(doc)}
            >
              <Icon name="file" />
              <div className="name">
                <b>{doc.fileName}</b>
                <span className="muted">{doc.pageCount} pages</span>
              </div>
              <button
                className="icon-btn"
                title="Delete"
                onClick={(e) => {
                  e.stopPropagation(); // do not also select the PDF
                  handleDelete(doc);
                }}
              >
                <Icon name="trash" size={16} />
              </button>
            </div>
          ))}
        </div>

        {/* Right: chat */}
        <div className="card chat">
          <div className="chat-head">
            <b>{selected ? selected.fileName : "Choose a PDF to start"}</b>
          </div>

          <div className="messages">
            {selected && messages.length === 0 && (
              <p className="muted">Ask anything about this PDF, e.g. "What is Newton's second law?"</p>
            )}
            {messages.map((m, index) => (
              <div key={index} className={"msg " + m.from}>
                {m.text}
                {m.sources && m.sources.length > 0 && (
                  <div className="sources">
                    {m.sources.map((s) => (
                      <span key={s}>{s}</span>
                    ))}
                  </div>
                )}
              </div>
            ))}
            {thinking && <div className="msg bot">Thinking...</div>}
          </div>

          <form className="ask-bar" onSubmit={handleAsk}>
            <input
              placeholder={selected ? "Type your question..." : "Upload or choose a PDF first"}
              value={question}
              onChange={(e) => setQuestion(e.target.value)}
              disabled={!selected || thinking}
            />
            <button className="btn" disabled={!selected || thinking}>
              <Icon name="send" size={16} /> Ask
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}
