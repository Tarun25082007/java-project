import {
  Activity,
  ArrowRight,
  BarChart3,
  ChevronLeft,
  ChevronRight,
  Edit3,
  FilePlus2,
  FlaskConical,
  GitCompareArrows,
  Layers,
  ListChecks,
  RefreshCw,
  Search,
  Trash2,
} from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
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
import DarkSelect from '../components/DarkSelect';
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

const PAGE_SIZE = 12;

export default function InstructorDashboard() {
  const [analytics, setAnalytics] = useState(null);
  const [problems, setProblems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [deletingId, setDeletingId] = useState(null);
  const [error, setError] = useState(null);
  const [reloadTick, setReloadTick] = useState(0);

  const [activeTab, setActiveTab] = useState('overview');
  const [searchQuery, setSearchQuery] = useState('');
  const [difficultyFilter, setDifficultyFilter] = useState('ALL');
  const [page, setPage] = useState(1);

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

  const filteredProblems = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return problems.filter((p) => {
      if (difficultyFilter !== 'ALL' && p.difficulty !== difficultyFilter) {
        return false;
      }
      if (!q) return true;
      return (
        String(p.id).includes(q) ||
        (p.title && p.title.toLowerCase().includes(q))
      );
    });
  }, [problems, searchQuery, difficultyFilter]);

  const totalPages = Math.max(1, Math.ceil(filteredProblems.length / PAGE_SIZE));
  const currentPage = Math.min(page, totalPages);
  const paginatedProblems = filteredProblems.slice(
    (currentPage - 1) * PAGE_SIZE,
    currentPage * PAGE_SIZE
  );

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

  const problemStatsData = (analytics?.problemStats || []).slice(0, 8).map((item) => ({
    ...item,
    shortTitle: item.title?.length > 14 ? `${item.title.slice(0, 14)}…` : item.title,
  }));
  const judgeMetrics = analytics?.judgeMetrics;

  return (
    <div className="mx-auto max-w-6xl space-y-6">
      <div className="flex flex-col gap-3 border-b border-border-subtle pb-5 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h2 className="text-xl font-bold tracking-tight text-text-primary">Instructor Hub</h2>
          <p className="mt-1 text-sm text-text-secondary">
            Manage problems, schedule timed labs, and monitor submissions and integrity.
          </p>
        </div>

        <button
          type="button"
          onClick={loadDashboard}
          className="inline-flex w-fit items-center gap-1.5 rounded-xl border border-border-subtle bg-surface px-3.5 py-2 text-xs font-medium text-text-secondary transition-colors hover:bg-card hover:text-text-primary"
        >
          <RefreshCw className="h-3.5 w-3.5" />
          Refresh Data
        </button>
      </div>

      <section aria-label="Instructor workflows" className="grid grid-cols-1 gap-4 md:grid-cols-3">
        <Link
          to="/instructor/problems/new"
          className="group flex items-start justify-between gap-3 rounded-xl border border-border-subtle bg-surface p-4 transition-colors hover:border-accent/50 hover:bg-card"
        >
          <div className="flex items-start gap-3">
            <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-lg bg-accent-muted text-accent">
              <FilePlus2 className="h-4 w-4" />
            </div>
            <div>
              <p className="text-sm font-semibold text-text-primary">Author Problem</p>
              <p className="mt-0.5 text-xs text-text-secondary">
                Create coding, debugging, or partial problems with test cases.
              </p>
            </div>
          </div>
          <ArrowRight className="mt-1 h-4 w-4 shrink-0 text-text-muted transition-transform group-hover:translate-x-0.5 group-hover:text-accent" />
        </Link>

        <Link
          to="/instructor/labs/new"
          className="group flex items-start justify-between gap-3 rounded-xl border border-border-subtle bg-surface p-4 transition-colors hover:border-accent/50 hover:bg-card"
        >
          <div className="flex items-start gap-3">
            <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-lg bg-accent-muted text-accent">
              <FlaskConical className="h-4 w-4" />
            </div>
            <div>
              <p className="text-sm font-semibold text-text-primary">Schedule Lab</p>
              <p className="mt-0.5 text-xs text-text-secondary">
                Set up timed lab sessions, access codes, and exam mode.
              </p>
            </div>
          </div>
          <ArrowRight className="mt-1 h-4 w-4 shrink-0 text-text-muted transition-transform group-hover:translate-x-0.5 group-hover:text-accent" />
        </Link>

        <Link
          to="/instructor/plagiarism"
          className="group flex items-start justify-between gap-3 rounded-xl border border-border-subtle bg-surface p-4 transition-colors hover:border-accent/50 hover:bg-card"
        >
          <div className="flex items-start gap-3">
            <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-lg bg-accent-muted text-accent">
              <GitCompareArrows className="h-4 w-4" />
            </div>
            <div>
              <p className="text-sm font-semibold text-text-primary">Plagiarism Lab</p>
              <p className="mt-0.5 text-xs text-text-secondary">
                Inspect code similarity, collusion clusters, and risk scores.
              </p>
            </div>
          </div>
          <ArrowRight className="mt-1 h-4 w-4 shrink-0 text-text-muted transition-transform group-hover:translate-x-0.5 group-hover:text-accent" />
        </Link>
      </section>

      <div className="grid grid-cols-2 gap-4 lg:grid-cols-4">
        <Card>
          <CardBody className="space-y-1.5 p-5">
            <p className="text-xs font-medium text-text-secondary">Total Problems</p>
            <p className="font-mono text-2xl font-bold text-text-primary tabular-nums">
              {analytics?.totalProblems ?? 0}
            </p>
          </CardBody>
        </Card>
        <Card>
          <CardBody className="space-y-1.5 p-5">
            <p className="text-xs font-medium text-text-secondary">Total Submissions</p>
            <p className="font-mono text-2xl font-bold text-text-primary tabular-nums">
              {analytics?.totalSubmissions ?? 0}
            </p>
          </CardBody>
        </Card>
        <Card>
          <CardBody className="space-y-1.5 p-5">
            <p className="text-xs font-medium text-text-secondary">Acceptance Rate</p>
            <p className="font-mono text-2xl font-bold text-success tabular-nums">
              {Number(analytics?.overallAcceptanceRate ?? 0).toFixed(1)}%
            </p>
          </CardBody>
        </Card>
        <Card>
          <CardBody className="space-y-1.5 p-5">
            <p className="flex items-center gap-1.5 text-xs font-medium text-text-secondary">
              <Activity className="h-3.5 w-3.5 text-accent" />
              Judge Queue
            </p>
            <p className="font-mono text-2xl font-bold text-text-primary tabular-nums">
              {judgeMetrics?.activeJobs ?? 0}
              <span className="text-sm font-normal text-text-muted"> active</span>
              {' · '}
              {judgeMetrics?.queuedJobs ?? 0}
              <span className="text-sm font-normal text-text-muted"> queued</span>
            </p>
          </CardBody>
        </Card>
      </div>

      <div className="flex items-center gap-1 rounded-xl border border-border-subtle bg-surface p-1 w-fit">
        <button
          type="button"
          onClick={() => setActiveTab('overview')}
          className={`inline-flex items-center gap-2 rounded-lg px-4 py-2 text-xs font-semibold transition-colors ${
            activeTab === 'overview'
              ? 'bg-accent text-white shadow-sm'
              : 'text-text-secondary hover:text-text-primary'
          }`}
        >
          <BarChart3 className="h-3.5 w-3.5" />
          Analytics Overview
        </button>
        <button
          type="button"
          onClick={() => setActiveTab('problems')}
          className={`inline-flex items-center gap-2 rounded-lg px-4 py-2 text-xs font-semibold transition-colors ${
            activeTab === 'problems'
              ? 'bg-accent text-white shadow-sm'
              : 'text-text-secondary hover:text-text-primary'
          }`}
        >
          <ListChecks className="h-3.5 w-3.5" />
          Problem Bank
          <span
            className={`rounded-full px-2 py-0.5 font-mono text-[11px] ${
              activeTab === 'problems' ? 'bg-white/20 text-white' : 'bg-canvas text-text-secondary'
            }`}
          >
            {problems.length}
          </span>
        </button>
      </div>

      {activeTab === 'overview' ? (
        <div className="grid grid-cols-1 gap-5 lg:grid-cols-2">
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <BarChart3 className="h-4 w-4 text-accent" />
                Acceptance Rate by Problem (%)
              </CardTitle>
            </CardHeader>
            <CardBody className="h-72">
              {problemStatsData.length === 0 ? (
                <div className="flex h-full items-center justify-center text-xs text-text-secondary">
                  No problem submission data yet.
                </div>
              ) : (
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={problemStatsData} margin={{ top: 8, right: 12, left: -12, bottom: 8 }}>
                    <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
                    <XAxis dataKey="shortTitle" tick={{ fill: '#94a3b8', fontSize: 11 }} />
                    <YAxis domain={[0, 100]} tick={{ fill: '#94a3b8', fontSize: 11 }} />
                    <Tooltip
                      labelFormatter={(_, payload) => payload?.[0]?.payload?.title || ''}
                      contentStyle={{
                        backgroundColor: '#0f172a',
                        borderColor: '#1e293b',
                        color: '#f8fafc',
                        fontSize: '12px',
                        borderRadius: '8px',
                      }}
                    />
                    <Bar dataKey="acceptanceRate" name="Acceptance %" fill="#3b82f6" radius={[4, 4, 0, 0]} />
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
            <CardBody className="flex h-72 flex-col">
              {verdictData.length === 0 ? (
                <div className="flex h-full items-center justify-center text-xs text-text-secondary">
                  No submissions recorded yet.
                </div>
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
                          innerRadius={48}
                          outerRadius={80}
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
                            borderRadius: '8px',
                          }}
                        />
                      </PieChart>
                    </ResponsiveContainer>
                  </div>
                  <div className="mt-2 flex flex-wrap items-center justify-center gap-x-4 gap-y-1.5 text-xs text-text-secondary">
                    {verdictData.map((entry) => (
                      <span key={entry.name} className="inline-flex items-center gap-1.5">
                        <span
                          className="h-2.5 w-2.5 rounded-full"
                          style={{ backgroundColor: entry.color }}
                          aria-hidden="true"
                        />
                        <span>{entry.name.replaceAll('_', ' ')}</span>
                        <span className="font-mono text-text-primary tabular-nums">({entry.value})</span>
                      </span>
                    ))}
                  </div>
                </>
              )}
            </CardBody>
          </Card>
        </div>
      ) : (
        <Card>
          <CardHeader className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
            <div>
              <CardTitle>Problem Bank Management</CardTitle>
              <p className="mt-0.5 text-xs text-text-secondary">
                Showing {paginatedProblems.length} of {filteredProblems.length} matching problems
              </p>
            </div>
            <div className="flex flex-wrap items-center gap-2">
              <div className="relative">
                <Search className="pointer-events-none absolute top-1/2 left-2.5 h-3.5 w-3.5 -translate-y-1/2 text-text-muted" />
                <input
                  type="text"
                  value={searchQuery}
                  onChange={(e) => {
                    setSearchQuery(e.target.value);
                    setPage(1);
                  }}
                  placeholder="Search by title or #id..."
                  className="h-8 w-52 rounded-lg border border-border-subtle bg-canvas pr-3 pl-8 text-xs text-text-primary placeholder:text-text-muted focus:border-accent focus:outline-none"
                />
              </div>
              <DarkSelect
                value={difficultyFilter}
                onChange={(val) => {
                  setDifficultyFilter(val);
                  setPage(1);
                }}
                ariaLabel="Filter by difficulty"
                options={[
                  { value: 'ALL', label: 'All Difficulties' },
                  { value: 'EASY', label: 'Easy' },
                  { value: 'MEDIUM', label: 'Medium' },
                  { value: 'HARD', label: 'Hard' },
                ]}
              />
            </div>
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
                  {paginatedProblems.length === 0 ? (
                    <tr>
                      <td colSpan={6} className="px-5 py-8 text-center text-xs text-text-secondary">
                        No problems match your search or filter.
                      </td>
                    </tr>
                  ) : (
                    paginatedProblems.map((p) => (
                      <tr key={p.id} className="transition-colors hover:bg-card-hover/60">
                        <td className="px-5 py-3.5 font-mono text-xs text-text-muted">#{p.id}</td>
                        <td className="px-5 py-3.5 font-medium text-text-primary">{p.title}</td>
                        <td className="px-5 py-3.5">
                          <DifficultyBadge difficulty={p.difficulty} />
                        </td>
                        <td className="px-5 py-3.5 font-mono text-xs text-text-secondary">
                          {p.totalSubmissions ?? 0}
                        </td>
                        <td className="px-5 py-3.5 font-mono text-xs text-text-secondary">
                          {p.totalSubmissions > 0 ? `${Number(p.acceptanceRate ?? 0).toFixed(1)}%` : '—'}
                        </td>
                        <td className="px-5 py-3.5 text-right">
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
                              aria-label={`Delete ${p.title}`}
                              className="inline-flex items-center gap-1 rounded-lg border border-danger/30 bg-danger-muted/30 px-2.5 py-1 text-xs font-medium text-danger hover:bg-danger-muted/60 disabled:opacity-50"
                            >
                              <Trash2 className="h-3 w-3" />
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>

            {totalPages > 1 ? (
              <div className="flex items-center justify-between border-t border-border-subtle px-5 py-3 text-xs text-text-secondary">
                <span>
                  Page {currentPage} of {totalPages}
                </span>
                <div className="flex items-center gap-1.5">
                  <button
                    type="button"
                    disabled={currentPage <= 1}
                    onClick={() => setPage((p) => Math.max(1, p - 1))}
                    className="inline-flex items-center gap-1 rounded-lg border border-border-subtle bg-canvas px-2.5 py-1 text-xs font-medium text-text-primary hover:bg-card disabled:opacity-40"
                  >
                    <ChevronLeft className="h-3.5 w-3.5" />
                    Prev
                  </button>
                  <button
                    type="button"
                    disabled={currentPage >= totalPages}
                    onClick={() => setPage((p) => Math.min(totalPages, p + 1))}
                    className="inline-flex items-center gap-1 rounded-lg border border-border-subtle bg-canvas px-2.5 py-1 text-xs font-medium text-text-primary hover:bg-card disabled:opacity-40"
                  >
                    Next
                    <ChevronRight className="h-3.5 w-3.5" />
                  </button>
                </div>
              </div>
            ) : null}
          </CardBody>
        </Card>
      )}
    </div>
  );
}
