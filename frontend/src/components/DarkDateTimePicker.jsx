import { Calendar, ChevronLeft, ChevronRight, Clock } from 'lucide-react';
import { useEffect, useMemo, useRef, useState } from 'react';

const MONTHS = [
  'January',
  'February',
  'March',
  'April',
  'May',
  'June',
  'July',
  'August',
  'September',
  'October',
  'November',
  'December',
];
const WEEKDAYS = ['Su', 'Mo', 'Tu', 'We', 'Th', 'Fr', 'Sa'];

function parseLocalDateTime(value) {
  if (!value || !value.includes('T')) {
    const now = new Date();
    return {
      year: now.getFullYear(),
      month: now.getMonth(),
      day: now.getDate(),
      hour: now.getHours(),
      minute: now.getMinutes(),
    };
  }
  const [datePart, timePart] = value.split('T');
  const [y, m, d] = datePart.split('-').map(Number);
  const [hh, mm] = (timePart || '00:00').split(':').map(Number);
  return {
    year: Number.isFinite(y) ? y : new Date().getFullYear(),
    month: Number.isFinite(m) ? m - 1 : new Date().getMonth(),
    day: Number.isFinite(d) ? d : new Date().getDate(),
    hour: Number.isFinite(hh) ? hh : 0,
    minute: Number.isFinite(mm) ? mm : 0,
  };
}

function formatValue(year, month, day, hour, minute) {
  const pad = (n) => String(n).padStart(2, '0');
  return `${year}-${pad(month + 1)}-${pad(day)}T${pad(hour)}:${pad(minute)}`;
}

function formatDisplay(value) {
  if (!value) return 'Select date & time';
  const { year, month, day, hour, minute } = parseLocalDateTime(value);
  const pad = (n) => String(n).padStart(2, '0');
  return `${pad(day)}-${pad(month + 1)}-${year}  ${pad(hour)}:${pad(minute)}`;
}

export default function DarkDateTimePicker({ value, onChange, ariaLabel }) {
  const [open, setOpen] = useState(false);
  const containerRef = useRef(null);

  const parsed = useMemo(() => parseLocalDateTime(value), [value]);
  const [viewYear, setViewYear] = useState(parsed.year);
  const [viewMonth, setViewMonth] = useState(parsed.month);

  useEffect(() => {
    if (!open) return undefined;
    const handleOutsideClick = (e) => {
      if (containerRef.current && !containerRef.current.contains(e.target)) {
        setOpen(false);
      }
    };
    const handleEscape = (e) => {
      if (e.key === 'Escape') {
        setOpen(false);
      }
    };
    document.addEventListener('mousedown', handleOutsideClick);
    document.addEventListener('keydown', handleEscape);
    return () => {
      document.removeEventListener('mousedown', handleOutsideClick);
      document.removeEventListener('keydown', handleEscape);
    };
  }, [open]);

  const handleToggle = () => {
    if (!open) {
      setViewYear(parsed.year);
      setViewMonth(parsed.month);
    }
    setOpen((prev) => !prev);
  };

  const daysInMonth = new Date(viewYear, viewMonth + 1, 0).getDate();
  const firstDayOfWeek = new Date(viewYear, viewMonth, 1).getDay();

  const calendarCells = useMemo(() => {
    const cells = [];
    for (let i = 0; i < firstDayOfWeek; i += 1) {
      cells.push(null);
    }
    for (let d = 1; d <= daysInMonth; d += 1) {
      cells.push(d);
    }
    return cells;
  }, [firstDayOfWeek, daysInMonth]);

  const prevMonth = () => {
    if (viewMonth === 0) {
      setViewMonth(11);
      setViewYear((y) => y - 1);
    } else {
      setViewMonth((m) => m - 1);
    }
  };

  const nextMonth = () => {
    if (viewMonth === 11) {
      setViewMonth(0);
      setViewYear((y) => y + 1);
    } else {
      setViewMonth((m) => m + 1);
    }
  };

  const selectDate = (day) => {
    onChange(formatValue(viewYear, viewMonth, day, parsed.hour, parsed.minute));
  };

  const selectHour = (hour) => {
    onChange(formatValue(parsed.year, parsed.month, parsed.day, hour, parsed.minute));
  };

  const selectMinute = (minute) => {
    onChange(formatValue(parsed.year, parsed.month, parsed.day, parsed.hour, minute));
  };

  const selectNow = () => {
    const now = new Date();
    setViewYear(now.getFullYear());
    setViewMonth(now.getMonth());
    onChange(formatValue(now.getFullYear(), now.getMonth(), now.getDate(), now.getHours(), now.getMinutes()));
  };

  const pad = (n) => String(n).padStart(2, '0');

  return (
    <div ref={containerRef} className="relative w-full">
      <button
        type="button"
        aria-label={ariaLabel}
        aria-expanded={open}
        onClick={handleToggle}
        className="flex h-9 w-full items-center justify-between gap-2 rounded-xl border border-border-subtle bg-canvas px-3 text-xs font-medium text-text-primary transition-colors hover:border-border-strong hover:bg-card focus:border-accent focus:outline-none"
      >
        <span className="font-mono">{formatDisplay(value)}</span>
        <Calendar className="h-3.5 w-3.5 shrink-0 text-text-secondary" aria-hidden="true" />
      </button>

      {open ? (
        <div className="absolute left-0 z-50 mt-1.5 flex flex-col gap-3 rounded-xl border border-border-subtle bg-surface p-3.5 shadow-2xl sm:flex-row">
          <div className="w-56">
            <div className="mb-2.5 flex items-center justify-between">
              <span className="text-xs font-semibold text-text-primary">
                {MONTHS[viewMonth]} {viewYear}
              </span>
              <div className="flex items-center gap-1">
                <button
                  type="button"
                  onClick={prevMonth}
                  aria-label="Previous month"
                  className="rounded-lg p-1 text-text-secondary hover:bg-card hover:text-text-primary"
                >
                  <ChevronLeft className="h-3.5 w-3.5" />
                </button>
                <button
                  type="button"
                  onClick={nextMonth}
                  aria-label="Next month"
                  className="rounded-lg p-1 text-text-secondary hover:bg-card hover:text-text-primary"
                >
                  <ChevronRight className="h-3.5 w-3.5" />
                </button>
              </div>
            </div>

            <div className="mb-1 grid grid-cols-7 text-center text-[11px] font-medium text-text-muted">
              {WEEKDAYS.map((wd) => (
                <span key={wd} className="py-1">
                  {wd}
                </span>
              ))}
            </div>

            <div className="grid grid-cols-7 gap-0.5 text-center">
              {calendarCells.map((day, idx) => {
                if (day === null) {
                  return <span key={`empty-${idx}`} />;
                }
                const isSelected =
                  day === parsed.day && viewMonth === parsed.month && viewYear === parsed.year;
                return (
                  <button
                    key={day}
                    type="button"
                    onClick={() => selectDate(day)}
                    className={`rounded-lg py-1.5 text-xs font-medium transition-colors ${
                      isSelected
                        ? 'bg-accent font-semibold text-white'
                        : 'text-text-primary hover:bg-card'
                    }`}
                  >
                    {day}
                  </button>
                );
              })}
            </div>

            <div className="mt-2.5 flex items-center justify-between border-t border-border-subtle pt-2">
              <button
                type="button"
                onClick={selectNow}
                className="rounded-lg px-2 py-1 text-xs font-medium text-accent hover:bg-accent/10"
              >
                Now
              </button>
              <button
                type="button"
                onClick={() => setOpen(false)}
                className="rounded-lg bg-accent px-2.5 py-1 text-xs font-semibold text-white hover:bg-accent-hover"
              >
                Done
              </button>
            </div>
          </div>

          <div className="flex flex-col border-t border-border-subtle pt-3 sm:border-t-0 sm:border-l sm:pt-0 sm:pl-3">
            <div className="mb-2 flex items-center gap-1.5 text-[11px] font-semibold uppercase tracking-wider text-text-muted">
              <Clock className="h-3 w-3" aria-hidden="true" />
              Time
            </div>
            <div className="flex gap-1.5">
              <div className="h-52 w-12 overflow-y-auto rounded-lg border border-border-subtle bg-canvas p-1">
                {Array.from({ length: 24 }, (_, h) => (
                  <button
                    key={h}
                    type="button"
                    onClick={() => selectHour(h)}
                    className={`block w-full rounded-md py-1 text-center font-mono text-xs transition-colors ${
                      h === parsed.hour
                        ? 'bg-accent font-semibold text-white'
                        : 'text-text-secondary hover:bg-card hover:text-text-primary'
                    }`}
                  >
                    {pad(h)}
                  </button>
                ))}
              </div>
              <div className="h-52 w-12 overflow-y-auto rounded-lg border border-border-subtle bg-canvas p-1">
                {Array.from({ length: 60 }, (_, m) => (
                  <button
                    key={m}
                    type="button"
                    onClick={() => selectMinute(m)}
                    className={`block w-full rounded-md py-1 text-center font-mono text-xs transition-colors ${
                      m === parsed.minute
                        ? 'bg-accent font-semibold text-white'
                        : 'text-text-secondary hover:bg-card hover:text-text-primary'
                    }`}
                  >
                    {pad(m)}
                  </button>
                ))}
              </div>
            </div>
          </div>
        </div>
      ) : null}
    </div>
  );
}
