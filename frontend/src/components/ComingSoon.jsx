import Icon from "./Icon";

// Placeholder for pages another team member is still building
export default function ComingSoon({ title, owner }) {
  return (
    <div>
      <div className="page-head">
        <h1>{title}</h1>
      </div>
      <div className="card empty">
        <Icon name="clock" size={40} />
        <h3>This page is coming soon</h3>
        <p>Built by: {owner}</p>
      </div>
    </div>
  );
}
