import { lazy, Suspense } from 'react';
import { BrowserRouter, Link, Navigate, Route, Routes, useParams } from 'react-router-dom';
import { Toaster } from 'sonner';
import AppLayout from './components/AppLayout';
import ErrorBoundary from './components/ErrorBoundary';
import ProtectedRoute from './components/ProtectedRoute';
import { EmptyState, LoadingSkeleton } from './components/StatusState';
import { AuthProvider } from './context/AuthContext';
import { ROLES } from './context/authContextStore';

const CodingWorkspace = lazy(() => import('./pages/CodingWorkspace'));
const InstructorDashboard = lazy(() => import('./pages/InstructorDashboard'));
const LabDetail = lazy(() => import('./pages/LabDetail'));
const LabEditor = lazy(() => import('./pages/LabEditor'));
const Labs = lazy(() => import('./pages/Labs'));
const Leaderboard = lazy(() => import('./pages/Leaderboard'));
const Login = lazy(() => import('./pages/Login'));
const PlagiarismDashboard = lazy(() => import('./pages/PlagiarismDashboard'));
const ProblemEditor = lazy(() => import('./pages/ProblemEditor'));
const Problems = lazy(() => import('./pages/Problems'));
const Register = lazy(() => import('./pages/Register'));
const Submissions = lazy(() => import('./pages/Submissions'));

function ProblemEditorRoute() {
  const { id } = useParams();
  return <ProblemEditor key={id || 'new'} />;
}

function LabEditorRoute() {
  const { id } = useParams();
  return <LabEditor key={id || 'new'} />;
}

function PageFallback() {
  return (
    <div className="mx-auto max-w-5xl py-6">
      <LoadingSkeleton rows={6} label="Loading page" />
    </div>
  );
}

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
          <Suspense fallback={<PageFallback />}>
            <Routes>
              <Route path="/login" element={<Login />} />
              <Route path="/register" element={<Register />} />
              <Route element={<AppLayout />}>
                <Route index element={<Navigate to="/problems" replace />} />
                <Route path="/problems" element={<Problems />} />
                <Route
                  path="/labs"
                  element={
                    <ProtectedRoute>
                      <Labs />
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/labs/:id"
                  element={
                    <ProtectedRoute>
                      <LabDetail />
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/instructor/labs/new"
                  element={
                    <ProtectedRoute requiredRole={ROLES.INSTRUCTOR}>
                      <LabEditorRoute />
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/instructor/labs/:id/edit"
                  element={
                    <ProtectedRoute requiredRole={ROLES.INSTRUCTOR}>
                      <LabEditorRoute />
                    </ProtectedRoute>
                  }
                />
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
                      <ProblemEditorRoute />
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/instructor/problems/:id/edit"
                  element={
                    <ProtectedRoute requiredRole={ROLES.INSTRUCTOR}>
                      <ProblemEditorRoute />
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
          </Suspense>
        </BrowserRouter>
      </AuthProvider>
    </ErrorBoundary>
  );
}
