export default function Badge({ value }) {
  const normalized = String(value || '').toLowerCase();
  return <span className={`statusBadge ${normalized}`}>{value || '-'}</span>;
}
