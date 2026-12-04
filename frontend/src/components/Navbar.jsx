import { LogIn, LogOut, Menu, ShieldCheck, User, UserPlus } from 'lucide-react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { ROLES, useAuth } from '../context/authContextStore';

function getPageTitle(pathname, { isInstructor = false, loading = false } = {}) {
  if (pathname.startsWith('/workspace')) return 'Coding Workspace';
  if (pathname.startsWith('/submissions')) return 'Submissions';
  if (pathname.startsWith('/leaderboard')) return 'Leaderboard';
  if (pathname.startsWith('/labs')) return 'Labs & Assessments';
  if (pathname.startsWith('/instructor')) {
    if (loading || !isInstructor) return 'CodeJudge';
    if (pathname.startsWith('/instructor/problems')) return 'Problem Studio';
    if (pathname.startsWith('/instructor/labs')) return 'Lab Studio';
    if (pathname.startsWith('/instructor/plagiarism')) return 'Plagiarism Detection';
    return 'Instructor Hub';
  }
  if (pathname.startsWith('/problems')) return 'Problems';
  return 'CodeJudge';
}

export default function Navbar({ onOpenMenu }) {
  const { user, isAuthenticated, isInstructor, loading, logout } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/login', { replace: true });
  };

  return (
    <header className="sticky top-0 z-30 flex h-14 shrink-0 items-center justify-between gap-3 border-b border-border-subtle bg-surface/95 px-4 backdrop-blur-sm sm:px-6">
      <div className="flex min-w-0 items-center gap-3">
        <button
          type="button"
          onClick={onOpenMenu}
          aria-label="Open navigation menu"
          className="inline-flex h-9 w-9 shrink-0 items-center justify-center rounded-lg border border-border-subtle bg-card text-text-secondary transition-colors hover:bg-card-hover hover:text-text-primary lg:hidden"
        >
          <Menu className="h-4 w-4" aria-hidden="true" />
        </button>

        <div className="min-w-0">
          <h1 className="truncate text-sm font-semibold text-text-primary sm:text-base">
            {getPageTitle(location.pathname, { isInstructor, loading })}
          </h1>
        </div>
      </div>

      <div className="flex shrink-0 items-center gap-2 sm:gap-2.5">
        {isAuthenticated && user ? (
          <>
            <div className="flex items-center gap-2 rounded-lg border border-border-subtle bg-card px-2 py-1.5 text-xs sm:px-2.5">
              <div className="flex h-5 w-5 shrink-0 items-center justify-center rounded-full bg-accent-muted text-accent">
                {user.role === ROLES.INSTRUCTOR ? (
                  <ShieldCheck className="h-3.5 w-3.5" aria-hidden="true" />
                ) : (
                  <User className="h-3.5 w-3.5" aria-hidden="true" />
                )}
              </div>
              <span className="max-w-20 truncate font-medium text-text-primary sm:max-w-32">
                {user.displayName}
              </span>
              <span
                className={`hidden rounded px-1.5 py-0.5 text-[10px] font-semibold uppercase sm:inline ${
                  user.role === ROLES.INSTRUCTOR
                    ? 'bg-accent-muted text-accent'
                    : 'bg-success-muted text-success'
                }`}
              >
                {user.role}
              </span>
            </div>

            <button
              type="button"
              onClick={handleLogout}
              aria-label="Logout"
              title="Logout"
              className="inline-flex items-center gap-1.5 rounded-lg border border-border-subtle bg-card px-2.5 py-1.5 text-xs font-medium text-text-secondary transition-colors hover:bg-card-hover hover:text-text-primary"
            >
              <LogOut className="h-3.5 w-3.5" aria-hidden="true" />
              <span className="hidden sm:inline">Logout</span>
            </button>
          </>
        ) : (
          <div className="flex items-center gap-2">
            <Link
              to="/login"
              className="inline-flex items-center gap-1.5 rounded-lg border border-border-subtle bg-card px-3 py-1.5 text-xs font-medium text-text-primary transition-colors hover:bg-card-hover"
            >
              <LogIn className="h-3.5 w-3.5" aria-hidden="true" />
              <span>Sign In</span>
            </Link>
            <Link
              to="/register"
              className="inline-flex items-center gap-1.5 rounded-lg bg-accent px-3 py-1.5 text-xs font-medium text-white transition-colors hover:bg-accent-hover"
            >
              <UserPlus className="h-3.5 w-3.5" aria-hidden="true" />
              <span className="hidden sm:inline">Register</span>
            </Link>
          </div>
        )}
      </div>
    </header>
  );
}
