import { Code2, Lock, Mail, User, UserCheck } from 'lucide-react';
import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { toast } from 'sonner';
import { ROLES, useAuth } from '../context/authContextStore';

export default function Register() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({
    username: '',
    displayName: '',
    email: '',
    password: '',
    role: ROLES.STUDENT,
    inviteCode: '',
  });
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      const payload = {
        username: form.username.trim(),
        displayName: form.displayName.trim(),
        email: form.email.trim(),
        password: form.password,
        role: form.role,
      };
      if (form.role === ROLES.INSTRUCTOR && form.inviteCode.trim()) {
        payload.inviteCode = form.inviteCode.trim();
      }
      const res = await register(payload);
      toast.success(`Account created for ${res.user.displayName}`);
      navigate(res.user.role === ROLES.INSTRUCTOR ? '/instructor' : '/problems', { replace: true });
    } catch (err) {
      setError(err.message || 'Registration failed');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="flex min-h-screen items-center justify-center bg-canvas p-6 text-text-primary">
      <div className="w-full max-w-md rounded-2xl border border-border-subtle bg-surface p-7 shadow-2xl">
        <div className="mb-6 flex items-center gap-3">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-accent text-white">
            <Code2 className="h-4.5 w-4.5" aria-hidden="true" />
          </div>
          <div>
            <h1 className="text-lg font-bold text-text-primary">Create CodeJudge Account</h1>
            <p className="text-xs text-text-secondary">Join as a Student or Instructor</p>
          </div>
        </div>

        {error ? (
          <div className="mb-4 rounded-lg border border-danger/30 bg-danger-muted px-3 py-2 text-xs text-danger">
            {error}
          </div>
        ) : null}

        <form onSubmit={handleSubmit} className="space-y-3.5">
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label htmlFor="reg-username" className="mb-1 block text-xs font-medium text-text-secondary">
                Username
              </label>
              <div className="relative">
                <User className="pointer-events-none absolute top-1/2 left-3 h-3.5 w-3.5 -translate-y-1/2 text-text-muted" />
                <input
                  id="reg-username"
                  type="text"
                  required
                  minLength={3}
                  value={form.username}
                  onChange={(e) => setForm((f) => ({ ...f, username: e.target.value }))}
                  placeholder="alice_dev"
                  className="h-9 w-full rounded-lg border border-border-subtle bg-canvas pr-3 pl-8 text-xs text-text-primary focus:border-accent focus:outline-none"
                />
              </div>
            </div>

            <div>
              <label htmlFor="reg-display" className="mb-1 block text-xs font-medium text-text-secondary">
                Display Name
              </label>
              <div className="relative">
                <UserCheck className="pointer-events-none absolute top-1/2 left-3 h-3.5 w-3.5 -translate-y-1/2 text-text-muted" />
                <input
                  id="reg-display"
                  type="text"
                  required
                  value={form.displayName}
                  onChange={(e) => setForm((f) => ({ ...f, displayName: e.target.value }))}
                  placeholder="Alice Chen"
                  className="h-9 w-full rounded-lg border border-border-subtle bg-canvas pr-3 pl-8 text-xs text-text-primary focus:border-accent focus:outline-none"
                />
              </div>
            </div>
          </div>

          <div>
            <label htmlFor="reg-email" className="mb-1 block text-xs font-medium text-text-secondary">
              Email Address
            </label>
            <div className="relative">
              <Mail className="pointer-events-none absolute top-1/2 left-3 h-3.5 w-3.5 -translate-y-1/2 text-text-muted" />
              <input
                id="reg-email"
                type="email"
                required
                value={form.email}
                onChange={(e) => setForm((f) => ({ ...f, email: e.target.value }))}
                placeholder="alice@university.edu"
                className="h-9 w-full rounded-lg border border-border-subtle bg-canvas pr-3 pl-8 text-xs text-text-primary focus:border-accent focus:outline-none"
              />
            </div>
          </div>

          <div>
            <label htmlFor="reg-password" className="mb-1 block text-xs font-medium text-text-secondary">
              Password (min 6 characters)
            </label>
            <div className="relative">
              <Lock className="pointer-events-none absolute top-1/2 left-3 h-3.5 w-3.5 -translate-y-1/2 text-text-muted" />
              <input
                id="reg-password"
                type="password"
                required
                minLength={6}
                value={form.password}
                onChange={(e) => setForm((f) => ({ ...f, password: e.target.value }))}
                placeholder="••••••••"
                className="h-9 w-full rounded-lg border border-border-subtle bg-canvas pr-3 pl-8 text-xs text-text-primary focus:border-accent focus:outline-none"
              />
            </div>
          </div>

          <div>
            <span className="mb-1.5 block text-xs font-medium text-text-secondary">Account Role</span>
            <div className="grid grid-cols-2 gap-2">
              {[
                { value: ROLES.STUDENT, label: 'Student' },
                { value: ROLES.INSTRUCTOR, label: 'Instructor' },
              ].map((opt) => (
                <button
                  key={opt.value}
                  type="button"
                  onClick={() => setForm((f) => ({ ...f, role: opt.value }))}
                  className={`h-9 rounded-lg border text-xs font-medium transition-colors ${
                    form.role === opt.value
                      ? 'border-accent bg-accent-muted text-accent'
                      : 'border-border-subtle bg-canvas text-text-secondary hover:text-text-primary'
                  }`}
                >
                  {opt.label}
                </button>
              ))}
            </div>
          </div>

          {form.role === ROLES.INSTRUCTOR ? (
            <div>
              <label htmlFor="reg-invite-code" className="mb-1 block text-xs font-medium text-text-secondary">
                Instructor Invite Code
              </label>
              <input
                id="reg-invite-code"
                type="password"
                required
                value={form.inviteCode}
                onChange={(e) => setForm((f) => ({ ...f, inviteCode: e.target.value }))}
                placeholder="Enter invite code..."
                className="h-9 w-full rounded-lg border border-border-subtle bg-canvas px-3 text-xs text-text-primary focus:border-accent focus:outline-none"
              />
            </div>
          ) : null}

          <button
            type="submit"
            disabled={submitting}
            className="mt-2 flex h-10 w-full items-center justify-center rounded-lg bg-accent text-sm font-semibold text-white transition-colors hover:bg-accent-hover disabled:opacity-60"
          >
            {submitting ? 'Creating Account...' : 'Create Account'}
          </button>
        </form>

        <p className="mt-5 text-center text-xs text-text-secondary">
          Already have an account?{' '}
          <Link to="/login" className="font-semibold text-accent hover:underline">
            Sign in
          </Link>
        </p>
      </div>
    </div>
  );
}
