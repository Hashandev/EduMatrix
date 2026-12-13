// A simple pop-up box. Used for "New class", "Edit student" etc.
// open = show or hide, onClose = what to do when X is clicked
export default function Modal({ open, title, onClose, children }) {
  if (!open) return null;

  return (
    <div className="modal-bg" onClick={onClose}>
      {/* stopPropagation: clicking inside the box should not close it */}
      <div className="modal" onClick={(e) => e.stopPropagation()}>
        <div className="modal-head">
          <h2>{title}</h2>
          <button className="icon-btn" onClick={onClose}>✕</button>
        </div>
        {children}
      </div>
    </div>
  );
}
