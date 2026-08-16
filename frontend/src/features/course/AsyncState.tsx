interface AsyncStateProps {
  message: string;
  onRetry?: () => void;
  retrying?: boolean;
  tone?: "muted" | "error";
}

export function AsyncState({ message, onRetry, retrying = false, tone = "muted" }: AsyncStateProps) {
  return (
    <div className={`status ${tone}`}>
      <span>{message}</span>
      {onRetry && (
        <button type="button" onClick={onRetry} disabled={retrying}>
          Retry
        </button>
      )}
    </div>
  );
}
