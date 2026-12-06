import 'katex/dist/katex.min.css';
import { ArrowLeft, Plus, Save, Trash2 } from 'lucide-react';
import { useEffect, useState } from 'react';
import ReactMarkdown from 'react-markdown';
import { Link, useNavigate, useParams } from 'react-router-dom';
import rehypeKatex from 'rehype-katex';
import remarkGfm from 'remark-gfm';
import remarkMath from 'remark-math';
import { toast } from 'sonner';
import { Card, CardBody, CardHeader, CardTitle } from '../components/Card';
import DarkSelect from '../components/DarkSelect';
import { ErrorState, LoadingSkeleton } from '../components/StatusState';
import {
  createProblem,
  deleteProblem,
  getAdminProblemById,
  updateProblem,
} from '../services/api';
import { CODE_TEMPLATES } from '../utils/codeTemplates';

export default function ProblemEditor() {
  const { id } = useParams();
  const isEdit = Boolean(id);
  const navigate = useNavigate();

  const [loading, setLoading] = useState(isEdit);
  const [loadError, setLoadError] = useState(null);
  const [reloadTick, setReloadTick] = useState(0);
  const [saving, setSaving] = useState(false);
  const [deleting, setDeleting] = useState(false);
  const [previewMode, setPreviewMode] = useState(false);
  const [activeStarterLang, setActiveStarterLang] = useState('JAVA');

  const [form, setForm] = useState({
    title: '',
    description: '',
    difficulty: 'EASY',
    problemType: 'STANDARD',
    timeLimitMs: 2000,
    memoryLimitMb: 256,
    tagsText: '',
    constraints: '',
    starterCode: { ...CODE_TEMPLATES },
    harnessCode: { JAVA: '', C: '', PYTHON: '' },
    testCases: [{ id: null, input: '', expectedOutput: '', sample: true }],
  });

  useEffect(() => {
    if (!isEdit) return;
    const controller = new AbortController();
    getAdminProblemById(id, { signal: controller.signal })
      .then((data) => {
        if (controller.signal.aborted) return;
        setForm({
          title: data.title || '',
          description: data.description || '',
          difficulty: data.difficulty || 'EASY',
          problemType: data.problemType || 'STANDARD',
          timeLimitMs: data.timeLimitMs ?? 2000,
          memoryLimitMb: data.memoryLimitMb ?? 256,
          tagsText: Array.isArray(data.tags) ? data.tags.join(', ') : '',
          constraints: data.constraints || '',
          starterCode: { ...CODE_TEMPLATES, ...(data.starterCode || {}) },
          harnessCode: { JAVA: '', C: '', PYTHON: '', ...(data.harnessCode || {}) },
          testCases:
            Array.isArray(data.testCases) && data.testCases.length > 0
              ? data.testCases
              : [{ id: null, input: '', expectedOutput: '', sample: true }],
        });
      })
      .catch((err) => {
        if (err?.name === 'AbortError' || controller.signal.aborted) return;
        const message = err?.message || 'Failed to load problem details';
        setLoadError(message);
        toast.error(message);
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false);
      });
    return () => controller.abort();
  }, [id, isEdit, reloadTick]);

  const handleAddTestCase = () => {
    setForm((f) => ({
      ...f,
      testCases: [...f.testCases, { id: null, input: '', expectedOutput: '', sample: false }],
    }));
  };

  const handleRemoveTestCase = (index) => {
    setForm((f) => ({
      ...f,
      testCases: f.testCases.filter((_, idx) => idx !== index),
    }));
  };

  const handleTestCaseChange = (index, field, value) => {
    setForm((f) => ({
      ...f,
      testCases: f.testCases.map((tc, idx) => (idx === index ? { ...tc, [field]: value } : tc)),
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!form.title.trim() || !form.description.trim()) {
      toast.error('Problem title and description are required');
      return;
    }
    if (
      form.testCases.length === 0 ||
      form.testCases.some(
        (tc) =>
          tc.input == null ||
          tc.expectedOutput == null ||
          (!String(tc.input).trim() && !String(tc.expectedOutput).trim())
      )
    ) {
      toast.error('Each test case must have input or expected output');
      return;
    }
    setSaving(true);
    try {
      const payload = {
        title: form.title.trim(),
        description: form.description,
        difficulty: form.difficulty,
        problemType: form.problemType,
        timeLimitMs: Number(form.timeLimitMs),
        memoryLimitMb: Number(form.memoryLimitMb),
        tags: form.tagsText
          .split(',')
          .map((t) => t.trim())
          .filter(Boolean),
        constraints: form.constraints,
        starterCode: form.starterCode,
        harnessCode: form.problemType === 'STANDARD' ? {} : form.harnessCode,
        testCases: form.testCases.map((tc) => ({
          ...(tc.id ? { id: tc.id } : {}),
          input: tc.input,
          expectedOutput: tc.expectedOutput,
          sample: Boolean(tc.sample),
        })),
      };

      if (isEdit) {
        await updateProblem(id, payload);
        toast.success('Problem updated');
      } else {
        const created = await createProblem(payload);
        toast.success(`Created problem #${created.id}`);
        navigate(`/instructor/problems/${created.id}/edit`, { replace: true });
      }
    } catch (err) {
      toast.error(err?.message || 'Failed to save problem');
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async () => {
    if (!isEdit || deleting) return;
    if (!window.confirm('Delete this problem permanently?')) return;
    setDeleting(true);
    try {
      await deleteProblem(id);
      toast.success('Problem deleted');
      navigate('/instructor', { replace: true });
    } catch (err) {
      toast.error(err?.message || 'Delete failed');
    } finally {
      setDeleting(false);
    }
  };

  if (loading) {
    return <LoadingSkeleton lines={8} />;
  }

  if (loadError) {
    return (
      <div className="mx-auto max-w-3xl py-8">
        <ErrorState
          title="Unable to load problem"
          message={loadError}
          onRetry={() => {
            setLoading(true);
            setLoadError(null);
            setReloadTick((t) => t + 1);
          }}
        />
      </div>
    );
  }

  return (
    <form onSubmit={handleSubmit} className="mx-auto max-w-5xl space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex items-center gap-3">
          <Link
            to="/instructor"
            className="inline-flex items-center gap-1.5 rounded-lg border border-border-subtle bg-card px-3 py-1.5 text-xs font-medium text-text-secondary hover:text-text-primary"
          >
            <ArrowLeft className="h-3.5 w-3.5" />
            Instructor Hub
          </Link>
          <h2 className="text-lg font-semibold text-text-primary">
            {isEdit ? `Edit Problem #${id}` : 'Create New Problem'}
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
            {saving ? 'Saving...' : isEdit ? 'Save Changes' : 'Publish Problem'}
          </button>
        </div>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>Problem Metadata</CardTitle>
        </CardHeader>
        <CardBody className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
          <div className="sm:col-span-2">
            <label className="mb-1 block text-xs font-medium text-text-secondary">Title</label>
            <input
              type="text"
              required
              value={form.title}
              onChange={(e) => setForm((f) => ({ ...f, title: e.target.value }))}
              className="h-9 w-full rounded-lg border border-border-subtle bg-canvas px-3 text-sm text-text-primary focus:border-accent focus:outline-none"
            />
          </div>

          <div>
            <label className="mb-1 block text-xs font-medium text-text-secondary">Difficulty</label>
            <DarkSelect
              value={form.difficulty}
              onChange={(val) => setForm((f) => ({ ...f, difficulty: val }))}
              ariaLabel="Difficulty"
              className="w-full"
              buttonClassName="h-9 w-full"
              options={[
                { value: 'EASY', label: 'EASY' },
                { value: 'MEDIUM', label: 'MEDIUM' },
                { value: 'HARD', label: 'HARD' },
              ]}
            />
          </div>

          <div>
            <label className="mb-1 block text-xs font-medium text-text-secondary">Problem Mode</label>
            <DarkSelect
              value={form.problemType}
              onChange={(val) => setForm((f) => ({ ...f, problemType: val }))}
              ariaLabel="Problem Mode"
              className="w-full"
              buttonClassName="h-9 w-full"
              options={[
                { value: 'STANDARD', label: 'STANDARD (stdin/stdout)' },
                { value: 'DEBUGGING', label: 'DEBUGGING (Bug-fix lab)' },
                { value: 'PARTIAL', label: 'PARTIAL (Implement skeleton)' },
              ]}
            />
          </div>

          <div>
            <label className="mb-1 block text-xs font-medium text-text-secondary">Tags (comma-separated)</label>
            <input
              type="text"
              value={form.tagsText}
              onChange={(e) => setForm((f) => ({ ...f, tagsText: e.target.value }))}
              placeholder="arrays, dp, graphs"
              className="h-9 w-full rounded-lg border border-border-subtle bg-canvas px-3 text-xs text-text-primary focus:border-accent focus:outline-none"
            />
          </div>

          <div>
            <label className="mb-1 block text-xs font-medium text-text-secondary">Time Limit (ms)</label>
            <input
              type="number"
              min="100"
              max="15000"
              value={form.timeLimitMs}
              onChange={(e) => setForm((f) => ({ ...f, timeLimitMs: e.target.value }))}
              className="h-9 w-full rounded-lg border border-border-subtle bg-canvas px-3 text-xs text-text-primary"
            />
          </div>

          <div>
            <label className="mb-1 block text-xs font-medium text-text-secondary">Memory Limit (MB)</label>
            <input
              type="number"
              min="32"
              max="1024"
              value={form.memoryLimitMb}
              onChange={(e) => setForm((f) => ({ ...f, memoryLimitMb: e.target.value }))}
              className="h-9 w-full rounded-lg border border-border-subtle bg-canvas px-3 text-xs text-text-primary"
            />
          </div>

          <div className="sm:col-span-2">
            <label className="mb-1 block text-xs font-medium text-text-secondary">Constraints (Markdown / KaTeX)</label>
            <input
              type="text"
              value={form.constraints}
              onChange={(e) => setForm((f) => ({ ...f, constraints: e.target.value }))}
              placeholder="- $1 \le n \le 10^5$"
              className="h-9 w-full rounded-lg border border-border-subtle bg-canvas px-3 font-mono text-xs text-text-primary"
            />
          </div>
        </CardBody>
      </Card>

      <Card>
        <CardHeader className="flex flex-row items-center justify-between">
          <CardTitle>Statement (Markdown + KaTeX)</CardTitle>
          <button
            type="button"
            onClick={() => setPreviewMode((p) => !p)}
            className="rounded-lg border border-border-subtle bg-surface px-2.5 py-1 text-xs font-medium text-text-primary hover:bg-card-hover"
          >
            {previewMode ? 'Edit Markdown' : 'Preview'}
          </button>
        </CardHeader>
        <CardBody>
          {previewMode ? (
            <div className="prose prose-invert min-h-40 max-w-none rounded-lg border border-border-subtle bg-canvas p-4 text-sm">
              <ReactMarkdown remarkPlugins={[remarkGfm, remarkMath]} rehypePlugins={[rehypeKatex]}>
                {form.description}
              </ReactMarkdown>
            </div>
          ) : (
            <textarea
              required
              rows={8}
              value={form.description}
              onChange={(e) => setForm((f) => ({ ...f, description: e.target.value }))}
              placeholder="Write the problem statement using Markdown and $KaTeX$ math..."
              className="w-full rounded-lg border border-border-subtle bg-canvas p-3 font-mono text-xs text-text-primary focus:border-accent focus:outline-none"
            />
          )}
        </CardBody>
      </Card>

      <Card>
        <CardHeader className="flex flex-row items-center justify-between">
          <CardTitle>Starter Templates</CardTitle>
          <div className="flex gap-1">
            {['JAVA', 'C', 'PYTHON'].map((lang) => (
              <button
                key={lang}
                type="button"
                onClick={() => setActiveStarterLang(lang)}
                className={`rounded-md px-2.5 py-1 text-xs font-medium ${
                  activeStarterLang === lang
                    ? 'bg-accent text-white'
                    : 'bg-surface text-text-secondary hover:text-text-primary'
                }`}
              >
                {lang}
              </button>
            ))}
          </div>
        </CardHeader>
        <CardBody>
          <textarea
            rows={7}
            value={form.starterCode[activeStarterLang] || ''}
            onChange={(e) =>
              setForm((f) => ({
                ...f,
                starterCode: { ...f.starterCode, [activeStarterLang]: e.target.value },
              }))
            }
            className="w-full rounded-lg border border-border-subtle bg-canvas p-3 font-mono text-xs text-text-primary focus:border-accent focus:outline-none"
          />
        </CardBody>
      </Card>

      {form.problemType !== 'STANDARD' ? (
        <Card>
          <CardHeader className="flex flex-row items-center justify-between">
            <div>
              <CardTitle>Hidden Evaluation Harness ({activeStarterLang})</CardTitle>
              <p className="mt-0.5 text-xs text-text-secondary">
                Compiles alongside student code (`Solution.java` / `solution.c` / `solution.py`) without being exposed to students.
              </p>
            </div>
          </CardHeader>
          <CardBody>
            <textarea
              rows={7}
              value={form.harnessCode[activeStarterLang] || ''}
              onChange={(e) =>
                setForm((f) => ({
                  ...f,
                  harnessCode: { ...f.harnessCode, [activeStarterLang]: e.target.value },
                }))
              }
              placeholder={`Optional ${activeStarterLang} Main driver that parses stdin and invokes the student's class/function...`}
              className="w-full rounded-lg border border-border-subtle bg-canvas p-3 font-mono text-xs text-text-primary focus:border-accent focus:outline-none"
            />
          </CardBody>
        </Card>
      ) : null}

      <Card>
        <CardHeader className="flex flex-row items-center justify-between">
          <CardTitle>Test Cases ({form.testCases.length})</CardTitle>
          <button
            type="button"
            onClick={handleAddTestCase}
            className="inline-flex items-center gap-1 rounded-lg border border-border-subtle bg-surface px-2.5 py-1 text-xs font-medium text-text-primary hover:bg-card-hover"
          >
            <Plus className="h-3.5 w-3.5" />
            Add Case
          </button>
        </CardHeader>
        <CardBody className="space-y-3">
          {form.testCases.map((tc, index) => (
            <div
              key={tc.id ?? `new-${index}`}
              className="space-y-2 rounded-xl border border-border-subtle bg-surface p-3.5"
            >
              <div className="flex items-center justify-between gap-2">
                <div className="flex items-center gap-3">
                  <span className="font-mono text-xs font-semibold text-text-primary">
                    Case #{index + 1} {tc.id ? `(ID ${tc.id})` : '(New)'}
                  </span>
                  <label className="inline-flex cursor-pointer items-center gap-1.5 text-xs text-text-secondary">
                    <input
                      type="checkbox"
                      checked={Boolean(tc.sample)}
                      onChange={(e) => handleTestCaseChange(index, 'sample', e.target.checked)}
                      className="accent-accent"
                    />
                    <span>Sample (Visible to Students)</span>
                  </label>
                </div>
                {form.testCases.length > 1 ? (
                  <button
                    type="button"
                    onClick={() => handleRemoveTestCase(index)}
                    className="text-xs text-danger hover:underline"
                  >
                    Remove
                  </button>
                ) : null}
              </div>

              <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
                <div>
                  <label className="mb-1 block text-[11px] uppercase text-text-muted">Input</label>
                  <textarea
                    rows={3}
                    value={tc.input}
                    onChange={(e) => handleTestCaseChange(index, 'input', e.target.value)}
                    className="w-full rounded-lg border border-border-subtle bg-canvas p-2 font-mono text-xs text-text-primary"
                  />
                </div>
                <div>
                  <label className="mb-1 block text-[11px] uppercase text-text-muted">Expected Output</label>
                  <textarea
                    rows={3}
                    value={tc.expectedOutput}
                    onChange={(e) => handleTestCaseChange(index, 'expectedOutput', e.target.value)}
                    className="w-full rounded-lg border border-border-subtle bg-canvas p-2 font-mono text-xs text-success"
                  />
                </div>
              </div>
            </div>
          ))}
        </CardBody>
      </Card>
    </form>
  );
}
