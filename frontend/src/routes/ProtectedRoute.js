import { Navigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

// Wraps a page component. If nobody is logged in, redirect to /login instead
// of rendering the page - used for Cart, Checkout, Orders. adminOnly guards
// the Admin Dashboard the same way, checking roles instead of just presence.
export default function ProtectedRoute({ children, adminOnly = false }) {
  const { user, isAdmin } = useAuth();

  if (!user) {
    return <Navigate to="/login" replace />;
  }
  if (adminOnly && !isAdmin) {
    return <Navigate to="/" replace />;
  }
  return children;
}
