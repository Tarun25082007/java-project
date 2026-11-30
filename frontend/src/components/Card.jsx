export function Card({ className = '', children }) {
  return (
    <div
      className={`rounded-xl border border-border-subtle bg-card ${className}`}
    >
      {children}
    </div>
  );
}

export function CardHeader({ className = '', children }) {
  return (
    <div
      className={`flex items-center justify-between gap-3 border-b border-border-subtle px-5 py-4 ${className}`}
    >
      {children}
    </div>
  );
}

export function CardTitle({ className = '', children }) {
  return (
    <h2 className={`text-base font-semibold text-text-primary ${className}`}>
      {children}
    </h2>
  );
}

export function CardBody({ className = '', children }) {
  return <div className={`p-5 ${className}`}>{children}</div>;
}
