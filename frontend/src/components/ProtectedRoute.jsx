import { Navigate } from "react-router-dom";
import { getStoredAuth } from "../services/auth";

export default function ProtectedRoute({ children }) {
  const auth = getStoredAuth();

  if (!auth?.token || auth?.role !== "ADMIN") {
    return <Navigate to="/login" replace />;
  }

  return children;
}
