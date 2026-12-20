const tones: Record<string, string> = {
  OPEN: 'info',
  IN_PROGRESS: 'progress',
  CLOSED: 'good',
  CANCELLED: 'muted',
  REQUESTED: 'info',
  ASSIGNED: 'progress',
  EN_ROUTE: 'progress',
  COMPLETED: 'good',
  ACCEPTED: 'progress',
  PICKED_UP: 'progress',
  ARRIVED: 'good',
  CONFIRMED: 'good',
  AWAITING: 'info',
  ROUTINE: 'muted',
  SAME_DAY: 'progress',
  URGENT: 'alert'
};

export function badgeTone(code: string): string {
  return tones[code] ?? 'muted';
}
