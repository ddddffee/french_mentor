import type { AdminDocument } from "../../../api/adminDocuments";

interface DocumentStatusBadgeProps {
  status: AdminDocument["status"];
}

export function DocumentStatusBadge({ status }: DocumentStatusBadgeProps) {
  return <span className={`document-status document-status-${status.toLowerCase()}`}>{status}</span>;
}
