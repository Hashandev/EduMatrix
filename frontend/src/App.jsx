import { Routes, Route, Navigate } from "react-router-dom";
import { getUser, homePath } from "./auth";
import ProtectedRoute from "./components/ProtectedRoute";
import ComingSoon from "./components/ComingSoon";
import StudentLayout from "./layouts/StudentLayout";
import AdminLayout from "./layouts/AdminLayout";

// Hashan's pages
import Login from "./pages/Login";
import Register from "./pages/Register";
import MyProfile from "./pages/student/MyProfile";
import AiPdfQa from "./pages/student/AiPdfQa";
import ClassView from "./pages/student/ClassView";
import Students from "./pages/admin/Students";
import Classes from "./pages/admin/Classes";
import ClassTopics from "./pages/admin/ClassTopics";
import TopicContent from "./pages/admin/TopicContent";
import Enrollments from "./pages/admin/Enrollments";
import Results from "./pages/admin/Results";

// All the pages (URLs) of the app.
// Team: replace a <ComingSoon ... /> with your own page when it is ready.
export default function App() {
  const user = getUser();

  return (
    <Routes>
      <Route path="/" element={<Navigate to={user ? homePath(user) : "/login"} />} />
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />

      {/* ---------- Student panel ---------- */}
      <Route
        path="/student"
        element={
          <ProtectedRoute role="STUDENT">
            <StudentLayout />
          </ProtectedRoute>
        }
      >
        <Route index element={<ComingSoon title="Dashboard" owner="Gunasekara" />} />
        <Route path="my-classes" element={<ComingSoon title="My Classes" owner="Dulaj" />} />
        <Route path="performance" element={<ComingSoon title="My Performance" owner="Dulaj" />} />
        <Route path="buy-class" element={<ComingSoon title="Buy Class" owner="Dulaj" />} />
        <Route path="study-packs" element={<ComingSoon title="Study Packs" owner="Dulaj" />} />
        <Route path="payments" element={<ComingSoon title="Payment History" owner="Rajapaksha" />} />
        <Route path="deliveries" element={<ComingSoon title="Tracking and Delivery" owner="Dulaj" />} />
        <Route path="help" element={<ComingSoon title="Help" owner="Rajapaksha" />} />
        <Route path="bank-details" element={<ComingSoon title="Bank Details" owner="Rajapaksha" />} />
        <Route path="profile" element={<MyProfile />} />
        <Route path="ai" element={<AiPdfQa />} />
        <Route path="classes/:classId" element={<ClassView />} />
      </Route>

      {/* ---------- Admin panel ---------- */}
      <Route
        path="/admin"
        element={
          <ProtectedRoute role="ADMIN">
            <AdminLayout />
          </ProtectedRoute>
        }
      >
        <Route index element={<ComingSoon title="Dashboard" owner="Gunasekara" />} />
        <Route path="students" element={<Students />} />
        <Route path="enrollments" element={<Enrollments />} />
        <Route path="results" element={<Results />} />
        <Route path="classes" element={<Classes />} />
        <Route path="classes/:classId" element={<ClassTopics />} />
        <Route path="classes/:classId/topics/:topicId" element={<TopicContent />} />
        <Route path="study-packs" element={<ComingSoon title="Study Packs" owner="Dulaj" />} />
        <Route path="announcements" element={<ComingSoon title="Announcements" owner="Gunasekara" />} />
        <Route path="payments" element={<ComingSoon title="Payments" owner="Rajapaksha" />} />
        <Route path="deliveries" element={<ComingSoon title="Deliveries" owner="Dulaj" />} />
        <Route path="bank-details" element={<ComingSoon title="Bank Details" owner="Rajapaksha" />} />
        <Route path="help" element={<ComingSoon title="Help Tickets" owner="Rajapaksha" />} />
      </Route>

      {/* Any unknown URL -> go home */}
      <Route path="*" element={<Navigate to="/" />} />
    </Routes>
  );
}
