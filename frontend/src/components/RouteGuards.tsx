import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { useAuth } from '../useAuth';

export function ProtectedRoute({ roles }: { roles?: string[] }) {
  const { user } = useAuth();
  const location = useLocation();
  if (!user) return <Navigate to="/login" replace state={{ from: location.pathname }} />;
  if (roles && !roles.some((role) => user.roles.includes(role))) {
    return <Navigate to="/403" replace />;
  }
  return <Outlet />;
}
