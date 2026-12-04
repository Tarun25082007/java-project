import {
  Code2,
  FileCode2,
  FilePlus2,
  FlaskConical,
  GitCompareArrows,
  History,
  ListChecks,
  ShieldAlert,
  Trophy,
  X,
} from 'lucide-react';
import { useEffect, useRef } from 'react';
import { NavLink, useLocation } from 'react-router-dom';
import { useAuth } from '../context/authContextStore';

function getWorkspaceNavTarget() {
  try {
    const lastId = window.localStorage.getItem('codejudge_last_problem_id');
    if (lastId && /^\d+$/.test(lastId)) {
      return `/workspace/${lastId}`;
    }
  } catch {
    // Ignore storage failures
  }
  return '/problems';
}

function SidebarNavContent({ onNavigate }) {
  const { isInstructor, user } = useAuth();
  const { pathname } = useLocation();

  const coreNav = [
    { to: '/problems', label: 'Problems', icon: ListChecks },
    { to: '/labs', label: 'Coding Labs', icon: FlaskConical, matchPrefix: '/labs' },
    { to: getWorkspaceNavTarget(), label: 'Coding Workspace', icon: Code2, matchPrefix: '/workspace' },
    { to: '/submissions', label: 'Submissions', icon: History },
    { to: '/leaderboard', label: 'Leaderboard', icon: Trophy },
  ];

  const instructorNav = [
    { to: '/instructor', label: 'Instructor Hub', icon: ShieldAlert, end: true },
    { to: '/instructor/problems/new', label: 'Problem Studio', icon: FilePlus2, matchPrefix: '/instructor/problems' },
    { to: '/instructor/labs/new', label: 'Lab Studio', icon: FlaskConical, matchPrefix: '/instructor/labs' },
    { to: '/instructor/plagiarism', label: 'Plagiarism Detection', icon: GitCompareArrows },
  ];

  const renderLink = (item) => {
    const Icon = item.icon;
    return (
      <NavLink
        key={item.label}
        to={item.to}
        end={item.end}
        onClick={onNavigate}
        className={({ isActive }) => {
          const active = item.matchPrefix ? pathname.startsWith(item.matchPrefix) : isActive;
          return `flex items-center gap-3 rounded-lg px-3 py-2 text-sm font-medium transition-colors ${
            active
              ? 'border border-accent/25 bg-accent-muted text-accent'
              : 'border border-transparent text-text-secondary hover:bg-card hover:text-text-primary'
          }`;
        }}
      >
        <Icon className="h-4 w-4 shrink-0" aria-hidden="true" />
        <span className="truncate">{item.label}</span>
      </NavLink>
    );
  };

  return (
    <div className="flex h-full flex-col">
      <div className="flex h-14 items-center gap-2.5 border-b border-border-subtle px-5">
        <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-accent text-white">
          <FileCode2 className="h-4.5 w-4.5" aria-hidden="true" />
        </div>
        <div className="min-w-0">
          <p className="truncate text-sm font-bold tracking-tight text-text-primary">CodeJudge</p>
          <p className="truncate text-[11px] font-medium text-text-secondary">
            {isInstructor ? 'Instructor Studio' : 'Competitive IDE'}
          </p>
        </div>
      </div>

      <nav className="flex-1 space-y-5 overflow-y-auto px-3 py-4" aria-label="Main navigation">
        <div className="space-y-1">
          <p className="px-3 pb-1 text-[11px] font-semibold uppercase tracking-wider text-text-muted">
            Practice &amp; Judge
          </p>
          {coreNav.map(renderLink)}
        </div>

        {isInstructor ? (
          <div className="space-y-1">
            <p className="px-3 pb-1 text-[11px] font-semibold uppercase tracking-wider text-text-muted">
              Instructor &amp; Integrity
            </p>
            {instructorNav.map(renderLink)}
          </div>
        ) : null}
      </nav>

      <div className="border-t border-border-subtle p-4">
        <div className="rounded-lg border border-border-subtle bg-card/70 p-3 text-xs">
          <div className="flex items-center justify-between gap-2">
            <span className="truncate font-medium text-text-primary">
              {user ? `@${user.username}` : 'Guest Mode'}
            </span>
            <span className="rounded bg-accent-muted px-1.5 py-0.5 text-[10px] font-semibold uppercase text-accent">
              {user ? user.role : 'PUBLIC'}
            </span>
          </div>
          <p className="mt-1 truncate text-[11px] text-text-secondary">
            {user ? user.email : 'Sign in to submit & track progress'}
          </p>
        </div>
      </div>
    </div>
  );
}

export default function Sidebar({ mobileOpen, onClose }) {
  const closeButtonRef = useRef(null);

  useEffect(() => {
    if (!mobileOpen) return;
    closeButtonRef.current?.focus();

    const handleKeyDown = (event) => {
      if (event.key === 'Escape') {
        onClose();
      }
    };
    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [mobileOpen, onClose]);

  return (
    <>
      <aside className="hidden w-64 shrink-0 border-r border-border-subtle bg-surface lg:block">
        <SidebarNavContent />
      </aside>

      {mobileOpen ? (
        <div
          className="fixed inset-0 z-50 flex lg:hidden"
          role="dialog"
          aria-modal="true"
          aria-label="Mobile navigation"
        >
          <div
            className="fixed inset-0 bg-black/70 backdrop-blur-xs"
            onClick={onClose}
            aria-hidden="true"
          />
          <aside className="relative z-10 flex w-72 max-w-[85vw] flex-col border-r border-border-subtle bg-surface">
            <button
              ref={closeButtonRef}
              type="button"
              onClick={onClose}
              aria-label="Close navigation menu"
              className="absolute top-3 right-3 rounded-lg p-1.5 text-text-secondary transition-colors hover:bg-card hover:text-text-primary"
            >
              <X className="h-4 w-4" aria-hidden="true" />
            </button>
            <SidebarNavContent onNavigate={onClose} />
          </aside>
        </div>
      ) : null}
    </>
  );
}
