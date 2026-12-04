import { ArrowLeft, Save, Search, Trash2 } from 'lucide-react';
import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { toast } from 'sonner';
import { Card, CardBody, CardHeader, CardTitle } from '../components/Card';
import { ErrorState, LoadingSkeleton } from '../components/StatusState';
import {
  createLab,
  deleteLab,
  getLabById,
  getProblems,
  updateLab,
} from '../services/api';

function toLocalInputValue(isoOrLocal) {
  if (!isoOrLocal) return '';
  return String(isoOrLocal).slice(0, 16);
}

function defaultStartEnd() {
  const now = new Date();
  const end = new Date(now.getTime() + 2 * 60 * 60 * 1000);
  const pad = (n) => String(n).padStart(2, '0');
  const fmt = (d) =>
    `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
  return { start: fmt(now), end: fmt(end) };
}

export default function LabEditor() {
  const { id } = useParams();
  const isEdit = Boolean(id);
  const navigate = useNavigate();
  const [{ start, end }] = useState(() => defaultStartEnd());

  const [problems, setProblems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState(null);
  const [saving, setSaving] = useState(false);
  const [deleting, setDeleting] = useState(false);
  const [problemSearch, setProblemSearch] = useState('');

  const [form, setForm] = useState({
    title: '',
    courseCode: '',
    description: '',
    accessCode: '',
    startTime: start,
    endTime: end,
    allowedLanguages: ['JAVA', 'C', 'PYTHON'],
    hideVerdictsUntilEnd: false,
    selectedProblems: [], // [{ problemId, points }]
  });

  useEffect(() => {
    const controller = new AbortController();
    Promise.all([
      getProblems({ signal: controller.signal }),
      isEdit ? getLabById(id, { signal: controller.signal }) : Promise.resolve(null),
    ])
      .then(([probList, labData]) => {
        if (controller.signal.aborted) return;
        setProblems(Array.isArray(probList) ? probList : []);
        if (labData) {
          setForm({
            title: labData.title || '',
            courseCode: labData.courseCode || '',
            description: labData.description || '',
            accessCode: labData.accessCode || '',
            startTime: toLocalInputValue(labData.startTime),
            endTime: toLocalInputValue(labData.endTime),
            allowedLanguages: labData.allowedLanguages || ['JAVA', 'C', 'PYTHON'],
            hideVerdictsUntilEnd: Boolean(labData.hideVerdictsUntilEnd),
            selectedProblems: (labData.problems || []).map((p) => ({
              problemId: p.problemId,
              points: p.points ?? 100,
            })),
          });
        }
      })
      .catch((err) => {
        if (err?.name !== 'AbortError') {
          setLoadError(err?.message || 'Failed to load lab editor');
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false);
      });
    return () => controller.abort();
  }, [id, isEdit]);

  const toggleLanguage = (lang) => {
    setForm((f) => {
      const exists = f.allowedLanguages.includes(lang);
      const next = exists
        ? f.allowedLanguages.filter((l) => l !== lang)
        : [...f.allowedLanguages, lang];
      return { ...f, allowedLanguages: next.length > 0 ? next : [lang] };
    });
  };

  const toggleProblem = (problemId) => {
    setForm((f) => {
      const exists = f.selectedProblems.some((p) => p.problemId === problemId);
      return {
        ...f,
        selectedProblems: exists
          ? f.selectedProblems.filter((p) => p.problemId !== problemId)
          : [...f.selectedProblems, { problemId, points: 100 }],
      };
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!form.title.trim()) {
      toast.error('Lab title is required');
      return;
    }
    if (!form.startTime || !form.endTime || new Date(form.endTime) <= new Date(form.startTime)) {
      toast.error('Lab end time must be after start time');
      return;
    }
    if (form.selectedProblems.length === 0) {
      toast.error('Select at least one problem for this lab');
      return;
    }
    const invalidPoints = form.selectedProblems.some((sp) => {
      const pts = Number(sp.points);
      return !Number.isInteger(pts) || pts <= 0 || pts > 10000;
    });
    if (invalidPoints) {
      toast.error('Problem points must be an integer between 1 and 10000');
      return;
    }
    setSaving(true);
    try {
      const payload = {
        title: form.title.trim(),
        courseCode: form.courseCode.trim(),
        description: form.description.trim(),
        accessCode: form.accessCode.trim(),
        startTime: form.startTime.length === 16 ? `${form.startTime}:00` : form.startTime,
        endTime: form.endTime.length === 16 ? `${form.endTime}:00` : form.endTime,
        allowedLanguages: form.allowedLanguages,
        hideVerdictsUntilEnd: form.hideVerdictsUntilEnd,
        problems: form.selectedProblems.map((sp) => ({
          problemId: sp.problemId,
          points: Number(sp.points),
        })),
      };
      if (isEdit) {
        await updateLab(id, payload);
        toast.success('Lab updated');
        navigate(`/labs/${id}`);
      } else {
        const created = await createLab(payload);
        toast.success(`Created lab "${created.title}"`);
        navigate(`/labs/${created.id}`);
      }
    } catch (err) {
      toast.error(err?.message || 'Failed to save lab');
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async () => {
    if (!isEdit || deleting || !window.confirm('Delete this lab session?')) return;
    setDeleting(true);
    try {
      await deleteLab(id);
      toast.success('Lab deleted');
      navigate('/labs', { replace: true });
    } catch (err) {
      toast.error(err?.message || 'Failed to delete lab');
    } finally {
      setDeleting(false);
    }
  };

  if (loading) return <LoadingSkeleton lines={7} />;
  if (loadError) return <ErrorState title="Could not load lab editor" message={loadError} />;

  return (
    <form onSubmit={handleSubmit} className="mx-auto max-w-5xl space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex items-center gap-3">
          <Link
            to="/labs"
            className="inline-flex items-center gap-1.5 rounded-lg border border-border-subtle bg-card px-3 py-1.5 text-xs font-medium text-text-secondary hover:text-text-primary"
          >
            <ArrowLeft className="h-3.5 w-3.5" />
            Coding Labs
          </Link>
          <h2 className="text-lg font-semibold text-text-primary">
            {isEdit ? `Edit Lab #${id}` : 'Schedule Timed Coding Lab'}
          </h2>
        </div>

        <div className="flex items-center gap-2">
          {isEdit ? (
            <button
              type="button"
              onClick={handleDelete}
              disabled={deleting || saving}
              className="inline-flex items-center gap-1.5 rounded-lg border border-danger/30 bg-danger-muted/30 px-3 py-2 text-xs font-medium text-danger hover:bg-danger-muted/60 disabled:opacity-60"
            >
              <Trash2 className="h-3.5 w-3.5" />
              {deleting ? 'Deleting...' : 'Delete'}
            </button>
          ) : null}
          <button
            type="submit"
            disabled={saving}
            className="inline-flex items-center gap-1.5 rounded-lg bg-accent px-4 py-2 text-xs font-semibold text-white hover:bg-accent-hover disabled:opacity-60"
          >
            <Save className="h-3.5 w-3.5" />
            {saving ? 'Saving...' : isEdit ? 'Save Lab' : 'Publish Lab'}
          </button>
        </div>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>Schedule &amp; Access Controls</CardTitle>
        </CardHeader>
        <CardBody className="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <div>
            <label className="mb-1 block text-xs font-medium text-text-secondary">Lab Title</label>
            <input
              type="text"
              required
              value={form.title}
              onChange={(e) => setForm((f) => ({ ...f, title: e.target.value }))}
              placeholder="CS201 Lab 4: Graph Traversals"
              className="h-9 w-full rounded-lg border border-border-subtle bg-canvas px-3 text-sm text-text-primary focus:border-accent focus:outline-none"
            />
          </div>

          <div>
            <label className="mb-1 block text-xs font-medium text-text-secondary">Course / Section Code</label>
            <input
              type="text"
              value={form.courseCode}
              onChange={(e) => setForm((f) => ({ ...f, courseCode: e.target.value }))}
              placeholder="CS201-SEC-A"
              className="h-9 w-full rounded-lg border border-border-subtle bg-canvas px-3 font-mono text-xs text-text-primary focus:border-accent focus:outline-none"
            />
          </div>

          <div>
            <label className="mb-1 block text-xs font-medium text-text-secondary">Start Time</label>
            <input
              type="datetime-local"
              required
              value={form.startTime}
              onChange={(e) => setForm((f) => ({ ...f, startTime: e.target.value }))}
              className="h-9 w-full rounded-lg border border-border-subtle bg-canvas px-3 text-xs text-text-primary"
            />
          </div>

          <div>
            <label className="mb-1 block text-xs font-medium text-text-secondary">End Time</label>
            <input
              type="datetime-local"
              required
              value={form.endTime}
              onChange={(e) => setForm((f) => ({ ...f, endTime: e.target.value }))}
              className="h-9 w-full rounded-lg border border-border-subtle bg-canvas px-3 text-xs text-text-primary"
            />
          </div>

          <div>
            <label className="mb-1 block text-xs font-medium text-text-secondary">
              Access Code (optional — leave blank for open class lab)
            </label>
            <input
              type="text"
              value={form.accessCode}
              onChange={(e) => setForm((f) => ({ ...f, accessCode: e.target.value }))}
              placeholder="LAB-2026"
              className="h-9 w-full rounded-lg border border-border-subtle bg-canvas px-3 font-mono text-xs text-text-primary"
            />
          </div>

          <div className="space-y-2">
            <span className="block text-xs font-medium text-text-secondary">Allowed Languages</span>
            <div className="flex flex-wrap items-center gap-2">
              {['JAVA', 'C', 'PYTHON'].map((lang) => (
                <button
                  key={lang}
                  type="button"
                  onClick={() => toggleLanguage(lang)}
                  className={`rounded-lg border px-3 py-1.5 text-xs font-medium ${
                    form.allowedLanguages.includes(lang)
                      ? 'border-accent bg-accent-muted text-accent'
                      : 'border-border-subtle bg-surface text-text-secondary'
                  }`}
                >
                  {lang}
                </button>
              ))}
            </div>
          </div>

          <div className="sm:col-span-2">
            <label className="inline-flex cursor-pointer items-center gap-2 text-xs text-text-primary">
              <input
                type="checkbox"
                checked={form.hideVerdictsUntilEnd}
                onChange={(e) =>
                  setForm((f) => ({ ...f, hideVerdictsUntilEnd: e.target.checked }))
                }
                className="accent-accent"
              />
              <span>Exam Mode: mask final verdicts from students until the lab window ends</span>
            </label>
          </div>

          <div className="sm:col-span-2">
            <label className="mb-1 block text-xs font-medium text-text-secondary">Instructions</label>
            <textarea
              rows={3}
              value={form.description}
              onChange={(e) => setForm((f) => ({ ...f, description: e.target.value }))}
              placeholder="Lab rules, permitted references, and grading weights..."
              className="w-full rounded-lg border border-border-subtle bg-canvas p-3 text-xs text-text-primary focus:border-accent focus:outline-none"
            />
          </div>
        </CardBody>
      </Card>

      <Card>
        <CardHeader className="flex flex-wrap items-center justify-between gap-3">
          <CardTitle>Assign Problems ({form.selectedProblems.length} selected)</CardTitle>
          <div className="relative w-full sm:w-64">
            <Search className="pointer-events-none absolute top-1/2 left-2.5 h-3.5 w-3.5 -translate-y-1/2 text-text-muted" />
            <input
              type="search"
              value={problemSearch}
              onChange={(e) => setProblemSearch(e.target.value)}
              placeholder="Filter problems by title or #id..."
              className="h-8 w-full rounded-lg border border-border-subtle bg-canvas pr-3 pl-8 text-xs text-text-primary placeholder:text-text-muted focus:border-accent focus:outline-none"
            />
          </div>
        </CardHeader>
        <CardBody className="max-h-80 space-y-2 overflow-y-auto">
          {problems
            .filter((p) => {
              const q = problemSearch.trim().toLowerCase();
              if (!q) return true;
              return (
                String(p.id).includes(q) ||
                String(p.title || '').toLowerCase().includes(q)
              );
            })
            .map((p) => {
            const selected = form.selectedProblems.find((sp) => sp.problemId === p.id);
            return (
              <div
                key={p.id}
                className={`flex items-center justify-between gap-3 rounded-lg border p-2.5 text-xs ${
                  selected
                    ? 'border-accent bg-accent-muted/20'
                    : 'border-border-subtle bg-surface/60'
                }`}
              >
                <label className="flex flex-1 cursor-pointer items-center gap-2.5">
                  <input
                    type="checkbox"
                    checked={Boolean(selected)}
                    onChange={() => toggleProblem(p.id)}
                    className="accent-accent"
                  />
                  <span className="font-mono text-text-muted">#{p.id}</span>
                  <span className="font-medium text-text-primary">{p.title}</span>
                  <span className="rounded bg-canvas px-1.5 py-0.5 text-[10px] text-text-secondary">
                    {p.problemType || 'STANDARD'}
                  </span>
                </label>

                {selected ? (
                  <div className="flex items-center gap-1.5">
                    <span className="text-[11px] text-text-secondary">Pts:</span>
                    <input
                      type="number"
                      min="1"
                      max="10000"
                      value={selected.points}
                      onChange={(e) =>
                        setForm((f) => ({
                          ...f,
                          selectedProblems: f.selectedProblems.map((sp) =>
                            sp.problemId === p.id
                              ? { ...sp, points: e.target.value }
                              : sp
                          ),
                        }))
                      }
                      className="h-7 w-20 rounded border border-border-subtle bg-canvas px-2 font-mono text-xs text-text-primary"
                    />
                  </div>
                ) : null}
              </div>
            );
          })}
        </CardBody>
      </Card>
    </form>
  );
}
