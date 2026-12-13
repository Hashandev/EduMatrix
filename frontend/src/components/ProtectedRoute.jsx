import { Navigate } from "react-router-dom";
import { getToken, getUser, homePath } from "../auth";

// Shows the page only if the user is logged in with the right role.
// Not logged in -> /login. Wrong role -> their own home page.
export default function ProtectedRoute({ role, children }) {
  const user = getUser();

  if (!getToken() || !user) {
    return <Navigate to="/login" />;
  }
  if (role && user.role !== role) {
    return <Navigate to={homePath(user)} />;
  }
  return children;
}
