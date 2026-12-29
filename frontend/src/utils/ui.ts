export function getStatusBadgeClass(status: string): string {
  const map: Record<string, string> = {
    PENDING: 'badge-warning',
    COMPLETED: 'badge-success',
    CANCELLED: 'badge-error',
    REFUNDED: 'badge-info',
  };
  return map[status] ?? 'badge-ghost';
}
