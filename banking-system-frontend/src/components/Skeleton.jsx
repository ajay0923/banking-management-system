export default function Skeleton({ rows = 3 }) {
  return (
    <div className="skeletonStack">
      {Array.from({ length: rows }).map((_, index) => (
        <div className="skeletonLine" key={index} />
      ))}
    </div>
  );
}
