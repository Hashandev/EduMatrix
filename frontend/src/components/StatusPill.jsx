// Small coloured label, e.g. ACTIVE (green), PENDING (yellow)
const COLORS = {
  ACTIVE: "green",
  APPROVED: "green",
  DELIVERED: "green",
  RESOLVED: "green",
  PUBLISHED: "green",
  PENDING: "yellow",
  DRAFT: "gray",
  OPEN: "yellow",
  ON_THE_WAY: "blue",
  PACKED: "purple",
  SENT: "blue",
  ADMIN: "purple",
  STUDENT: "blue",
  REJECTED: "red",
};

export default function StatusPill({ status }) {
  const color = COLORS[status] || "gray";
  return <span className={"pill " + color}>{status}</span>;
}
