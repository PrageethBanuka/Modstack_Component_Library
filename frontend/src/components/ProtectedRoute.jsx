import React from "react";
import { Navigate } from "react-router-dom";

const isAuthenticated = () => {
  // You can enhance this to check token validity/expiration
  return !!localStorage.getItem("jwt");
};

const ProtectedRoute = ({ children }) => {
  if (!isAuthenticated()) {
    return <Navigate to="/login" replace />;
  }
  return children;
};

export default ProtectedRoute;
