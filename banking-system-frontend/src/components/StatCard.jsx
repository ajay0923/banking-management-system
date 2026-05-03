export default function StatCard({ label, value, tone = 'neutral', icon: Icon }) {
  return (
    <article className={`statCard ${tone}`}>
      <div>
        <span>{label}</span>
        <strong>{value}</strong>
      </div>
      {Icon && <Icon size={24} />}
    </article>
  );
}
