import { useState } from "react";
import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { getUser, logout } from "../auth";
import Icon from "../components/Icon";

// Sidebar menu of the admin panel, in groups (like the Yasith LMS admin)
const GROUPS = [
  {
    title: "MAIN",
    items: [{ to: "/admin", label: "Dashboard", icon: "home" }],
  },
  {
    title: "PEOPLE",
    items: [
      { to: "/admin/students", label: "Students", icon: "users" },
      { to: "/admin/enrollments", label: "Enrollments", icon: "book" },
      { to: "/admin/results", label: "Results", icon: "chart" },
    ],
  },
  {
    title: "CATALOG",
    items: [
      { to: "/admin/classes", label: "Classes", icon: "layers" },
      { to: "/admin/study-packs", label: "Study Packs", icon: "file" },
      { to: "/admin/announcements", label: "Announcements", icon: "megaphone" },
    ],
  },
  {
    title: "SALES",
    items: [
      { to: "/admin/payments", label: "Payments", icon: "card" },
      { to: "/admin/deliveries", label: "Deliveries", icon: "truck" },
      { to: "/admin/bank-details", label: "Bank Details", icon: "bank" },
      { to: "/admin/help", label: "Help Tickets", icon: "help" },
    ],
  },
];

export default function AdminLayout() {
  const user = getUser();
  const navigate = useNavigate();
  const [menuOpen, setMenuOpen] = useState(true);

  function handleLogout() {
    logout();
    navigate("/login");
  }

  return (
    <div className="shell">
      <aside className={menuOpen ? "side admin-side" : "side admin-side closed"}>
        <div className="brand">
          <span className="logo">E</span>
          <b>EduMatrix</b>
          <small>Admin</small>
        </div>

        <nav>
          {GROUPS.map((group) => (
            <div key={group.title}>
              <p className="group-title">{group.title}</p>
              {group.items.map((item) => (
                <NavLink key={item.to} to={item.to} end={item.to === "/admin"} className="nav-item">
                  <Icon name={item.icon} />
                  <span>{item.label}</span>
                </NavLink>
              ))}
            </div>
          ))}
        </nav>
      </aside>

      <div className="main">
        <header className="top">
          <button className="icon-btn" onClick={() => setMenuOpen(!menuOpen)}>
            <Icon name="menu" size={24} />
          </button>
          <div className="top-search">
            <Icon name="search" size={18} />
            <input placeholder="Search..." />
          </div>
          <div className="top-actions">
            <button className="icon-btn" title="Notifications">
              <Icon name="bell" />
            </button>
            <div className="avatar">{user.firstName.charAt(0)}</div>
            <div className="who">
              <b>{user.firstName} {user.lastName}</b>
              <small>Admin</small>
            </div>
            <button className="icon-btn" title="Logout" onClick={handleLogout}>
              <Icon name="logout" />
            </button>
          </div>
        </header>

        <main className="content">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
