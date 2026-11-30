import { BrowserRouter, Link, Navigate, Route, Routes } from 'react-router-dom';
import AppLayout from './components/AppLayout';
import { EmptyState } from './components/StatusState';
import { RoleProvider } from './context/RoleContext';
import CodingWorkspace from './pages/CodingWorkspace';
import InstructorDashboard from './pages/InstructorDashboard';
import PlagiarismDashboard from './pages/PlagiarismDashboard';
import Problems from './pages/Problems';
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
    <RoleProvider>
      <BrowserRouter>
        <Routes>
          <Route element={<AppLayout />}>
            <Route index element={<Navigate to="/problems" replace />} />
            <Route path="/problems" element={<Problems />} />
            <Route path="/workspace" element={<Navigate to="/workspace/1" replace />} />
            <Route path="/workspace/:id" element={<CodingWorkspace />} />
            <Route path="/submissions" element={<Submissions />} />
            <Route path="/instructor" element={<InstructorDashboard />} />
            <Route path="/instructor/plagiarism" element={<PlagiarismDashboard />} />
            <Route path="*" element={<NotFoundPage />} />
          </Route>
        </Routes>
      </BrowserRouter>
    </RoleProvider>
  );
}
