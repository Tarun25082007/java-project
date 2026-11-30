import { BrowserRouter, Link, Navigate, Route, Routes } from 'react-router-dom';
import { Toaster } from 'sonner';
import AppLayout from './components/AppLayout';
import ErrorBoundary from './components/ErrorBoundary';
import ProtectedRoute from './components/ProtectedRoute';
import { EmptyState } from './components/StatusState';
import { AuthProvider, ROLES } from './context/AuthContext';
import CodingWorkspace from './pages/CodingWorkspace';
import InstructorDashboard from './pages/InstructorDashboard';
import Leaderboard from './pages/Leaderboard';
import Login from './pages/Login';
import PlagiarismDashboard from './pages/PlagiarismDashboard';
import ProblemEditor from './pages/ProblemEditor';
import Problems from './pages/Problems';
import Register from './pages/Register';
import Submissions from './pages/Submissions';

function NotFoundPage() {
  return (
    <div className="mx-auto max-w-2xl py-10">
      <EmptyState
        title="Page not found"
        description="The route you requested does not exist in CodeJudge."
        action={
          <Link
            to="/problems"
            className="inline-flex items-center rounded-lg bg-accent px-4 py-2 text-xs font-medium text-white transition-colors hover:bg-accent-hover"
          >
            Go to Problems
          </Link>
        }
      />
    </div>
  );
}

export default function App() {
  return (
    <ErrorBoundary>
      <AuthProvider>
        <Toaster theme="dark" position="bottom-right" richColors />
        <BrowserRouter>
          <Routes>
            <Route path="/login" element={<Login />} />
            <Route path="/register" element={<Register />} />
            <Route element={<AppLayout />}>
              <Route index element={<Navigate to="/problems" replace />} />
              <Route path="/problems" element={<Problems />} />
              <Route path="/leaderboard" element={<Leaderboard />} />
              <Route path="/workspace" element={<Navigate to="/problems" replace />} />
              <Route path="/workspace/:id" element={<CodingWorkspace />} />
              <Route
                path="/submissions"
                element={
                  <ProtectedRoute>
                    <Submissions />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/instructor"
                element={
                  <ProtectedRoute requiredRole={ROLES.INSTRUCTOR}>
                    <InstructorDashboard />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/instructor/problems/new"
                element={
                  <ProtectedRoute requiredRole={ROLES.INSTRUCTOR}>
                    <ProblemEditor />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/instructor/problems/:id/edit"
                element={
                  <ProtectedRoute requiredRole={ROLES.INSTRUCTOR}>
                    <ProblemEditor />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/instructor/plagiarism"
                element={
                  <ProtectedRoute requiredRole={ROLES.INSTRUCTOR}>
                    <PlagiarismDashboard />
                  </ProtectedRoute>
                }
              />
              <Route path="*" element={<NotFoundPage />} />
            </Route>
          </Routes>
        </BrowserRouter>
      </AuthProvider>
    </ErrorBoundary>
  );
}
