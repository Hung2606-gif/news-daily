import { Navigate } from "react-router-dom";
import { getToken } from "../utils/token";

const ProtectedRoute = ({ children, requireAdmin = false }) => {
  const token = getToken();
  const role = localStorage.getItem("userRole");

  if (!token) {
    return <Navigate to="/login" />;
  }

  if (requireAdmin && role !== "ADMIN") {
    return <Navigate to="/" />;
  }

  return children;
};

export default ProtectedRoute;
