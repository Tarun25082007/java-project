import { Code2, Lock, Mail, Sparkles } from 'lucide-react';
import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { toast } from 'sonner';
import { useAuth } from '../context/authContextStore';
import { IS_DEMO_MODE } from '../services/api';

export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  const from = location.state?.from;
  const destination = from
    ? `${from.pathname || '/problems'}${from.search || ''}${from.hash || ''}`
    : '/problems';

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      const res = await login({ email: email.trim(), password });
      toast.success(`Welcome back, ${res.user.displayName}`);
      navigate(res.user.role === 'INSTRUCTOR' && destination === '/problems' ? '/instructor' : destination, {
        replace: true,
      });
    } catch (err) {
      setError(err.message || 'Invalid email or password');
    } finally {
      setSubmitting(false);
    }
  };

  const fillDemo = (demoEmail, demoPassword) => {
    setEmail(demoEmail);
    setPassword(demoPassword);
  };

  return (
    <div className="flex min-h-screen bg-canvas text-text-primary">
      <div className="hidden w-1/2 flex-col justify-between border-r border-border-subtle bg-surface p-10 lg:flex">
        <div className="flex items-center gap-3">
          <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-accent text-white">
            <Code2 className="h-5 w-5" aria-hidden="true" />
          </div>
          <div>
            <p className="text-base font-bold tracking-tight">CodeJudge</p>
            <p className="text-xs text-text-secondary">Competitive Sandbox &amp; Integrity Studio</p>
          </div>
        </div>

        <div className="max-w-md space-y-4">
          <span className="inline-flex items-center gap-1.5 rounded-full border border-accent/30 bg-accent-muted px-3 py-1 text-xs font-medium text-accent">
            <Sparkles className="h-3.5 w-3.5" aria-hidden="true" />
            Java 21 • GCC C • Python 3
          </span>
          <h1 className="text-3xl font-bold tracking-tight text-text-primary">
            Write, run, and verify code in isolated sandboxes.
          </h1>
          <p className="text-sm leading-relaxed text-text-secondary">
            Real-time SSE verdict streaming, line-accurate winnowing plagiarism analysis, and full
            instructor problem authoring in one unified platform.
          </p>
        </div>

        <p className="text-xs text-text-muted">Stateless JWT + HttpOnly Refresh Cookie Auth</p>
      </div>

      <div className="flex flex-1 items-center justify-center p-6">
        <div className="w-full max-w-md rounded-2xl border border-border-subtle bg-surface p-7 shadow-2xl">
          <div className="mb-6">
            <h2 className="text-xl font-bold text-text-primary">Sign in to CodeJudge</h2>
            <p className="mt-1 text-xs text-text-secondary">
              Enter your credentials to access your workspace and submissions.
            </p>
          </div>

          {error ? (
            <div className="mb-4 rounded-lg border border-danger/30 bg-danger-muted px-3 py-2 text-xs text-danger">
              {error}
            </div>
          ) : null}

          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label htmlFor="login-email" className="mb-1.5 block text-xs font-medium text-text-secondary">
                Email Address
              </label>
              <div className="relative">
                <Mail className="pointer-events-none absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-text-muted" />
                <input
                  id="login-email"
                  type="email"
                  required
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  placeholder="you@university.edu"
                  className="h-10 w-full rounded-lg border border-border-subtle bg-canvas pr-3 pl-9 text-sm text-text-primary placeholder:text-text-muted focus:border-accent focus:outline-none"
                />
              </div>
            </div>

            <div>
              <label htmlFor="login-password" className="mb-1.5 block text-xs font-medium text-text-secondary">
                Password
              </label>
              <div className="relative">
                <Lock className="pointer-events-none absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-text-muted" />
                <input
                  id="login-password"
                  type="password"
                  required
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  placeholder="••••••••"
                  className="h-10 w-full rounded-lg border border-border-subtle bg-canvas pr-3 pl-9 text-sm text-text-primary placeholder:text-text-muted focus:border-accent focus:outline-none"
                />
              </div>
            </div>

            <button
              type="submit"
              disabled={submitting}
              className="flex h-10 w-full items-center justify-center rounded-lg bg-accent text-sm font-semibold text-white transition-colors hover:bg-accent-hover disabled:opacity-60"
            >
              {submitting ? 'Signing in...' : 'Sign In'}
            </button>
          </form>

          {IS_DEMO_MODE ? (
            <div className="mt-5 rounded-xl border border-border-subtle bg-card/70 p-3">
              <p className="mb-2 text-[11px] font-semibold uppercase tracking-wider text-text-muted">
                Demo Quick Fill
              </p>
              <div className="flex gap-2">
                <button
                  type="button"
                  onClick={() => fillDemo('student@codejudge.dev', 'student123')}
                  className="flex-1 rounded-lg border border-border-subtle bg-canvas px-2.5 py-1.5 text-xs font-medium text-text-secondary hover:text-text-primary"
                >
                  Demo Student
                </button>
                <button
                  type="button"
                  onClick={() => fillDemo('instructor@codejudge.dev', 'instructor123')}
                  className="flex-1 rounded-lg border border-border-subtle bg-canvas px-2.5 py-1.5 text-xs font-medium text-text-secondary hover:text-text-primary"
                >
                  Demo Instructor
                </button>
              </div>
            </div>
          ) : null}

          <p className="mt-6 text-center text-xs text-text-secondary">
            Need an account?{' '}
            <Link to="/register" className="font-semibold text-accent hover:underline">
              Create one
            </Link>
          </p>
        </div>
      </div>
    </div>
  );
}
