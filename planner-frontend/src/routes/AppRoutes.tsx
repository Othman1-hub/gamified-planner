import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import AuthLayout from "../pages/auth/AuthLayout";
import SignInPage from "../pages/auth/SignInPage";
import RegisterPage from "../pages/auth/RegisterPage";
import DashboardPage from "../pages/dashboard/DashboardPage";
import ProtectedRoute from "./ProtectedRoute";
import { useAuth } from "../hooks/useAuth";

const AppRoutes = () => {
  const { status } = useAuth();

  return (
    <BrowserRouter>
      <Routes>
        <Route path="/auth" element={<AuthLayout />}>
          <Route index element={<Navigate to="sign-in" replace />} />
          <Route path="sign-in" element={<SignInPage />} />
          <Route path="register" element={<RegisterPage />} />
        </Route>
        <Route element={<ProtectedRoute />}>
          <Route path="/" element={<DashboardPage />} />
        </Route>
        <Route
          path="*"
          element={
            <Navigate to={status === "authenticated" ? "/" : "/auth/sign-in"} replace />
          }
        />
      </Routes>
    </BrowserRouter>
  );
};

export default AppRoutes;
