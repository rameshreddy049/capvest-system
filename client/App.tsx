import { Routes, Route, Navigate } from "react-router-dom";
import { ProtectedRoute } from "./components/auth/ProtectedRoute";
import { MainLayout } from "./components/layout/MainLayout";
import { ERole } from "../shared/types";

// Pages
import Login from "./pages/Login";
import Register from "./pages/Register";
import Unauthorized from "./pages/Unauthorized";
import Dashboard from "./pages/Dashboard";
import InvestorMaster from "./pages/masters/InvestorMaster";
import NotFound from "./pages/NotFound";

function App() {
  return (
    <Routes>
      {/* Public Routes */}
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route path="/unauthorized" element={<Unauthorized />} />

      {/* Protected Routes */}
      <Route
        element={
          <ProtectedRoute>
            <MainLayout />
          </ProtectedRoute>
        }
      >
        <Route path="/" element={<Navigate to="/dashboard" replace />} />
        <Route path="/dashboard" element={<Dashboard />} />
        <Route
          path="/masters/investors"
          element={
            <ProtectedRoute requiredRoles={[ERole.ROLE_SYS_ADMIN, ERole.ROLE_MAKER]}>
              <InvestorMaster />
            </ProtectedRoute>
          }
        />

        {/* Reports - Accessible to all authenticated users */}
        <Route
          path="/reports"
          element={
            <div className="text-center py-12">
              <h2 className="text-2xl font-bold text-capvest-blue mb-4">Reports & Analytics</h2>
              <p className="text-capvest-gray">Coming soon...</p>
            </div>
          }
        />
        
        {/* Admin section - Only accessible to SYS_ADMIN */}
        <Route
          path="/admin"
          element={
            <ProtectedRoute requiredRoles={[ERole.ROLE_SYS_ADMIN]}>
              <div className="text-center py-12">
                <h2 className="text-2xl font-bold text-capvest-blue mb-4">Admin Dashboard</h2>
                <p className="text-capvest-gray">System administration and configuration</p>
              </div>
            </ProtectedRoute>
          }
        />
      </Route>

      {/* 404 Route */}
      <Route path="*" element={<NotFound />} />
    </Routes>
  );
}

export default App;
