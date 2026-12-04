import {
  Activity,
  BarChart3,
  Edit3,
  FilePlus2,
  FlaskConical,
  GitCompareArrows,
  Layers,
  RefreshCw,
  Trash2,
} from 'lucide-react';
import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import { toast } from 'sonner';
import { Card, CardBody, CardHeader, CardTitle } from '../components/Card';
import DifficultyBadge from '../components/DifficultyBadge';
import { ErrorState, LoadingSkeleton } from '../components/StatusState';
import {
  deleteProblem,
  getAnalyticsOverview,
  getProblems,
} from '../services/api';

const VERDICT_COLORS = {
  ACCEPTED: '#10b981',
  WRONG_ANSWER: '#ef4444',
  COMPILATION_ERROR: '#f59e0b',
  TIME_LIMIT_EXCEEDED: '#f97316',
  RUNTIME_ERROR: '#ec4899',
  PENDING: '#3b82f6',
};

export default function InstructorDashboard() {
  const [analytics, setAnalytics] = useState(null);
  const [problems, setProblems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [deletingId, setDeletingId] = useState(null);
  const [error, setError] = useState(null);
  const [reloadTick, setReloadTick] = useState(0);

  useEffect(() => {
    const controller = new AbortController();
    Promise.all([
      getAnalyticsOverview({ signal: controller.signal }),
      getProblems({ signal: controller.signal }),
    ])
      .then(([overview, probList]) => {
        if (controller.signal.aborted) return;
        setAnalytics(overview);
        setProblems(probList);
        setError(null);
      })
      .catch((err) => {
        if (err?.name !== 'AbortError' && !controller.signal.aborted) {
          setError(err?.message || 'Failed to load instructor analytics.');
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false);
      });
    return () => controller.abort();
  }, [reloadTick]);

  const loadDashboard = () => {
    setLoading(true);
    setError(null);
    setReloadTick((t) => t + 1);
  };

  const handleDeleteProblem = async (problem) => {
    if (deletingId !== null) return;
    if (!window.confirm(`Delete "${problem.title}" and all its submissions?`)) return;
    setDeletingId(problem.id);
    try {
      await deleteProblem(problem.id);
      toast.success(`Deleted "${problem.title}"`);
      loadDashboard();
    } catch (err) {
      toast.error(err?.message || 'Failed to delete problem');
    } finally {
      setDeletingId(null);
    }
  };

  if (loading) {
    return <LoadingSkeleton lines={8} />;
  }

  if (error) {
    return <ErrorState title="Instructor Hub unavailable" message={error} onRetry={loadDashboard} />;
  }

  const verdictData = Object.entries(analytics?.verdictCounts || {}).map(([name, value]) => ({
    name,
    value,
    color: VERDICT_COLORS[name] || '#64748b',
  }));

  const problemStatsData = (analytics?.problemStats || []).slice(0, 8);
  const judgeMetrics = analytics?.judgeMetrics;

  return (
    <div className="mx-auto max-w-7xl space-y-6">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h2 className="text-lg font-semibold text-text-primary">Instructor Hub</h2>
          <p className="text-sm text-text-secondary">
            Platform analytics, live sandbox queue telemetry, and problem authoring controls.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <button
            type="button"
            onClick={loadDashboard}
            className="inline-flex items-center gap-1.5 rounded-lg border border-border-subtle bg-card px-3 py-2 text-xs font-medium text-text-primary hover:bg-card-hover"
          >
            <RefreshCw className="h-3.5 w-3.5" />
            Refresh
          </button>
          <Link
            to="/instructor/plagiarism"
            className="inline-flex items-center gap-1.5 rounded-lg border border-border-subtle bg-card px-3 py-2 text-xs font-medium text-text-primary hover:bg-card-hover"
          >
            <GitCompareArrows className="h-3.5 w-3.5 text-accent" />
            Plagiarism Lab
          </Link>
          <Link
            to="/instructor/labs/new"
            className="inline-flex items-center gap-1.5 rounded-lg border border-border-subtle bg-card px-3 py-2 text-xs font-medium text-text-primary hover:bg-card-hover"
          >
            <FlaskConical className="h-3.5 w-3.5 text-accent" />
            Schedule Lab
          </Link>
          <Link
            to="/instructor/problems/new"
            className="inline-flex items-center gap-1.5 rounded-lg bg-accent px-3.5 py-2 text-xs font-semibold text-white hover:bg-accent-hover"
          >
            <FilePlus2 className="h-3.5 w-3.5" />
            New Problem
          </Link>
        </div>
      </div>

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <Card>
          <CardBody className="space-y-1 p-4">
            <p className="text-xs font-medium text-text-secondary">Total Problems</p>
            <p className="font-mono text-2xl font-bold text-text-primary tabular-nums">
              {analytics?.totalProblems ?? 0}
            </p>
          </CardBody>
        </Card>
        <Card>
          <CardBody className="space-y-1 p-4">
            <p className="text-xs font-medium text-text-secondary">Total Submissions</p>
            <p className="font-mono text-2xl font-bold text-text-primary tabular-nums">
              {analytics?.totalSubmissions ?? 0}
            </p>
          </CardBody>
        </Card>
        <Card>
          <CardBody className="space-y-1 p-4">
            <p className="text-xs font-medium text-text-secondary">Overall Acceptance</p>
            <p className="font-mono text-2xl font-bold text-success tabular-nums">
              {Number(analytics?.overallAcceptanceRate ?? 0).toFixed(1)}%
            </p>
          </CardBody>
        </Card>
        <Card>
          <CardBody className="space-y-1 p-4">
            <p className="flex items-center gap-1.5 text-xs font-medium text-text-secondary">
              <Activity className="h-3.5 w-3.5 text-accent" />
              Judge Queue (Active / Queued)
            </p>
            <p className="font-mono text-2xl font-bold text-text-primary tabular-nums">
              {judgeMetrics?.activeJobs ?? 0} / {judgeMetrics?.queuedJobs ?? 0}
            </p>
          </CardBody>
        </Card>
      </div>

      <div className="grid grid-cols-1 gap-5 lg:grid-cols-2">
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <BarChart3 className="h-4 w-4 text-accent" />
              Acceptance Rate by Problem (%)
            </CardTitle>
          </CardHeader>
          <CardBody className="h-64">
            {problemStatsData.length === 0 ? (
              <p className="text-xs text-text-secondary">No problem data yet.</p>
            ) : (
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={problemStatsData}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
                  <XAxis dataKey="title" tick={{ fill: '#94a3b8', fontSize: 11 }} />
                  <YAxis domain={[0, 100]} tick={{ fill: '#94a3b8', fontSize: 11 }} />
                  <Tooltip
                    contentStyle={{
                      backgroundColor: '#0f172a',
                      borderColor: '#1e293b',
                      color: '#f8fafc',
                      fontSize: '12px',
                    }}
                  />
                  <Bar dataKey="acceptanceRate" fill="#3b82f6" radius={[4, 4, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            )}
          </CardBody>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <Layers className="h-4 w-4 text-accent" />
              Verdict Distribution
            </CardTitle>
          </CardHeader>
          <CardBody className="flex h-64 flex-col">
            {verdictData.length === 0 ? (
              <p className="text-xs text-text-secondary">No submissions recorded yet.</p>
            ) : (
              <>
                <div className="min-h-0 flex-1">
                  <ResponsiveContainer width="100%" height="100%">
                    <PieChart>
                      <Pie
                        data={verdictData}
                        dataKey="value"
                        nameKey="name"
                        cx="50%"
                        cy="50%"
                        innerRadius={44}
                        outerRadius={74}
                        paddingAngle={verdictData.length > 1 ? 3 : 0}
                        isAnimationActive={false}
                      >
                        {verdictData.map((entry) => (
                          <Cell key={entry.name} fill={entry.color} />
                        ))}
                      </Pie>
                      <Tooltip
                        contentStyle={{
                          backgroundColor: '#0f172a',
                          borderColor: '#1e293b',
                          color: '#f8fafc',
                          fontSize: '12px',
                        }}
                      />
                    </PieChart>
                  </ResponsiveContainer>
                </div>
                <div className="mt-2 flex flex-wrap items-center justify-center gap-x-4 gap-y-1 text-[11px] text-text-secondary">
                  {verdictData.map((entry) => (
                    <span key={entry.name} className="inline-flex items-center gap-1.5">
                      <span
                        className="h-2.5 w-2.5 rounded-full"
                        style={{ backgroundColor: entry.color }}
                        aria-hidden="true"
                      />
                      <span>{entry.name}</span>
                      <span className="font-mono text-text-primary tabular-nums">({entry.value})</span>
                    </span>
                  ))}
                </div>
              </>
            )}
          </CardBody>
        </Card>
      </div>

      <Card>
        <CardHeader className="flex flex-row items-center justify-between">
          <CardTitle>Problem Bank Management</CardTitle>
          <Link
            to="/instructor/problems/new"
            className="text-xs font-medium text-accent hover:underline"
          >
            + Create Problem
          </Link>
        </CardHeader>
        <CardBody className="p-0">
          <div className="overflow-x-auto">
            <table className="w-full border-collapse text-left text-sm">
              <thead>
                <tr className="border-b border-border-subtle bg-surface/80 text-xs font-semibold uppercase tracking-wider text-text-secondary">
                  <th className="w-16 px-5 py-3">ID</th>
                  <th className="px-5 py-3">Title</th>
                  <th className="w-28 px-5 py-3">Difficulty</th>
                  <th className="w-32 px-5 py-3">Submissions</th>
                  <th className="w-28 px-5 py-3">Acceptance</th>
                  <th className="w-40 px-5 py-3 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-border-subtle">
                {problems.map((p) => (
                  <tr key={p.id} className="hover:bg-card-hover/60">
                    <td className="px-5 py-3 font-mono text-xs text-text-muted">#{p.id}</td>
                    <td className="px-5 py-3 font-medium text-text-primary">{p.title}</td>
                    <td className="px-5 py-3">
                      <DifficultyBadge difficulty={p.difficulty} />
                    </td>
                    <td className="px-5 py-3 font-mono text-xs text-text-secondary">
                      {p.totalSubmissions ?? 0}
                    </td>
                    <td className="px-5 py-3 font-mono text-xs text-text-secondary">
                      {p.totalSubmissions > 0 ? `${Number(p.acceptanceRate ?? 0).toFixed(1)}%` : '—'}
                    </td>
                    <td className="px-5 py-3 text-right">
                      <div className="inline-flex items-center gap-1.5">
                        <Link
                          to={`/instructor/problems/${p.id}/edit`}
                          className="inline-flex items-center gap-1 rounded-lg border border-border-subtle bg-surface px-2.5 py-1 text-xs font-medium text-text-primary hover:bg-card-hover"
                        >
                          <Edit3 className="h-3 w-3" />
                          Edit
                        </Link>
                        <button
                          type="button"
                          disabled={deletingId === p.id}
                          onClick={() => handleDeleteProblem(p)}
                          className="inline-flex items-center gap-1 rounded-lg border border-danger/30 bg-danger-muted/30 px-2.5 py-1 text-xs font-medium text-danger hover:bg-danger-muted/60 disabled:opacity-50"
                        >
                          <Trash2 className="h-3 w-3" />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </CardBody>
      </Card>
    </div>
  );
}
