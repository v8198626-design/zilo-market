export function LoadingState({ text = 'Loading...' }: { text?: string }) {
  return <div className="state-card" role="status"><span className="spinner" />{text}</div>;
}

export function ErrorState({ message, onRetry }: { message: string; onRetry?: () => void }) {
  return (
    <div className="state-card error-state" role="alert">
      <strong>We could not complete that request.</strong>
      <span>{message}</span>
      {onRetry && <button className="button secondary" type="button" onClick={onRetry}>Try again</button>}
    </div>
  );
}

export function EmptyState({ title, text }: { title: string; text: string }) {
  return <div className="state-card"><strong>{title}</strong><span>{text}</span></div>;
}
