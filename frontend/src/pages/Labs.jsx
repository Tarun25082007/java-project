import { CalendarClock, CheckCircle2, Lock, Plus, RefreshCw, ShieldAlert, Unlock, Users } from 'lucide-react';
import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { toast } from 'sonner';
import { Card, CardBody, CardHeader, CardTitle } from '../components/Card';
import { EmptyState, ErrorState, LoadingSkeleton } from '../components/StatusState';
import { useAuth } from '../context/authContextStore';
import { getLabs, joinLab } from '../services/api';

const STATUS_BADGE = {
  ACTIVE: 'border-success/30 bg-success-muted text-success',
  UPCOMING: 'border-accent/30 bg-accent-muted text-accent',
  ENDED: 'border-border-subtle bg-surface text-text-muted',
};

export default function Labs() {
  const { isInstructor } = useAuth();
  const navigate = useNavigate();
  const [labs, setLabs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [reloadTick, setReloadTick] = useState(0);
  const [joinCodeByLab, setJoinCodeByLab] = useState({});
  const [joiningId, setJoiningId] = useState(null);

  useEffect(() => {
    const controller = new AbortController();
    getLabs({ signal: controller.signal })
      .then((list) => {
        if (controller.signal.aborted) return;
        setLabs(Array.isArray(list) ? list : []);
        setError(null);
      })
      .catch((err) => {
        if (err?.name !== 'AbortError' && !controller.signal.aborted) {
          setError(err?.message || 'Failed to load coding labs.');
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false);
      });
    return () => controller.abort();
  }, [reloadTick]);

  const handleRefresh = () => {
    setLoading(true);
    setError(null);
    setReloadTick((t) => t + 1);
  };

  const handleJoin = async (lab) => {
    setJoiningId(lab.id);
    try {
      await joinLab(lab.id, joinCodeByLab[lab.id] || '');
      toast.success(`Joined "${lab.title}"`);
      navigate(`/labs/${lab.id}`);
    } catch (err) {
      toast.error(err?.message || 'Could not join lab');
    } finally {
      setJoiningId(null);
    }
  };

  return (
    <div className="mx-auto max-w-6xl space-y-5">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h2 className="text-lg font-semibold text-text-primary">Timed Coding Labs</h2>
          <p className="text-sm text-text-secondary">
            Course-scoped lab assessments with scheduled submission windows, language locks, and post-lab integrity triage.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <button
            type="button"
            onClick={handleRefresh}
            disabled={loading}
            className="inline-flex items-center gap-1.5 rounded-lg border border-border-subtle bg-card px-3 py-2 text-xs font-medium text-text-primary hover:bg-card-hover"
          >
            <RefreshCw className={`h-3.5 w-3.5 ${loading ? 'animate-spin' : ''}`} />
            Refresh
          </button>
          {isInstructor ? (
            <Link
              to="/instructor/labs/new"
              className="inline-flex items-center gap-1.5 rounded-lg bg-accent px-3.5 py-2 text-xs font-semibold text-white hover:bg-accent-hover"
            >
              <Plus className="h-3.5 w-3.5" />
              New Lab Session
            </Link>
          ) : null}
        </div>
      </div>

      {loading ? (
        <LoadingSkeleton lines={6} />
      ) : error ? (
        <ErrorState title="Could not load labs" message={error} onRetry={() => loadLabs()} />
      ) : labs.length === 0 ? (
        <EmptyState
          title="No coding labs scheduled"
          description={
            isInstructor
              ? 'Create a timed lab session with selected problems and access controls.'
              : 'Your instructor has not published any lab sessions yet.'
          }
          action={
            isInstructor ? (
              <Link
                to="/instructor/labs/new"
                className="inline-flex items-center gap-1.5 rounded-lg bg-accent px-4 py-2 text-xs font-semibold text-white hover:bg-accent-hover"
              >
                <Plus className="h-3.5 w-3.5" />
                Create First Lab
              </Link>
            ) : null
          }
        />
      ) : (
        <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
          {labs.map((lab) => {
            const statusClass = STATUS_BADGE[lab.status] || STATUS_BADGE.ENDED;
            return (
              <Card key={lab.id}>
                <CardHeader className="flex-wrap gap-2">
                  <div className="min-w-0">
                    <div className="flex flex-wrap items-center gap-2">
                      {lab.courseCode ? (
                        <span className="rounded bg-surface px-2 py-0.5 font-mono text-[11px] font-semibold text-accent">
                          {lab.courseCode}
                        </span>
                      ) : null}
                      <span className={`rounded-full border px-2 py-0.5 text-[10px] font-semibold uppercase ${statusClass}`}>
                        {lab.status}
                      </span>
                      {lab.hideVerdictsUntilEnd ? (
                        <span className="inline-flex items-center gap-1 rounded-full border border-warning/30 bg-warning-muted/40 px-2 py-0.5 text-[10px] font-medium text-warning">
                          <ShieldAlert className="h-3 w-3" />
                          Exam Mode
                        </span>
                      ) : null}
                    </div>
                    <CardTitle className="mt-1.5">{lab.title}</CardTitle>
                  </div>
                </CardHeader>

                <CardBody className="space-y-3 text-xs">
                  {lab.description ? (
                    <p className="text-text-secondary">{lab.description}</p>
                  ) : null}

                  <div className="grid grid-cols-2 gap-2 rounded-lg border border-border-subtle bg-surface/60 p-2.5 text-[11px] text-text-secondary">
                    <div className="flex items-center gap-1.5">
                      <CalendarClock className="h-3.5 w-3.5 text-text-muted" />
                      <span>Starts: {new Date(lab.startTime).toLocaleString()}</span>
                    </div>
                    <div className="flex items-center gap-1.5">
                      <CalendarClock className="h-3.5 w-3.5 text-text-muted" />
                      <span>Ends: {new Date(lab.endTime).toLocaleString()}</span>
                    </div>
                    <div>
                      Problems: <span className="font-mono font-semibold text-text-primary">{lab.problemCount}</span>
                    </div>
                    <div className="flex items-center gap-1">
                      <Users className="h-3.5 w-3.5 text-text-muted" />
                      <span>{lab.enrolledCount} enrolled</span>
                    </div>
                  </div>

                  <div className="flex flex-wrap items-center gap-1.5">
                    {(lab.allowedLanguages || []).map((lang) => (
                      <span
                        key={lang}
                        className="rounded border border-border-subtle bg-canvas px-2 py-0.5 font-mono text-[10px] text-text-secondary"
                      >
                        {lang}
                      </span>
                    ))}
                  </div>

                  {lab.joined ? (
                    <div className="flex flex-wrap items-center justify-between gap-2 pt-1">
                      <span className="inline-flex items-center gap-1 text-[11px] font-medium text-success">
                        <CheckCircle2 className="h-3.5 w-3.5" />
                        {lab.requiresAccessCode ? 'Enrolled' : 'Open Access'}
                      </span>
                      <div className="flex items-center gap-2">
                        {isInstructor ? (
                          <Link
                            to={`/instructor/labs/${lab.id}/edit`}
                            className="rounded-lg border border-border-subtle bg-surface px-3 py-1.5 text-xs font-medium text-text-primary hover:bg-card-hover"
                          >
                            Edit
                          </Link>
                        ) : null}
                        <Link
                          to={`/labs/${lab.id}`}
                          className="inline-flex items-center gap-1.5 rounded-lg bg-accent px-3.5 py-1.5 text-xs font-semibold text-white hover:bg-accent-hover"
                        >
                          <Unlock className="h-3.5 w-3.5" />
                          {isInstructor ? 'Open Lab & Triage' : 'Enter Lab'}
                        </Link>
                      </div>
                    </div>
                  ) : (
                    <div className="flex items-center gap-2 pt-1">
                      <div className="relative flex-1">
                        <Lock className="pointer-events-none absolute top-1/2 left-2.5 h-3.5 w-3.5 -translate-y-1/2 text-text-muted" />
                        <input
                          type="text"
                          value={joinCodeByLab[lab.id] || ''}
                          onChange={(e) =>
                            setJoinCodeByLab((prev) => ({ ...prev, [lab.id]: e.target.value }))
                          }
                          placeholder="Enter lab access code..."
                          className="h-8 w-full rounded-lg border border-border-subtle bg-canvas pr-3 pl-8 text-xs text-text-primary focus:border-accent focus:outline-none"
                        />
                      </div>
                      <button
                        type="button"
                        disabled={joiningId === lab.id}
                        onClick={() => handleJoin(lab)}
                        className="h-8 rounded-lg bg-accent px-3.5 text-xs font-semibold text-white hover:bg-accent-hover disabled:opacity-50"
                      >
                        {joiningId === lab.id ? 'Joining...' : 'Join Lab'}
                      </button>
                    </div>
                  )}
                </CardBody>
              </Card>
            );
          })}
        </div>
      )}
    </div>
  );
}
