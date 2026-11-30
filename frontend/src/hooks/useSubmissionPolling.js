import { useCallback, useEffect, useRef, useState } from 'react';
import {
  createMockSubmissionResult,
  saveSessionSubmission,
} from '../data/mockSubmissions';
import { createSubmission, getSubmissionResult } from '../services/api';

const POLL_INTERVAL_MS = 1200;
const MAX_POLL_DURATION_MS = 30000;
const MAX_CONSECUTIVE_POLL_ERRORS = 3;

export function useSubmissionPolling() {
  const [submitting, setSubmitting] = useState(false);
  const [polling, setPolling] = useState(false);
  const [submission, setSubmission] = useState(null);
  const [error, setError] = useState(null);
  const [timedOut, setTimedOut] = useState(false);
  const [isMockResponse, setIsMockResponse] = useState(false);

  const abortControllerRef = useRef(null);
  const timerIdRef = useRef(null);
  const mountedRef = useRef(true);
  const activeRunIdRef = useRef(0);

  const cancelOngoing = useCallback(() => {
    activeRunIdRef.current += 1;
    if (timerIdRef.current !== null) {
      window.clearTimeout(timerIdRef.current);
      timerIdRef.current = null;
    }
    if (abortControllerRef.current) {
      abortControllerRef.current.abort();
      abortControllerRef.current = null;
    }
  }, []);

  useEffect(() => {
    mountedRef.current = true;
    return () => {
      mountedRef.current = false;
      cancelOngoing();
    };
  }, [cancelOngoing]);

  const startPolling = useCallback((submissionId, runId, startedAt, initialDelayMs) => {
    let consecutiveErrors = 0;

    function scheduleNext(delayMs) {
      timerIdRef.current = window.setTimeout(pollStep, delayMs);
    }

    function pollStep() {
      if (!mountedRef.current || activeRunIdRef.current !== runId) return;

      const elapsed = Date.now() - startedAt;
      if (elapsed >= MAX_POLL_DURATION_MS) {
        setPolling(false);
        setTimedOut(true);
        return;
      }

      const controller = new AbortController();
      abortControllerRef.current = controller;

      getSubmissionResult(submissionId, { signal: controller.signal })
        .then((result) => {
          if (!mountedRef.current || activeRunIdRef.current !== runId) return;
          consecutiveErrors = 0;
          setSubmission(result);
          setError(null);

          if (String(result.verdict).toUpperCase() === 'PENDING') {
            scheduleNext(POLL_INTERVAL_MS);
          } else {
            setPolling(false);
            setTimedOut(false);
            saveSessionSubmission(result);
          }
        })
        .catch((err) => {
          if (
            err?.name === 'AbortError' ||
            !mountedRef.current ||
            activeRunIdRef.current !== runId
          ) {
            return;
          }

          consecutiveErrors += 1;
          if (err?.isNetworkError && consecutiveErrors < MAX_CONSECUTIVE_POLL_ERRORS) {
            scheduleNext(POLL_INTERVAL_MS * 1.5);
            return;
          }

          setPolling(false);
          setError(err?.message || 'Failed to poll submission status.');
        });
    }

    scheduleNext(initialDelayMs);
  }, []);

  const submitSolution = useCallback(
    async ({ problemId, studentName, language, sourceCode }) => {
      cancelOngoing();
      const runId = activeRunIdRef.current;

      setSubmitting(true);
      setPolling(false);
      setError(null);
      setTimedOut(false);
      setIsMockResponse(false);

      const controller = new AbortController();
      abortControllerRef.current = controller;

      try {
        const created = await createSubmission(
          {
            problemId: Number(problemId),
            studentName: studentName.trim(),
            language,
            sourceCode,
          },
          { signal: controller.signal }
        );

        if (!mountedRef.current || activeRunIdRef.current !== runId) return;

        setSubmission(created);
        setSubmitting(false);

        if (String(created.verdict).toUpperCase() === 'PENDING') {
          setPolling(true);
          startPolling(created.id, runId, Date.now(), 450);
        } else {
          saveSessionSubmission(created);
        }
      } catch (err) {
        if (
          err?.name === 'AbortError' ||
          !mountedRef.current ||
          activeRunIdRef.current !== runId
        ) {
          return;
        }

        setSubmitting(false);

        if (err?.isNetworkError) {
          const pendingMock = {
            id: Math.floor(1000 + (Date.now() % 9000)),
            problemId: Number(problemId),
            studentName: studentName.trim(),
            language,
            verdict: 'PENDING',
          };
          setIsMockResponse(true);
          setSubmission(pendingMock);
          setPolling(true);

          timerIdRef.current = window.setTimeout(() => {
            if (!mountedRef.current || activeRunIdRef.current !== runId) return;
            const finalMock = createMockSubmissionResult({
              problemId,
              studentName,
              language,
            });
            finalMock.id = pendingMock.id;
            setSubmission(finalMock);
            setPolling(false);
          }, 900);
        } else {
          setError(err?.message || 'Submission failed.');
        }
      }
    },
    [cancelOngoing, startPolling]
  );

  const retryPoll = useCallback(() => {
    if (!submission?.id || isMockResponse) return;
    cancelOngoing();
    const runId = activeRunIdRef.current;
    setError(null);
    setTimedOut(false);
    setPolling(true);
    startPolling(submission.id, runId, Date.now(), 0);
  }, [cancelOngoing, isMockResponse, startPolling, submission]);

  return {
    submitting,
    polling,
    submission,
    error,
    timedOut,
    isMockResponse,
    submitSolution,
    retryPoll,
    cancelOngoing,
  };
}
