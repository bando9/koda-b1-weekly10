import { Navigate, Outlet } from "react-router";
import { useAuth } from "@/contexts/AuthContext";

export function RoleGuard({ allowedRoles = [], children }) {
  const { user, isAuthenticated, isLoading } = useAuth();

  if (isLoading) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-background text-sm text-text-secondary">
        Loading workspace...
      </div>
    );
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  if (allowedRoles.length > 0) {
    const userRoles = (user?.roles || []).map((r) => String(r).toUpperCase());
    const hasAccess = allowedRoles.some((role) =>
      userRoles.includes(String(role).toUpperCase()),
    );

    if (!hasAccess) {
      return <Navigate to="/dashboard" replace />;
    }
  }

  return children ?? <Outlet />;
}
