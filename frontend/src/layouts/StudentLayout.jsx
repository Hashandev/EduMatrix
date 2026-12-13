import { useState } from "react";
import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { getUser, logout } from "../auth";
import Icon from "../components/Icon";

// Sidebar menu of the student panel (tidas.lk style)
const MENU = [
  { to: "/student", label: "Dashboard", icon: "home" },
  { to: "/student/my-classes", label: "My Classes", icon: "book" },
  { to: "/student/performance", label: "My Performance", icon: "chart" },
  { to: "/student/buy-class", label: "Buy Class", icon: "cart" },
  { to: "/student/study-packs", label: "Study Packs", icon: "layers" },
  { to: "/student/payments", label: "Payment History", icon: "clock" },
  { to: "/student/deliveries", label: "Tracking and Delivery", icon: "truck" },
  { to: "/student/help", label: "Help", icon: "help" },
  { to: "/student/bank-details", label: "Bank Details", icon: "bank" },
  { to: "/student/profile", label: "My Profile", icon: "user" },
];

// "Good Morning" / "Good Afternoon" / "Good Evening" from the clock
function greeting() {
  const hour = new Date().getHours();
  if (hour < 12) return "Good Morning";
  if (hour < 17) return "Good Afternoon";
  return "Good Evening";
}

export default function StudentLayout() {
  const user = getUser();
  const navigate = useNavigate();
  const [menuOpen, setMenuOpen] = useState(true); // sidebar open or closed

  function handleLogout() {
    logout();
    navigate("/login");
  }

  return (
    <div className="shell">
      <aside className={menuOpen ? "side" : "side closed"}>
        <div className="brand">
          <span className="logo">E</span>
          <b>EduMatrix</b>
        </div>

        <nav>
          {MENU.map((item) => (
            // "end" = Dashboard is active only on /student, not on /student/...
            <NavLink key={item.to} to={item.to} end={item.to === "/student"} className="nav-item">
              <Icon name={item.icon} />
              <span>{item.label}</span>
            </NavLink>
          ))}
          <NavLink to="/student/ai" className="nav-item ai">
            <Icon name="sparkle" />
            <span>AI PDF Q&amp;A</span>
            <em className="new">NEW</em>
          </NavLink>
        </nav>
      </aside>

      <div className="main">
        <header className="top student-top">
          <button className="icon-btn" onClick={() => setMenuOpen(!menuOpen)}>
            <Icon name="menu" size={24} />
          </button>
          <div className="hello">
            <Icon name="sun" size={26} />
            {greeting()} {user.firstName} !
          </div>
          <div className="top-actions">
            <button className="sq-btn yellow" title="My Student ID" onClick={() => navigate("/student/profile")}>
              <Icon name="card" />
            </button>
            <button className="sq-btn red" title="Logout" onClick={handleLogout}>
              <Icon name="logout" />
            </button>
          </div>
        </header>

        {/* The page for the current URL is shown here */}
        <main className="content">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
