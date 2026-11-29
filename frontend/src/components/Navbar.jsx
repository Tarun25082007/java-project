import { GraduationCap, Menu, ShieldCheck, User } from 'lucide-react';
import { useLocation, useNavigate } from 'react-router-dom';
import { ROLES, useRole } from '../context/roleUtils';

function getPageTitle(pathname) {
  if (pathname.startsWith('/workspace')) return 'Coding Workspace';
  if (pathname.startsWith('/submissions')) return 'Submissions';
  if (pathname.startsWith('/instructor/plagiarism')) return 'Plagiarism Detection';
  if (pathname.startsWith('/instructor')) return 'Instructor Dashboard';
  if (pathname.startsWith('/problems')) return 'Problems';
  return 'CodeJudge';
}

export default function Navbar({ onOpenMenu }) {
  const { role, setRole, studentName } = useRole();
  const location = useLocation();
  const navigate = useNavigate();

  const handleRoleSwitch = (nextRole) => {
    if (nextRole === role) return;
    setRole(nextRole);
    navigate(nextRole === ROLES.INSTRUCTOR ? '/instructor' : '/problems');
  };

  return (
    <header className="sticky top-0 z-30 flex h-14 shrink-0 items-center justify-between gap-3 border-b border-border-subtle bg-surface/95 px-4 backdrop-blur-sm sm:px-6">
      <div className="flex min-w-0 items-center gap-3">
        <button
          type="button"
          onClick={onOpenMenu}
          aria-label="Open navigation menu"
          className="inline-flex h-9 w-9 items-center justify-center rounded-lg border border-border-subtle bg-card text-text-secondary transition-colors hover:bg-card-hover hover:text-text-primary lg:hidden"
        >
          <Menu className="h-4 w-4" aria-hidden="true" />
        </button>

        <div className="min-w-0">
          <h1 className="truncate text-sm font-semibold text-text-primary sm:text-base">
            {getPageTitle(location.pathname)}
          </h1>
        </div>
      </div>

      <div className="flex items-center gap-3">
        {role === ROLES.STUDENT ? (
          <div className="hidden items-center gap-1.5 rounded-lg border border-border-subtle bg-card px-2.5 py-1 text-xs text-text-secondary sm:flex">
            <User className="h-3.5 w-3.5 text-accent" aria-hidden="true" />
            <span>{studentName}</span>
          </div>
        ) : null}

        <div
          className="flex items-center gap-1 rounded-lg border border-border-subtle bg-canvas p-1"
          role="group"
          aria-label="Development role switcher (no authentication)"
          title="Development-only switch between Student and Instructor interfaces"
        >
          <span className="hidden px-2 text-[10px] font-semibold uppercase tracking-wider text-warning md:inline">
            Dev View
          </span>

          <button
            type="button"
            onClick={() => handleRoleSwitch(ROLES.STUDENT)}
            aria-pressed={role === ROLES.STUDENT}
            className={`inline-flex items-center gap-1.5 rounded-md px-2.5 py-1 text-xs font-medium transition-colors ${
              role === ROLES.STUDENT
                ? 'bg-accent text-white'
                : 'text-text-secondary hover:text-text-primary'
            }`}
          >
            <GraduationCap className="h-3.5 w-3.5" aria-hidden="true" />
            <span>Student</span>
          </button>

          <button
            type="button"
            onClick={() => handleRoleSwitch(ROLES.INSTRUCTOR)}
            aria-pressed={role === ROLES.INSTRUCTOR}
            className={`inline-flex items-center gap-1.5 rounded-md px-2.5 py-1 text-xs font-medium transition-colors ${
              role === ROLES.INSTRUCTOR
                ? 'bg-accent text-white'
                : 'text-text-secondary hover:text-text-primary'
            }`}
          >
            <ShieldCheck className="h-3.5 w-3.5" aria-hidden="true" />
            <span>Instructor</span>
          </button>
        </div>
      </div>
    </header>
  );
}
