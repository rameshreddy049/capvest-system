import React from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '@/hooks/useAuth';
import { Loader2 } from 'lucide-react';
import { ERole } from '@/shared/types';

interface ProtectedRouteProps {
  children: React.ReactNode;
  /**
   * If true, the route requires authentication
   * @default true
   */
  requireAuth?: boolean;
  /**
   * Required roles to access the route
   * If empty, any authenticated user can access
   */
  requiredRoles?: ERole[];
  /**
   * Element to show when user is not authorized
   * @default <Navigate to="/unauthorized" replace />
   */
  unauthorizedElement?: React.ReactNode;
  /**
   * Element to show while checking authentication
   * @default A loading spinner
   */
  loadingElement?: React.ReactNode;
}

/**
 * A component that protects routes based on authentication and authorization
 * @example
 * // Protect a route that requires authentication
 * <Route
 *   path="/dashboard"
 *   element={
 *     <ProtectedRoute>
 *       <Dashboard />
 *     </ProtectedRoute>
 *   }
 * />
 * 
 * // Protect a route that requires specific roles
 * <Route
 *   path="/admin"
 *   element={
 *     <ProtectedRoute requiredRoles={[ERole.ROLE_SYS_ADMIN]}>
 *       <AdminDashboard />
 *     </ProtectedRoute>
 *   }
 * />
 * 
 * // Public route that redirects to dashboard if user is authenticated
 * <Route
 *   path="/login"
 *   element={
 *     <ProtectedRoute requireAuth={false}>
 *       <Login />
 *     </ProtectedRoute>
 *   }
 * />
 */
export const ProtectedRoute: React.FC<ProtectedRouteProps> = ({
  children,
  requireAuth = true,
  requiredRoles = [],
  unauthorizedElement = <Navigate to="/unauthorized" replace />,
  loadingElement = (
    <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-capvest-blue-light to-white">
      <div className="flex items-center gap-2">
        <Loader2 className="h-6 w-6 animate-spin text-capvest-blue" />
        <span className="text-capvest-gray">Loading...</span>
      </div>
    </div>
  ),
}) => {
  const { isAuthenticated, isLoading, user } = useAuth();
  const location = useLocation();

  // Show loading state
  if (isLoading) {
    return <>{loadingElement}</>;
  }

  // Handle unauthenticated access
  if (requireAuth && !isAuthenticated) {
    // Redirect to login page with return url
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  // Handle authenticated users trying to access public routes
  if (!requireAuth && isAuthenticated) {
    return <Navigate to="/dashboard" replace />;
  }

  // Check if user has required roles
  if (isAuthenticated && requiredRoles.length > 0) {
    const userRoles = user?.roles || [];
    const hasRequiredRole = requiredRoles.some(role => 
      userRoles.includes(role)
    );

    if (!hasRequiredRole) {
      return <>{unauthorizedElement}</>;
    }
  }

  return <>{children}</>;
};
