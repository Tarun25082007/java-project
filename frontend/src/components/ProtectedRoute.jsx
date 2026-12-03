import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/authContextStore';
import { LoadingSkeleton } from './StatusState';

export default function ProtectedRoute({ children, requiredRole }) {
  const { isAuthenticated, user, loading } = useAuth();
  const location = useLocation();

  if (loading) {
    return (
      <div className="mx-auto max-w-2xl py-12">
        <LoadingSkeleton lines={4} />
      </div>
    );
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  if (requiredRole && user?.role !== requiredRole) {
    return <Navigate to="/problems" replace />;
  }

  return children;
}
