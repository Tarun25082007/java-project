import {
  ArrowLeft,
  ArrowRight,
  CalendarClock,
  CheckCircle2,
  CircleDot,
  Edit3,
  GitCompareArrows,
  Lock,
  RefreshCw,
  ShieldAlert,
} from 'lucide-react';
import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { toast } from 'sonner';
import { Card, CardBody, CardHeader, CardTitle } from '../components/Card';
import DifficultyBadge from '../components/DifficultyBadge';
import { IntegrityBadge } from '../components/IntegrityBadge';
import ProblemTypeBadge from '../components/ProblemTypeBadge';
import { EmptyState, ErrorState, LoadingSkeleton } from '../components/StatusState';
import { useAuth } from '../context/authContextStore';
import { getLabById, getLabTriage, joinLab } from '../services/api';

const TRIAGE_BADGE = {
  HIGH_RISK: 'border-danger/30 bg-danger-muted text-danger',
  REVIEW_NEEDED: 'border-warning/30 bg-warning-muted text-warning',
  CLEAN: 'border-success/30 bg-success-muted text-success',
};

export default function LabDetail() {
  const { id } = useParams();
  const { isInstructor } = useAuth();

  const [lab, setLab] = useState(null);
  const [triage, setTriage] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [reloadTick, setReloadTick] = useState(0);
  const [accessCodeInput, setAccessCodeInput] = useState('');
  const [joining, setJoining] = useState(false);

  useEffect(() => {
    const controller = new AbortController();
    getLabById(id, { signal: controller.signal })
      .then((detail) => {
        if (controller.signal.aborted) return null;
        setLab(detail);
        setError(null);
        if (isInstructor) {
          return getLabTriage(id, { signal: controller.signal }).catch(() => null);
        }
        return null;
      })
      .then((triageData) => {
        if (!controller.signal.aborted && triageData !== undefined) {
          setTriage(triageData);
        }
      })
      .catch((err) => {
        if (err?.name !== 'AbortError' && !controller.signal.aborted) {
          setError(err?.message || 'Failed to load lab details.');
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false);
      });
    return () => controller.abort();
  }, [id, isInstructor, reloadTick]);

  const handleRefresh = () => {
    setLoading(true);
    setError(null);
    setReloadTick((t) => t + 1);
  };

  const handleJoin = async (e) => {
    e.preventDefault();
    setJoining(true);
    try {
      const updated = await joinLab(id, accessCodeInput);
      setLab(updated);
      toast.success('Joined lab successfully');
    } catch (err) {
      toast.error(err?.message || 'Invalid access code');
    } finally {
      setJoining(false);
    }
  };

  if (loading) return <LoadingSkeleton rows={7} />;
  if (error) return <ErrorState title="Lab unavailable" message={error} onRetry={handleRefresh} />;
  if (!lab) {
    return (
      <EmptyState
        title="Lab not found"
        description="The requested lab session is unavailable or has been removed."
      />
    );
  }

  return (
    <div className="mx-auto max-w-6xl space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex items-center gap-3">
          <Link
            to="/labs"
            className="inline-flex items-center gap-1.5 rounded-lg border border-border-subtle bg-card px-3 py-1.5 text-xs font-medium text-text-secondary hover:text-text-primary"
          >
            <ArrowLeft className="h-3.5 w-3.5" />
            All Labs
          </Link>
          <div>
            <div className="flex flex-wrap items-center gap-2">
              {lab.courseCode ? (
                <span className="rounded bg-surface px-2 py-0.5 font-mono text-[11px] font-semibold text-accent">
                  {lab.courseCode}
                </span>
              ) : null}
              <h2 className="text-lg font-semibold text-text-primary">{lab.title}</h2>
            </div>
            <p className="mt-0.5 flex items-center gap-2 text-xs text-text-secondary">
              <CalendarClock className="h-3.5 w-3.5" />
              <span>
                {new Date(lab.startTime).toLocaleString()} — {new Date(lab.endTime).toLocaleString()} ({lab.status})
              </span>
            </p>
          </div>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <button
            type="button"
            onClick={handleRefresh}
            className="inline-flex items-center gap-1.5 rounded-lg border border-border-subtle bg-card px-3 py-1.5 text-xs font-medium text-text-primary hover:bg-card-hover"
          >
            <RefreshCw className="h-3.5 w-3.5" />
            Refresh
          </button>
          {isInstructor ? (
            <Link
              to={`/instructor/labs/${lab.id}/edit`}
              className="inline-flex items-center gap-1.5 rounded-lg border border-border-subtle bg-card px-3 py-1.5 text-xs font-medium text-text-primary hover:bg-card-hover"
            >
              <Edit3 className="h-3.5 w-3.5" />
              Edit Lab
            </Link>
          ) : null}
        </div>
      </div>

      {isInstructor && lab.accessCode ? (
        <div className="flex items-center justify-between gap-2 rounded-xl border border-accent/25 bg-accent-muted/30 px-4 py-2.5 text-xs">
          <span className="text-text-secondary">
            Student Join Access Code:{' '}
            <strong className="font-mono text-text-primary">{lab.accessCode}</strong>
          </span>
          <span className="text-text-muted">{lab.enrolledCount} enrolled</span>
        </div>
      ) : null}

      {!lab.joined ? (
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <Lock className="h-4 w-4 text-accent" />
              Access Code Required
            </CardTitle>
          </CardHeader>
          <CardBody>
            <form onSubmit={handleJoin} className="flex max-w-md items-center gap-2">
              <input
                type="text"
                required
                value={accessCodeInput}
                onChange={(e) => setAccessCodeInput(e.target.value)}
                placeholder="Enter lab access code..."
                className="h-9 flex-1 rounded-lg border border-border-subtle bg-canvas px-3 text-xs text-text-primary focus:border-accent focus:outline-none"
              />
              <button
                type="submit"
                disabled={joining}
                className="h-9 rounded-lg bg-accent px-4 text-xs font-semibold text-white hover:bg-accent-hover"
              >
                {joining ? 'Joining...' : 'Unlock Lab'}
              </button>
            </form>
          </CardBody>
        </Card>
      ) : (
        <Card>
          <CardHeader>
            <CardTitle>Assigned Lab Problems ({lab.problems?.length || 0})</CardTitle>
            <div className="flex items-center gap-1.5 text-xs text-text-secondary">
              <span>Allowed:</span>
              {(lab.allowedLanguages || []).map((lang) => (
                <span key={lang} className="rounded bg-surface px-1.5 py-0.5 font-mono text-[10px]">
                  {lang}
                </span>
              ))}
            </div>
          </CardHeader>
          <CardBody className="divide-y divide-border-subtle p-0">
            {lab.status === 'UPCOMING' && (lab.problems || []).length === 0 ? (
              <div className="px-5 py-6 text-xs text-text-secondary">
                Problems are hidden until this lab starts at{' '}
                <strong className="text-text-primary">
                  {new Date(lab.startTime).toLocaleString()}
                </strong>
                .
              </div>
            ) : null}
            {(lab.problems || []).map((item, idx) => (
              <div
                key={item.problemId}
                className="flex flex-wrap items-center justify-between gap-3 px-5 py-3.5"
              >
                <div className="flex items-center gap-3">
                  <span className="font-mono text-xs text-text-muted">#{idx + 1}</span>
                  {item.userStatus === 'SOLVED' ? (
                    <CheckCircle2 className="h-4 w-4 text-success" />
                  ) : item.userStatus === 'ATTEMPTED' ? (
                    <CircleDot className="h-4 w-4 text-warning" />
                  ) : null}
                  <div>
                    <div className="flex flex-wrap items-center gap-2">
                      <span className="text-sm font-semibold text-text-primary">{item.title}</span>
                      <DifficultyBadge difficulty={item.difficulty} />
                      <ProblemTypeBadge problemType={item.problemType} />
                    </div>
                    <p className="mt-0.5 text-[11px] text-text-secondary">
                      {item.points} pts
                    </p>
                  </div>
                </div>

                <div className="flex items-center gap-2">
                  {isInstructor ? (
                    <Link
                      to={`/instructor/plagiarism?problemId=${item.problemId}`}
                      className="inline-flex items-center gap-1 rounded-lg border border-border-subtle bg-surface px-2.5 py-1.5 text-xs font-medium text-text-secondary hover:text-text-primary"
                    >
                      <GitCompareArrows className="h-3.5 w-3.5" />
                      Similarity
                    </Link>
                  ) : null}
                  <Link
                    to={`/workspace/${item.problemId}?labId=${lab.id}`}
                    className="inline-flex items-center gap-1.5 rounded-lg bg-accent px-3.5 py-1.5 text-xs font-semibold text-white hover:bg-accent-hover"
                  >
                    <span>{lab.status === 'ACTIVE' ? 'Open in Lab IDE' : 'View Problem'}</span>
                    <ArrowRight className="h-3.5 w-3.5" />
                  </Link>
                </div>
              </div>
            ))}
          </CardBody>
        </Card>
      )}

      {isInstructor && triage ? (
        <Card>
          <CardHeader className="flex-wrap gap-2">
            <CardTitle className="flex items-center gap-2">
              <ShieldAlert className="h-4 w-4 text-accent" />
              Post-Lab Grading &amp; Integrity Triage
            </CardTitle>
            <div className="flex flex-wrap items-center gap-2 text-xs">
              <span className="rounded-full border border-danger/30 bg-danger-muted px-2.5 py-0.5 font-medium text-danger">
                {triage.highRiskStudents} High Risk
              </span>
              <span className="rounded-full border border-warning/30 bg-warning-muted px-2.5 py-0.5 font-medium text-warning">
                {triage.reviewNeededStudents} Review Needed
              </span>
              <span className="font-mono text-text-secondary">
                {triage.totalStudents} Students
              </span>
            </div>
          </CardHeader>

          <CardBody className="p-0">
            {triage.students.length === 0 ? (
              <p className="p-5 text-xs text-text-secondary">
                No student submissions or enrollments recorded for this lab yet.
              </p>
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full border-collapse text-left text-xs">
                  <thead>
                    <tr className="border-b border-border-subtle bg-surface/80 text-[11px] font-semibold uppercase tracking-wider text-text-secondary">
                      <th className="px-4 py-3">Student</th>
                      <th className="px-4 py-3">Solved</th>
                      <th className="px-4 py-3">Score</th>
                      <th className="px-4 py-3">Attempts</th>
                      <th className="px-4 py-3">Max Behavior Risk</th>
                      <th className="px-4 py-3">Max Peer Similarity</th>
                      <th className="px-4 py-3">Triage</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-border-subtle">
                    {triage.students.map((row) => (
                      <tr key={row.userId ?? row.studentName} className="hover:bg-card-hover/60">
                        <td className="px-4 py-3 font-medium text-text-primary">
                          {row.studentName}
                        </td>
                        <td className="px-4 py-3 font-mono tabular-nums">
                          {row.problemsSolved}/{row.totalProblems}
                        </td>
                        <td className="px-4 py-3 font-mono font-semibold text-text-primary tabular-nums">
                          {row.totalPoints}/{row.maxPoints}
                        </td>
                        <td className="px-4 py-3 font-mono text-text-secondary tabular-nums">
                          {row.totalAttempts}
                        </td>
                        <td className="px-4 py-3">
                          <IntegrityBadge
                            compact
                            level={row.integrityLevel}
                            score={row.maxIntegrityScore}
                          />
                        </td>
                        <td className="px-4 py-3 font-mono tabular-nums">
                          {row.maxSimilarityPercent != null ? `${row.maxSimilarityPercent}%` : '—'}
                        </td>
                        <td className="px-4 py-3">
                          <span
                            className={`rounded-full border px-2 py-0.5 text-[10px] font-semibold ${
                              TRIAGE_BADGE[row.triageStatus] || TRIAGE_BADGE.CLEAN
                            }`}
                          >
                            {row.triageStatus.replace('_', ' ')}
                          </span>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </CardBody>
        </Card>
      ) : null}
    </div>
  );
}
