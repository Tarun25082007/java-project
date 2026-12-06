import { GoogleLogin } from '@react-oauth/google';
import {
  AlertCircle,
  Code2,
  Eye,
  EyeOff,
  GraduationCap,
  KeyRound,
  Loader2,
  Lock,
  Mail,
  ShieldCheck,
  Sparkles,
} from 'lucide-react';
import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { toast } from 'sonner';
import { ROLES, useAuth } from '../context/authContextStore';
import { IS_DEMO_MODE } from '../services/api';

const GOOGLE_CLIENT_ID = (import.meta.env?.VITE_GOOGLE_CLIENT_ID || '').trim();

export default function Login() {
  const { login, googleLogin } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const [role, setRole] = useState(ROLES.STUDENT);
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [inviteCode, setInviteCode] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [showInviteCode, setShowInviteCode] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  const from = location.state?.from;
  const destination = from
    ? `${from.pathname || '/problems'}${from.search || ''}${from.hash || ''}`
    : '/problems';

  const isInstructorRole = role === ROLES.INSTRUCTOR;

  const navigateAfterAuth = (user) => {
    toast.success(`Welcome back, ${user.displayName}`);
    navigate(user.role === ROLES.INSTRUCTOR && destination === '/problems' ? '/instructor' : destination, {
      replace: true,
    });
  };

  const validateInstructorCode = () => {
    if (isInstructorRole && !inviteCode.trim()) {
      setError('Instructor invite code is required to sign in as an Instructor.');
      return false;
    }
    return true;
  };

  const handleRoleChange = (nextRole) => {
    setRole(nextRole);
    setError('');
    if (nextRole === ROLES.STUDENT) {
      setInviteCode('');
      setShowInviteCode(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    if (!validateInstructorCode()) {
      return;
    }

    setSubmitting(true);
    try {
      const payload = {
        email: email.trim(),
        password,
        role,
        ...(isInstructorRole ? { inviteCode: inviteCode.trim() } : {}),
      };
      const res = await login(payload);
      navigateAfterAuth(res.user);
    } catch (err) {
      setError(err.message || 'Invalid email or password');
    } finally {
      setSubmitting(false);
    }
  };

  const handleGoogleSuccess = async (credentialResponse) => {
    setError('');
    if (!validateInstructorCode()) {
      return;
    }
    const idToken = credentialResponse?.credential;
    if (!idToken) {
      setError('Google sign-in did not return a valid ID token.');
      return;
    }

    setSubmitting(true);
    try {
      const payload = {
        idToken,
        role,
        ...(isInstructorRole ? { inviteCode: inviteCode.trim() } : {}),
      };
      const res = await googleLogin(payload);
      navigateAfterAuth(res.user);
    } catch (err) {
      setError(err.message || 'Google sign-in failed. Please try again.');
    } finally {
      setSubmitting(false);
    }
  };

  const handleGoogleFallbackClick = () => {
    setError('');
    if (!validateInstructorCode()) {
      return;
    }
    if (!GOOGLE_CLIENT_ID) {
      setError('Google Sign-In is not configured yet. Set VITE_GOOGLE_CLIENT_ID in frontend/.env.');
    }
  };

  const fillDemo = (demoEmail, demoPassword, demoRole = ROLES.STUDENT) => {
    setRole(demoRole);
    setEmail(demoEmail);
    setPassword(demoPassword);
    setError('');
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
          <div className="mb-5">
            <h2 className="text-xl font-bold text-text-primary">Sign in to CodeJudge</h2>
            <p className="mt-1 text-xs text-text-secondary">
              Choose your role and enter your credentials to access your workspace.
            </p>
          </div>

          <div
            role="tablist"
            aria-label="Account role"
            className="mb-5 grid grid-cols-2 gap-1 rounded-xl border border-border-subtle bg-canvas p-1"
          >
            <button
              type="button"
              role="tab"
              aria-selected={role === ROLES.STUDENT}
              disabled={submitting}
              onClick={() => handleRoleChange(ROLES.STUDENT)}
              className={`flex items-center justify-center gap-1.5 rounded-lg px-3 py-2 text-xs font-semibold transition-colors ${
                role === ROLES.STUDENT
                  ? 'bg-accent text-white shadow-sm'
                  : 'text-text-secondary hover:text-text-primary'
              }`}
            >
              <GraduationCap className="h-3.5 w-3.5" aria-hidden="true" />
              Student
            </button>
            <button
              type="button"
              role="tab"
              aria-selected={role === ROLES.INSTRUCTOR}
              disabled={submitting}
              onClick={() => handleRoleChange(ROLES.INSTRUCTOR)}
              className={`flex items-center justify-center gap-1.5 rounded-lg px-3 py-2 text-xs font-semibold transition-colors ${
                role === ROLES.INSTRUCTOR
                  ? 'bg-accent text-white shadow-sm'
                  : 'text-text-secondary hover:text-text-primary'
              }`}
            >
              <ShieldCheck className="h-3.5 w-3.5" aria-hidden="true" />
              Instructor
            </button>
          </div>

          {error ? (
            <div
              role="alert"
              className="mb-4 flex items-start gap-2 rounded-lg border border-danger/30 bg-danger-muted px-3 py-2.5 text-xs text-danger"
            >
              <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" aria-hidden="true" />
              <span>{error}</span>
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
                  disabled={submitting}
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  placeholder="you@university.edu"
                  className="h-10 w-full rounded-lg border border-border-subtle bg-canvas pr-3 pl-9 text-sm text-text-primary placeholder:text-text-muted focus:border-accent focus:outline-none disabled:opacity-60"
                />
              </div>
            </div>

            <div>
              <div className="mb-1.5 flex items-center justify-between">
                <label htmlFor="login-password" className="text-xs font-medium text-text-secondary">
                  Password
                </label>
                <button
                  type="button"
                  onClick={() => toast.info('Contact your course administrator to reset your password.')}
                  className="text-xs font-medium text-accent hover:underline"
                >
                  Forgot password?
                </button>
              </div>
              <div className="relative">
                <Lock className="pointer-events-none absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-text-muted" />
                <input
                  id="login-password"
                  type={showPassword ? 'text' : 'password'}
                  required
                  disabled={submitting}
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  placeholder="••••••••"
                  className="h-10 w-full rounded-lg border border-border-subtle bg-canvas pr-10 pl-9 text-sm text-text-primary placeholder:text-text-muted focus:border-accent focus:outline-none disabled:opacity-60"
                />
                <button
                  type="button"
                  onClick={() => setShowPassword((prev) => !prev)}
                  aria-label={showPassword ? 'Hide password' : 'Show password'}
                  className="absolute top-1/2 right-2.5 -translate-y-1/2 rounded p-1 text-text-muted hover:text-text-primary"
                >
                  {showPassword ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
                </button>
              </div>
            </div>

            {isInstructorRole ? (
              <div>
                <label htmlFor="login-invite-code" className="mb-1.5 block text-xs font-medium text-text-secondary">
                  Instructor Invite Code <span className="text-danger">*</span>
                </label>
                <div className="relative">
                  <KeyRound className="pointer-events-none absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-text-muted" />
                  <input
                    id="login-invite-code"
                    type={showInviteCode ? 'text' : 'password'}
                    required
                    disabled={submitting}
                    value={inviteCode}
                    onChange={(e) => setInviteCode(e.target.value)}
                    placeholder="Enter instructor invite code"
                    className="h-10 w-full rounded-lg border border-border-subtle bg-canvas pr-10 pl-9 text-sm text-text-primary placeholder:text-text-muted focus:border-accent focus:outline-none disabled:opacity-60"
                  />
                  <button
                    type="button"
                    onClick={() => setShowInviteCode((prev) => !prev)}
                    aria-label={showInviteCode ? 'Hide invite code' : 'Show invite code'}
                    className="absolute top-1/2 right-2.5 -translate-y-1/2 rounded p-1 text-text-muted hover:text-text-primary"
                  >
                    {showInviteCode ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
                  </button>
                </div>
              </div>
            ) : null}

            <button
              type="submit"
              disabled={submitting}
              className="flex h-10 w-full items-center justify-center gap-2 rounded-lg bg-accent text-sm font-semibold text-white transition-colors hover:bg-accent-hover disabled:opacity-60"
            >
              {submitting ? (
                <>
                  <Loader2 className="h-4 w-4 animate-spin" aria-hidden="true" />
                  Signing in...
                </>
              ) : (
                'Sign In'
              )}
            </button>
          </form>

          <div className="my-5 flex items-center gap-3">
            <div className="h-px flex-1 bg-border-subtle" />
            <span className="text-[11px] font-medium uppercase tracking-wider text-text-muted">
              or continue with
            </span>
            <div className="h-px flex-1 bg-border-subtle" />
          </div>

          <div className="relative">
            {GOOGLE_CLIENT_ID && !(isInstructorRole && !inviteCode.trim()) && !submitting ? (
              <div className="flex justify-center overflow-hidden rounded-lg">
                <GoogleLogin
                  onSuccess={handleGoogleSuccess}
                  onError={() => setError('Google sign-in was cancelled or failed.')}
                  theme="filled_black"
                  size="large"
                  text="continue_with"
                  width="380"
                />
              </div>
            ) : (
              <button
                type="button"
                disabled={submitting}
                onClick={handleGoogleFallbackClick}
                className="flex h-10 w-full items-center justify-center gap-2.5 rounded-lg border border-border-subtle bg-canvas text-sm font-medium text-text-primary transition-colors hover:bg-card disabled:opacity-60"
              >
                <svg className="h-4 w-4" viewBox="0 0 24 24" aria-hidden="true">
                  <path
                    fill="#4285F4"
                    d="M23.745 12.27c0-.7-.06-1.4-.19-2.07H12v4.51h6.6c-.29 1.52-1.14 2.82-2.4 3.68v3.05h3.88c2.27-2.09 3.665-5.17 3.665-9.17Z"
                  />
                  <path
                    fill="#34A853"
                    d="M12 24c3.3 0 6.08-1.09 8.1-2.96l-3.88-3.05c-1.09.73-2.48 1.16-4.22 1.16-3.24 0-5.99-2.19-6.97-5.13H1.02v3.14C3.05 21.2 7.21 24 12 24Z"
                  />
                  <path
                    fill="#FBBC05"
                    d="M5.03 14.02A7.18 7.18 0 0 1 4.65 12c0-.7.13-1.38.38-2.02V6.84H1.02A11.98 11.98 0 0 0 0 12c0 1.93.46 3.76 1.02 5.16l4.01-3.14Z"
                  />
                  <path
                    fill="#EA4335"
                    d="M12 4.75c1.8 0 3.41.62 4.68 1.83l3.51-3.51C18.07 1.19 15.3 0 12 0 7.21 0 3.05 2.8 1.02 6.84l4.01 3.14c.98-2.94 3.73-5.13 6.97-5.13Z"
                  />
                </svg>
                Continue with Google
              </button>
            )}
          </div>

          {IS_DEMO_MODE ? (
            <div className="mt-5 rounded-xl border border-border-subtle bg-card/70 p-3">
              <p className="mb-2 text-[11px] font-semibold uppercase tracking-wider text-text-muted">
                Demo Quick Fill
              </p>
              <div className="flex gap-2">
                <button
                  type="button"
                  onClick={() => fillDemo('student@codejudge.dev', 'student123', ROLES.STUDENT)}
                  className="flex-1 rounded-lg border border-border-subtle bg-canvas px-2.5 py-1.5 text-xs font-medium text-text-secondary hover:text-text-primary"
                >
                  Demo Student
                </button>
                <button
                  type="button"
                  onClick={() => fillDemo('instructor@codejudge.dev', 'instructor123', ROLES.INSTRUCTOR)}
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
